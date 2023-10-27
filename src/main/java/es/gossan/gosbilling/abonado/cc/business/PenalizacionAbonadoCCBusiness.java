package es.gossan.gosbilling.abonado.cc.business;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.abonado.cc.dto.PenalizacionAbonadoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.PenalizacionCCDTO;
import es.gossan.gosbilling.abonado.cc.mapper.PenalizacionAbonadoCCMapper;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.facturas.bi.business.IConceptosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;

public class PenalizacionAbonadoCCBusiness extends AdapterBasicBusiness<PenalizacionAbonadoCCDTO, PenalizacionAbonadoCCMapper>
        implements IPenalizacionAbonadoCCBusiness {

    private static final String LOG_TXT_OPERACION_STRING_FORMAT = "%s_ABONADO_PENALIZACION";

    private static final long serialVersionUID = 9194153723475463383L;

    private IPenalizacionCCBusiness penalizacionCCBusiness;
    private IConceptosBIBusiness conceptosBIBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private ILogCCBusiness logCCBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(PenalizacionAbonadoCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (dto.getCodAbonado() == null || dto.getFecDesde() == null || dto.getIndTipo() == null || dto.getPenalizacion() == null
                || dto.getPenalizacion().getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");

        if (dto.getFecIntro() == null)
            dto.setFecIntro(new Date());

        try {
            Long count = getDao().exists(dto);
            if (count != null && count.longValue() > 0) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Ya existe una penalización para el abonado");
            }
        } catch (BusinessException be) {
            throw be;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    protected void afterCreate(PenalizacionAbonadoCCDTO dto, PenalizacionAbonadoCCDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);

        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(null);
        logDTO.setCodCliente(null);
        logDTO.setDescription(" [id: " + created.getId() + "] ");
        logDTO.setClase(this.getClass());
        logDTO.setTxtOperacion(String.format(LOG_TXT_OPERACION_STRING_FORMAT, LogCCBusiness.OPERACION.CREAR.name()));
        logCCBusiness.create(logDTO);
    }

    @Override
    protected void afterModify(PenalizacionAbonadoCCDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);

        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(null);
        logDTO.setCodCliente(null);
        logDTO.setDescription(" [" + UtilsEnum.instance.toStringObject(dto) + "] ");
        logDTO.setClase(this.getClass());
        logDTO.setTxtOperacion(String.format(LOG_TXT_OPERACION_STRING_FORMAT, LogCCBusiness.OPERACION.MODIFICAR.name()));
        logCCBusiness.create(logDTO);
    }

    @Override
    protected void afterDelete(PenalizacionAbonadoCCDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);
        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(null);
        logDTO.setCodCliente(null);
        logDTO.setDescription(" [" + UtilsEnum.instance.toStringObject(dto) + "] ");
        logDTO.setClase(this.getClass());
        logDTO.setTxtOperacion(String.format(LOG_TXT_OPERACION_STRING_FORMAT, LogCCBusiness.OPERACION.ELIMINAR.name()));
        logCCBusiness.create(logDTO);
    }

    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public boolean exists(PenalizacionAbonadoCCDTO dto) throws RuleException, BusinessException {
        Long total = null;
        try {
            total = getDao().exists(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return total != null && total.longValue() > 0;
    }

    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public Double calcularImportePenalizacion(PenalizacionAbonadoCCDTO dto, Date fechaBaja) throws BusinessException {

        Double importe = null;

        if (dto.getCodCliente() != null) {
            Double impuesto = conceptosBIBusiness.obtenerImpuesto(new ConceptosBIDTO(dto.getPenalizacion().getCodConcepto()),
                    clienteCCBusiness.obtenerCategoriaImpostiva(new ClienteCCDTO(dto.getCodCliente())),
                    clienteCCBusiness.obtenerZonaImpostiva(new ClienteCCDTO(dto.getCodCliente())));

            PenalizacionCCDTO penalizacion = null;
            try {
                penalizacion = penalizacionCCBusiness.findById(dto.getPenalizacion());
            } catch (RuleException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }

            if (impuesto != null && impuesto.doubleValue() > 0) {
                importe = penalizacion.getNumImporte() * (1 + (impuesto.doubleValue() / 100));
            } else {
                importe = penalizacion.getNumImporte();
            }

            if (dto.getIndTipo().intValue() == PenalizacionAbonadoCCDTO.IMP_PRORRATEO) {
                importe = (importe / diasTotalesPenalizacion(dto)) * diasRestantePenalizacion(dto, fechaBaja);
            }
        }
        return importe;
    }

    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public Double calcularImportePenalizacionSinImpuestos(PenalizacionAbonadoCCDTO dto, Date fechaBaja) throws BusinessException {

        Double importe = null;

        if (dto.getCodCliente() != null) {
            PenalizacionCCDTO penalizacion = null;
            try {
                penalizacion = penalizacionCCBusiness.findById(dto.getPenalizacion());
            } catch (RuleException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }

            importe = penalizacion.getNumImporte();

            if (dto.getIndTipo().intValue() == PenalizacionAbonadoCCDTO.IMP_PRORRATEO) {
                importe = (importe / diasTotalesPenalizacion(dto)) * diasRestantePenalizacion(dto, fechaBaja);
            }
        }
        return importe;
    }

    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public Date calcularFechaFinPenalizacion(PenalizacionAbonadoCCDTO dto) throws BusinessException {
        if (dto == null || dto.getFecDesde() == null)
            return null;
        LocalDate fecha = dto.getFecDesde().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        if (dto.getPenalizacion().getIndTipo().intValue() == 0) {
            fecha = fecha.plusDays(dto.getPenalizacion().getNumDuracion());
        } else {
            fecha = fecha.plusMonths(dto.getPenalizacion().getNumDuracion());
        }

        return Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public Long diasRestantePenalizacion(PenalizacionAbonadoCCDTO dto, Date fecha) throws BusinessException {
        if (dto == null || dto.getFecDesde() == null)
            return null;

        // No podemos realizar el cálculo con una fecha anterior a la fecha de inicio de la penalización
        if (fecha.compareTo(dto.getFecDesde()) < 0)
            fecha = dto.getFecDesde();

        LocalDate fechaHasta = dto.getFecDesde().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        if (dto.getPenalizacion().getIndTipo().intValue() == 0) {
            fechaHasta = fechaHasta.plusDays(dto.getPenalizacion().getNumDuracion());
        } else {
            fechaHasta = fechaHasta.plusMonths(dto.getPenalizacion().getNumDuracion());
        }

        return ChronoUnit.DAYS.between(fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate(), fechaHasta);
    }

    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public Long diasRestantePenalizacion(PenalizacionAbonadoCCDTO dto) throws BusinessException {
        return diasRestantePenalizacion(dto, new Date());
    }

    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public Long diasTotalesPenalizacion(PenalizacionAbonadoCCDTO dto) throws BusinessException {
        return diasRestantePenalizacion(dto, dto.getFecDesde());
    }

    public ILogCCBusiness getLogCCBusiness() {
        return logCCBusiness;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public IPenalizacionCCBusiness getPenalizacionCCBusiness() {
        return penalizacionCCBusiness;
    }

    public IConceptosBIBusiness getConceptosBIBusiness() {
        return conceptosBIBusiness;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setPenalizacionCCBusiness(IPenalizacionCCBusiness penalizacionCCBusiness) {
        this.penalizacionCCBusiness = penalizacionCCBusiness;
    }

    public void setConceptosBIBusiness(IConceptosBIBusiness conceptosBIBusiness) {
        this.conceptosBIBusiness = conceptosBIBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

}
