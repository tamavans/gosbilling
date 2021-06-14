package es.gossan.gosbilling.clientes.cc.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteFacturasCCDTO;
import es.gossan.gosbilling.clientes.cc.mapper.ClienteFacturasCCMapper;
import es.gossan.gosbilling.cobros.co.business.IReferenciasRemesaCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.ReferenciasRemesaCODTO;

public class ClienteFacturasCCBusiness extends AdapterBasicBusiness<ClienteFacturasCCDTO, ClienteFacturasCCMapper>
        implements IClienteFacturasCCBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 1848660281516557732L;

    private IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeModify(ClienteFacturasCCDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName() + "Desc: dto nulo");
        }

        if (dto.getContador() != null && dto.getContador().intValue() == 1) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONFIGURACION_FACTURAS_EDIT_GENERICO));
        }
    }

    @Override
    protected void beforeDelete(ClienteFacturasCCDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);

        if (dto.getContador() != null && dto.getContador().intValue() == 1) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONFIGURACION_FACTURAS_DEL_GENERICO));
        }

        List<String> abonados = validarDelete(dto);
        if (!abonados.isEmpty()) {

            // No se pude eliminar, los abonados: lo están usando.
            StringBuilder sbuild = new StringBuilder();
            for (String ab : abonados) {
                sbuild.append(ab).append(", ");
            }
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONFIGURACION_FACTURAS_DEL_ENUSO,
                    StringUtils.substringBeforeLast(sbuild.toString(), ",") + ";"));

        }

    }

    @Override
    protected void afterDelete(ClienteFacturasCCDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);
        try {
            if (!StringUtils.isBlank(dto.getTxtNumformatopago()) && !seUsaEnOtrasFormasDePago(dto) && getDao().validarExisteCliente(dto) == 0
                    && getDao().validarExisteCoRefRemesa(dto) > 0) {
                ReferenciasRemesaCODTO ref = new ReferenciasRemesaCODTO();
                ref.setCodCliente(dto.getCliente().getId());
                ref.setTxtCtaAct(dto.getTxtNumformatopago());
                referenciasRemesaCOBusiness.eliminarMandato(ref);
            }
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<String> validarDelete(ClienteFacturasCCDTO dto) throws BusinessException {
        if (dto == null || dto.getCliente() == null || dto.getCliente().getId() == null || dto.getContador() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().validarDelete(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    private boolean seUsaEnOtrasFormasDePago(ClienteFacturasCCDTO dto) throws BusinessException {
        try {
            return getDao().seUsaEnOtrasFormasDePago(dto) > 0;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    public IReferenciasRemesaCOBusiness getReferenciasRemesaCOBusiness() {
        return referenciasRemesaCOBusiness;
    }

    public void setReferenciasRemesaCOBusiness(IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness) {
        this.referenciasRemesaCOBusiness = referenciasRemesaCOBusiness;
    }
}