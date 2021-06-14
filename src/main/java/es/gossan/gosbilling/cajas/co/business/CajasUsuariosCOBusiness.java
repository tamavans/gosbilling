package es.gossan.gosbilling.cajas.co.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cajas.co.dto.CajasUsuariosCODTO;
import es.gossan.gosbilling.cajas.co.mapper.CajasUsuariosCOMapper;

public class CajasUsuariosCOBusiness extends AdapterBasicBusiness<CajasUsuariosCODTO, CajasUsuariosCOMapper> implements ICajasUsuariosCOBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 4603564271704826251L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(CajasUsuariosCODTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        List<CajasUsuariosCODTO> list = null;
        CajasUsuariosCODTO filtro = null;

        if (dto.getCodCaja() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ASOCIAR_USUARIOS_VALIDAR_ARBOL_CAJA));
        }

        if (StringUtils.isBlank(dto.getTxtUsuario())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ASOCIAR_USUARIOS_VALIDAR_USUARIOS));
        }

        filtro = new CajasUsuariosCODTO();
        filtro.setTxtUsuario(dto.getTxtUsuario());
        list = find(filtro);
        if (list != null && !list.isEmpty()) {
            if (list.get(0).getCodCaja().equals(dto.getCodCaja())) {
                // Valida qe el usuario ya esta asignado esa caja.
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CAJA_USUARIO_CO_VALIDA_USR_EXISTENTE,
                        list.get(0).getName(), dto.getTxtUsuario()));
            } else {
                // Valida un usuario por caja
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(
                        FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_VALIDACION_USUARIO_CAJA, dto.getTxtUsuario(), list.get(0).getName()));
            }
        }

    }

}