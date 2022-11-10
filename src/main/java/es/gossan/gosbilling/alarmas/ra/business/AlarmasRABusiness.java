package es.gossan.gosbilling.alarmas.ra.business;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmaBoolEjecutadoEnum;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;
import es.gossan.gosbilling.alarmas.ra.mapper.AlarmasRAMapper;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;

public class AlarmasRABusiness extends AdapterBasicBusiness<AlarmasRADTO, AlarmasRAMapper> implements IAlarmasRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -789325153267024028L;

    private IPeriodosBIBusiness periodosBIBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(AlarmasRADTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (dto.getBoolEjecutadoEnum() == null) {
            dto.setBoolEjecutadoEnum(AlarmaBoolEjecutadoEnum.SIN_PROCESAR_ALARMA_CLIENTE);
        }

        validarAlarmas(dto);

        dto.setFecEjecucion(null);

        if (dto.getCodTipAlarma() == null) {
            dto.setCodTipAlarma(-1l);
        }

        if (dto.getFecIntro() == null) {
            dto.setFecIntro(new Date());
        }

        if (dto.getImpAlarma() == null) {
            dto.setImpAlarma(0d);
        }

        // si prepago.
        if (dto.getFormaPago() != null && dto.getFormaPago().intValue() == 1) {
            // obtiene el periodo de la alamar cod_cliente, cod_ciclo y fechas.
            PeriodosBIDTO periodo = new PeriodosBIDTO();
            periodo.setCodCliente(dto.getCliente().getId());
            periodo = periodosBIBusiness.obtenerPeriodoAlarma(periodo);
            dto.setPeriodo(periodo);
        } else {
            dto.setPeriodo(null);
        }

        dto.setTxtUsuario(JSFUtils.instance.getUser().getUsername());
    }

    @Override
    protected void beforeModify(AlarmasRADTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validarAlarmas(dto);
        dto.setTxtUsuario(JSFUtils.instance.getUser().getUsername());
    }

    /**
     * @param dto
     * @throws RuleException
     */
    private void validarAlarmas(AlarmasRADTO dto) throws RuleException {
        if (dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ALARMA_VALIDAR_CLIENTE));
        }

        // if (dto.getImpAlarma() == null) {
        // throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ALARMA_VALIDAR_IMPORTE));
        // }

        if (dto.getFecEjecucion() != null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ALARMA_NO_EDITABLE));
        }

        if (StringUtils.isBlank(dto.getTxtDirmail())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ALARMA_VALIDAR_DIRMAIL));
        }

        if (StringUtils.isBlank(dto.getTxtSubject())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ALARMA_VALIDAR_SUBJECT));
        }

        if (dto.getBoolEjecutadoEnum() == AlarmaBoolEjecutadoEnum.SIN_PROCESAR_ALARMA_CLIENTE && dto.getFecAviso() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ALARMA_VALIDAR_FEC_ALARMA));
        }

        if (dto.getFecIntro() == null) {
            dto.setFecIntro(new Date());
        }

        if (dto.getNumIntentosSnmp() == null) {
            dto.setNumIntentosSnmp(0l);
        }
    }

    /**
     * 
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AlarmasRADTO> obtenerAlarmasSMS(AlarmasRADTO dto) throws BusinessException {
        if (dto == null || dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().obtenerAlarmasSMS(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AlarmasRADTO> obtenerAvisosPendientes() throws BusinessException {
        try {
            return getDao().obtenerAvisosPendientes();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateProcesoEnvioAlarmaCliente(AlarmasRADTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null || dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().updateProcesoEnvioAlarmaCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateProcesoEnvioAlarma(AlarmasRADTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().updateProcesoEnvioAlarma(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AlarmasRADTO> obtenerAlamarmas4ProcesoEnvio(AlarmasRADTO dto) throws BusinessException {
        if (dto != null && dto.getAlarmasSeleccionadas() != null && !dto.getAlarmasSeleccionadas().isEmpty()) {
            for (AlarmasRADTO item : dto.getAlarmasSeleccionadas()) {
                if (item.getId() == null) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
                }
            }
        }
        try {
            return getDao().obtenerAlamarmas4ProcesoEnvio(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void borrarBaja(AlarmasRADTO dto) throws BusinessException {
        if (dto == null || dto.getCodProvision() == null || dto.getCodAbonado() == null || dto.getCliente() == null
                || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            dto.setBoolCorteSoftsitch(1);
            getDao().deleteBaja(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void cambiarAbonadoCliente(AlarmasRADTO dto) throws BusinessException {
        if (dto == null || dto.getCodAbonado() == null || dto.getCliente() == null || dto.getCliente().getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().cambiarAbonadoCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    /**
     * @return the periodosBIBusiness
     */
    public IPeriodosBIBusiness getPeriodosBIBusiness() {
        return periodosBIBusiness;
    }

    /**
     * @param periodosBIBusiness
     *            the periodosBIBusiness to set
     */
    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

}