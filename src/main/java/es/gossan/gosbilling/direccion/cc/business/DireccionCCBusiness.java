package es.gossan.gosbilling.direccion.cc.business;

import java.text.DecimalFormat;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.direccion.cc.bean.ManagerDireccionCCBean;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.direccion.cc.mapper.DireccionCCMapper;
import es.gossan.gosbilling.direccion.ge.business.ICodigoPostalGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.CodigoPostalGEDTO;

public class DireccionCCBusiness extends AdapterBasicBusiness<DireccionCCDTO, DireccionCCMapper> implements IDireccionCCBusiness {
    private static final String END_TOKEN_CALLE = ",";
    /**
     * 
     */
    private static final long serialVersionUID = -8834736851704718989L;

    private ICodigoPostalGEBusiness codigoPostalGEBusiness;

    @Override
    public void init() {
    }

    // Si el código postal no exixte lo damos de alta para tenerlo disponible en un futuro
    private void createCodigoPostal(DireccionCCDTO dto) throws BusinessException, RuleException {
        CodigoPostalGEDTO codigoPostal = new CodigoPostalGEDTO();

        codigoPostal.setCodPostal(dto.getCodPostal());
        codigoPostal.setLocalidadGEDTO(dto.getLocalidad());

        List<CodigoPostalGEDTO> list = codigoPostalGEBusiness.find(codigoPostal);

        if (list == null || list.isEmpty()) {
            codigoPostalGEBusiness.create(codigoPostal);
        }
    }

    @Override
    protected void beforeCreate(DireccionCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (!StringUtils.isBlank(dto.getCodPostal())) {
            dto.setCodPostal(StringUtils.trim(dto.getCodPostal()));
            for (int i = dto.getCodPostal().length(); i < 5; i++) {
                dto.setCodPostal("0" + dto.getCodPostal());
            }
        }

        formatearDir(dto);
    }

    @Override
    protected void afterCreate(DireccionCCDTO dto, DireccionCCDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);

        createCodigoPostal(dto);
    }

    @Override
    protected void afterModify(DireccionCCDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);

        createCodigoPostal(dto);
    }

    @Override
    protected void beforeModify(DireccionCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        if (!StringUtils.isBlank(dto.getCodPostal())) {
            dto.setCodPostal(StringUtils.trim(dto.getCodPostal()));
            for (int i = dto.getCodPostal().length(); i < 5; i++) {
                dto.setCodPostal("0" + dto.getCodPostal());
            }
        }

        formatearDir(dto);
    }

    /**
     * @param dto
     */
    private void formatearDir(DireccionCCDTO dto) {
        // Dirección: CENCERREROS, 002 2º D
        String result = "";
        String auxToken = ""; // prefijo al valor numero, bloque, escalera, planta, puerta.

        if (!StringUtils.isBlank(dto.getTxtCalle())) {
            result += dto.getTxtCalle().trim() + END_TOKEN_CALLE;
        }

        if (!StringUtils.isBlank(dto.getTxtNumero()) && !StringUtils.equalsIgnoreCase(dto.getTxtNumero(), "0")) {
            DecimalFormat df = new DecimalFormat("000");
            auxToken = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_NUM);

            if (StringUtils.equalsIgnoreCase(ManagerDireccionCCBean.SNUM, dto.getTxtNumero() != null ? dto.getTxtNumero().trim() : "")) {
                result += (!StringUtils.isBlank(auxToken) ? " " + auxToken + " " : "") + dto.getTxtNumero();
            } else {
                try {
                    result += (!StringUtils.isBlank(auxToken) ? " " + auxToken + " " : " ") + df.format(Integer.parseInt(dto.getTxtNumero().trim()));
                } catch (Exception ex) {
                    result += (!StringUtils.isBlank(auxToken) ? " " + auxToken + " " : " ") + dto.getTxtNumero().trim();
                }
            }
        }

        if (!StringUtils.isBlank(dto.getTxtLetra())) {
            result += " " + dto.getTxtLetra().trim();
        }

        if (!StringUtils.isBlank(dto.getTxtBloque()) && !StringUtils.equalsIgnoreCase(dto.getTxtBloque(), "0")) {
            auxToken = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_BLQ);
            result += " " + (!StringUtils.isBlank(auxToken) ? auxToken + " " : "") + dto.getTxtBloque().trim();
        }

        if (!StringUtils.isBlank(dto.getTxtEscalera()) && !StringUtils.equalsIgnoreCase(dto.getTxtEscalera(), "0")) {
            auxToken = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_ESC);
            result += " " + (!StringUtils.isBlank(auxToken) ? auxToken + " " : "") + dto.getTxtEscalera().trim();
        }

        if (!StringUtils.isBlank(dto.getTxtPlanta()) && !StringUtils.equalsIgnoreCase(dto.getTxtPlanta(), "0")) {
            result += " " + dto.getTxtPlanta();
            String plantaToken = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PIS);
            if (!StringUtils.isBlank(plantaToken) && StringUtils.indexOf(dto.getTxtPlanta(), plantaToken) < 0) {
                result += plantaToken;
            }
        }

        if (!StringUtils.isBlank(dto.getTxtPuerta()) && !StringUtils.equalsIgnoreCase(dto.getTxtPuerta(), "0")) {
            auxToken = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PUE);
            result += " " + (!StringUtils.isBlank(auxToken) ? auxToken + " " : "") + dto.getTxtPuerta().trim();
        }

        if (!StringUtils.isBlank(result)
                && StringUtils.equalsIgnoreCase(result.substring(result.length() - END_TOKEN_CALLE.length()), END_TOKEN_CALLE)) {
            result = result.substring(0, result.length() - END_TOKEN_CALLE.length());
        }

        dto.setTxtFormatoCalle(result);
    }

    @Override
    public DireccionCCDTO obtenerDireccionCliente(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null || cliente.getTipoDireccion() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }

        try {
            return getDao().obtenerDireccionCliente(cliente);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception(UtilsEnum.instance.toStringObject(cliente), ex));
        }
    }

    public void setCodigoPostalGEBusiness(ICodigoPostalGEBusiness codigoPostalGEBusiness) {
        this.codigoPostalGEBusiness = codigoPostalGEBusiness;
    }

}