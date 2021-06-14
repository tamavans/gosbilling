package es.gossan.gosbilling.param.sp.business;

import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.incidencias.sp.bean.ComparatorNotificaciones;
import es.gossan.gosbilling.param.sp.dto.NotificacionesSPDTO;
import es.gossan.gosbilling.param.sp.mapper.NotificacionesSPMapper;

public class NotificacionesSPBusiness extends AdapterBasicBusiness<NotificacionesSPDTO, NotificacionesSPMapper> implements INotificacionesSPBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -9142901511168352007L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(NotificacionesSPDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validateNotificacion(dto);
    }

    @Override
    protected void beforeModify(NotificacionesSPDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validateNotificacion(dto);
    }

    private void validateNotificacion(NotificacionesSPDTO dto) throws RuleException, BusinessException {
        // if (dto.getEstado() == null || dto.getEstado().getId() == null || dto.getEstado().getId().intValue() <= 0) {
        // throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_NOTIF_VAL_STATE));
        // }

        // if (dto.getTipo() == null || dto.getTipo().getId() == null || dto.getTipo().getId().intValue() <= 0) {
        // throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_NOTIF_VAL_TYPE));
        // }

        // if (dto.getTrabajo() == null || dto.getTrabajo().getId() == null || dto.getTrabajo().getId().intValue() <= 0) {
        // throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_NOTIF_VAL_JOBS));
        // }

        // if (dto.getInforme() == null || StringUtils.isBlank(dto.getInforme().getFichero())) {
        // throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_NOTIF_VAL_REPORT));
        // }

        if ((dto.getInforme() == null || StringUtils.isBlank(dto.getInforme().getFichero()))
                && (dto.getPlantilla() == null || StringUtils.isBlank(dto.getPlantilla()))) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_NOTIF_VAL_REPORT_OR_TEMPLATE));
        }

        if (dto.getNumPag() != null && dto.getNumPag().intValue() <= 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_NOTIF_VAL_NUMPAG));
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public NotificacionesSPDTO obtenerNotificacion(NotificacionesSPDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            dto.setIncluirNulos(Boolean.TRUE);
            List<NotificacionesSPDTO> list = doFind(dto);
            if (list != null && !list.isEmpty()) {
                Collections.sort(list, ComparatorNotificaciones.instance);
                return list.get(0);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return null;
    }

}
