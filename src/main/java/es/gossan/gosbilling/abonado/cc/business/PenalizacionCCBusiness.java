package es.gossan.gosbilling.abonado.cc.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.dto.PenalizacionCCDTO;
import es.gossan.gosbilling.abonado.cc.mapper.PenalizacionCCMapper;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;

public class PenalizacionCCBusiness extends AdapterBasicBusiness<PenalizacionCCDTO, PenalizacionCCMapper> implements IPenalizacionCCBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 9194153723475463383L;

    private ILogCCBusiness logCCBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(PenalizacionCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validarDTO(dto);
    }

    private void validarDTO(PenalizacionCCDTO dto) throws RuleException {
        if (dto.getNumImporte() == null || dto.getNumImporte().longValue() <= 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_VALID_IMPORTE));
        }
        if (dto.getNumDuracion() == null || dto.getNumDuracion().longValue() <= 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_VALID_DURACION));
        }
        if (dto.getIndTipo() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_VALID_DURACION_TIPO));
        }
        if (dto.getCodConcepto() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_VALID_CONCEPTO));
        }
    }

    @Override
    protected void beforeModify(PenalizacionCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validarDTO(dto);
    }

    @Override
    protected void afterCreate(PenalizacionCCDTO dto, PenalizacionCCDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);

        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(null);
        logDTO.setCodCliente(null);
        logDTO.setDescription(" [id: " + String.valueOf(created.getId()) + "] ");
        logDTO.setClase(this.getClass());
        logDTO.setTxtOperacion(LogCCBusiness.OPERACION.CREAR.name() + "_PENALIZACION");
        logCCBusiness.create(logDTO);
    }

    @Override
    protected void afterModify(PenalizacionCCDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);

        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(null);
        logDTO.setCodCliente(null);
        logDTO.setDescription(" [" + UtilsEnum.instance.toStringObject(dto) + "] ");
        logDTO.setClase(this.getClass());
        logDTO.setTxtOperacion(LogCCBusiness.OPERACION.MODIFICAR.name() + "_PENALIZACION");
        logCCBusiness.create(logDTO);
    }

    @Override
    protected void beforeDelete(PenalizacionCCDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        Long total = null;
        try {
            total = getDao().exists(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        if (total != null && total > 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_VALID_CONCEPTO));
        }
    }

    @Override
    protected void afterDelete(PenalizacionCCDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);
        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(null);
        logDTO.setCodCliente(null);
        logDTO.setDescription(" [" + UtilsEnum.instance.toStringObject(dto) + "] ");
        logDTO.setClase(this.getClass());
        logDTO.setTxtOperacion(LogCCBusiness.OPERACION.ELIMINAR.name() + "_PENALIZACION");
        logCCBusiness.create(logDTO);
    }

    public ILogCCBusiness getLogCCBusiness() {
        return logCCBusiness;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

}
