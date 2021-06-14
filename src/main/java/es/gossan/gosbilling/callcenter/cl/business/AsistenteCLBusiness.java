package es.gossan.gosbilling.callcenter.cl.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.callcenter.cl.dto.AsistenteAsignacionesCLDTO;
import es.gossan.gosbilling.callcenter.cl.dto.AsistenteCLDTO;
import es.gossan.gosbilling.callcenter.cl.mapper.AsistenteCLMapper;

public class AsistenteCLBusiness extends AdapterBasicBusiness<AsistenteCLDTO, AsistenteCLMapper> implements IAsistenteCLBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -7204041567652778830L;

    private IPantallaCLBusiness pantallaCLBusiness;
    private IAsistenteAsignacionesCLBusiness asistenteAsignacionesCLBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeDelete(AsistenteCLDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);

        try {
            dto = doFindById(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        /*
         * Elimino las asignaciones asociadas al asistente
         */
        if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
            for (AsistenteAsignacionesCLDTO item : dto.getAsignaciones()) {
                asistenteAsignacionesCLBusiness.delete(item);
            }
        }
    }

    @Override
    protected void afterDelete(AsistenteCLDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);

        pantallaCLBusiness.deleteAll(dto.getId());
    }

    private void tratarAsignaciones(AsistenteCLDTO dto) throws BusinessException, RuleException {
        List<AsistenteAsignacionesCLDTO> listAsistenteAsignacionesCLDTO;

        // Busco las asignaciones del asistente
        listAsistenteAsignacionesCLDTO = asistenteAsignacionesCLBusiness.find(new AsistenteAsignacionesCLDTO(dto.getId(), null));

        // Elimino las asignaciones del asistente
        for (AsistenteAsignacionesCLDTO item : listAsistenteAsignacionesCLDTO) {
            asistenteAsignacionesCLBusiness.delete(item);
        }

        // Creo las nuevas asignaciones
        if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
            for (AsistenteAsignacionesCLDTO item : dto.getAsignaciones()) {

                item.setCodAsistente(dto.getId());

                item = asistenteAsignacionesCLBusiness.create(item);
            }
        }
    }

    private boolean nombreUnico(AsistenteCLDTO dto) throws BusinessException {
        try {
            return !getDao().nombreUnico(dto).isEmpty();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private void validatedBefore(AsistenteCLDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getTxtNombre())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        }

        dto.setTxtNombre(StringUtils.trim(dto.getTxtNombre()));

        if (nombreUnico(dto)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ASISTENTE_NOMBRE_DUPLICADO));
        }
    }

    @Override
    protected void beforeCreate(AsistenteCLDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        validatedBefore(dto);
    };

    @Override
    protected void beforeModify(AsistenteCLDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        validatedBefore(dto);
    }

    @Override
    protected void afterCreate(AsistenteCLDTO dto, AsistenteCLDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);

        this.tratarAsignaciones(dto);
    }

    @Override
    protected void afterModify(AsistenteCLDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);

        this.tratarAsignaciones(dto);
    }

    @Override
    public void actualizarPantallaInicio(AsistenteCLDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Datos");
        }
        try {
            getDao().actualizarPantallaInicio(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    /**
     * @return the pantallaCLBusiness
     */
    public final IPantallaCLBusiness getPantallaCLBusiness() {
        return pantallaCLBusiness;
    }

    /**
     * @param pantallaCLBusiness
     *            the pantallaCLBusiness to set
     */
    public final void setPantallaCLBusiness(IPantallaCLBusiness pantallaCLBusiness) {
        this.pantallaCLBusiness = pantallaCLBusiness;
    }

    public final IAsistenteAsignacionesCLBusiness getAsistenteAsignacionesCLBusiness() {
        return asistenteAsignacionesCLBusiness;
    }

    public final void setAsistenteAsignacionesCLBusiness(IAsistenteAsignacionesCLBusiness asistenteAsignacionesCLBusiness) {
        this.asistenteAsignacionesCLBusiness = asistenteAsignacionesCLBusiness;
    }
}