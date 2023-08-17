package es.gossan.gosbilling.cobros.devoluciones.co.business;

import java.util.Arrays;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.cobros.co.business.IIntroCarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.IntroCarteraCODTO;
import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;
import es.gossan.gosbilling.facturas.bi.dto.ErroresRecepcionCSBDTO;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasPasosSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasSPDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness.Filters;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.sp.bean.EstadosSPEnum;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;
import es.gossan.gosbilling.param.sp.dto.PrioridadesSPDTO;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;
import es.gossan.gosbilling.param.sp.dto.TrabajosSPDTO;

public class IncidenciaDevolucionDecorator extends DevolucionAbstractDecorator {

    private static final Logger logger = Logger.getLogger(IncidenciaDevolucionDecorator.class);

    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;

    private Long estado = null;
    private String descripcion = null;
    private Long asignacion = null;
    private Long trabajo = null;
    private Long prioridad = null;
    private Long tipo = null;

    public void init() {
        try {
            cargarSeriesFacturacionListaNegra(FinalParamGSEnum.GESTIONDEUDA_INCIDENCIA_SERIES_FACTURACION_LISTA_NEGRA);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    protected ErroresRecepcionCSBDTO aplicarDevolucionDecorador(DevolucionDTO dto) throws BusinessException, RuleException {

        if (dto.getCartera() != null && dto.getCartera().getId() != null) {

            IncidenciasPasosSPDTO incidencia = new IncidenciasPasosSPDTO();

            incidencia.setIncidencia(new IncidenciasSPDTO());
            incidencia.getIncidencia().setCliente(new ClienteCCDTO(dto.getCartera().getCodCliente()));
            incidencia.getIncidencia().setAbonado(new AbonadosCCDTO());

            if (dto.getCartera().getFactura() != null)
                incidencia.getIncidencia().setNumFactinterno(dto.getCartera().getFactura().getId());

            incidencia.setTxtDescripcion(descripcion);

            incidencia.setEstado(new EstadosSPDTO());
            if (estado != null)
                incidencia.getEstado().setId(estado);

            incidencia.setTrabajo(new TrabajosSPDTO());
            if (trabajo != null)
                incidencia.getTrabajo().setId(trabajo);

            incidencia.setPrioridad(new PrioridadesSPDTO());
            if (prioridad != null)
                incidencia.getPrioridad().setId(prioridad);

            incidencia.setTipo(new TiposSPDTO());
            if (tipo != null)
                incidencia.getTipo().setId(tipo);

            if (asignacion != null) {
                incidencia.setAsignaciones(Arrays.asList(new AsignacionesSPDTO(asignacion)));
            }

            incidenciasPasosSPBusiness.create(incidencia);

            IntroCarteraCODTO intro = new IntroCarteraCODTO();
            intro.setCodIntroCartera(Long.parseLong(dto.getRefInterna()));
            intro.setCodIncidencia(incidencia.getIncidencia().getId());
            introCarteraCOBusiness.updateIncidencia(intro);
        }

        return null;
    }

    @Override
    protected void cargarParametros(Filters paramFilters) {
        ParamGSDTO param = null;
        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_MENSAJE_DEFECTO, paramFilters);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                descripcion = StringUtils.trim(param.getValor());
            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_ESTADO, paramFilters);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                estado = Long.parseLong(param.getValor());
            }
        } catch (Exception ex) {
            estado = EstadosSPEnum.INICIAL.getValue();
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_ASIGNA, paramFilters);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                asignacion = Long.parseLong(param.getValor());
            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_TRABAJO, paramFilters);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                trabajo = Long.parseLong(param.getValor());

            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_PRIORID, paramFilters);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                prioridad = Long.parseLong(param.getValor());

            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_TIPO, paramFilters);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                tipo = Long.parseLong(param.getValor());
            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }
    }

    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    public void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }
}
