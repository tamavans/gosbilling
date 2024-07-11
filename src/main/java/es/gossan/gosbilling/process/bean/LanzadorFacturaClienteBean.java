package es.gossan.gosbilling.process.bean;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.cobros.co.business.IIntroCarteraCOBusiness;
import es.gossan.gosbilling.facturas.bi.business.ICiclosBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.INumSerieBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.NumSerieBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.simulacion.facturas.bi.business.IFacturaSimulacionBIBusiness;
import es.gossan.gosbilling.simulacion.facturas.bi.dto.FacturaSimulacionBIDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

/**
 * Bean que controla el popup para lanzar procesos de clientes.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class LanzadorFacturaClienteBean extends BasicBean {

    private class RangoCliente {
        private Long codClienteDesde;
        private Long codClienteHasta;

        private RangoCliente() {
            this.codClienteDesde = null;
            this.codClienteHasta = null;
        }

        private RangoCliente(Long codClienteDesde, Long codClienteHasta) {
            this.codClienteDesde = codClienteDesde;
            this.codClienteHasta = codClienteHasta;
        }

        public Long getCodClienteDesde() {
            return codClienteDesde;
        }

        public Long getCodClienteHasta() {
            return codClienteHasta;
        }

    }

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6653484679099974913L;

    private static final Logger logger = Logger.getLogger(LanzadorFacturaClienteBean.class);
    private static final int ST_INI = 0, ST_FACT = 1, ST_PACOB = 2, ST_FIN = 3;

    private ICiclosBIBusiness ciclosBIBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private IFacturaSimulacionBIBusiness facturaSimulacionBIBusiness;
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private INumSerieBIBusiness numSerieBIBusiness;

    // valores formulario
    private List<SelectItem> ciclos;
    private List<SelectItem> periodos;
    private List<SelectItem> formasPago;
    private List<SelectItem> numSeries;
    private List<SelectItem> clientesFacturasGsParam;
    private Long codFormaPago;
    private Long codCiclo;
    private Long codPeriodo;
    private Long codNumSerie;
    private Long codClienteFacturaGsParam;
    private Long cliente;
    private Long clienteDesde;
    private Long clienteHasta;
    private Date fecha; // fecha de la factura
    private boolean biPasoCobro; // valor por defecto
    private boolean pasoCobro;
    private boolean simulacion;
    private Integer procesos; // Lanza el facturador las veces que se indique en procesos
    private boolean procesosDisabled;
    private AtomicInteger procesosActivos = null;

    // 0= inicial, 1= procesando facturas, 2=procesando paso a cobro, 3 = resultado final
    private int estado = 0;

    private long numFacturasProcesadas; // indica el numero de facturas procesadas.
    private long numFacturasExistentes; // indica el numero de facturas procesadas.
    private long numPasoCobroProcesadas;
    private long numPasoCobroExistentes;
    private int error;

    // flags
    private boolean visible;

    // estado
    private Double total = null;
    private Double maxFactura = null;
    private Double minFactura = null;
    private Double medFactura = null;
    private Double totalAnt = null;
    private Double maxFacturaAnt = null;
    private Double minFacturaAnt = null;
    private Double medFacturaAnt = null;
    private String periodoAnt = null;

    // calculo periodos
    private SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);
    private Date fechaLimite = null;
    private List<PeriodosBIDTO> elist = null;

    @Override
    public void init() {
        simulacion = true;
        visible = false;
        cliente = null;
        clienteHasta = null;
        clienteDesde = null;
        codPeriodo = null;
        codFormaPago = null;
        codNumSerie = null;
        codClienteFacturaGsParam = null;
        fecha = null;
        procesosActivos = new AtomicInteger(0);

        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BI_FACTURA_CLIENTE_DIAS_PREVIOS_FIN_CICLO_SE_PERMITE_FACTURARLO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                Calendar calendar = Calendar.getInstance();
                calendar.add(Calendar.DAY_OF_YEAR, Integer.parseInt(param.getValor()));
                fechaLimite = UtilsEnum.instance.limpiarFecha(calendar.getTime());
            }

            ciclos = new ArrayList<>();
            List<CiclosBIDTO> listCiclos = null;
            listCiclos = ciclosBIBusiness.findAll(null);

            if (listCiclos != null && !listCiclos.isEmpty()) {
                for (CiclosBIDTO item : listCiclos) {
                    ciclos.add(new SelectItem(item.getId(), item.getName()));
                }
            }

            if (ciclos.size() == 1) {
                codCiclo = (Long) ciclos.get(0).getValue();
                loadPeriodos();
            }

            formasPago = UtilsEnum.instance.parser2SelectItem(formaPagoCOBusiness.find(new FormaPagoCODTO().setIndVisibleObject(1)));
            numSeries = UtilsEnum.instance.parser2SelectItem(numSerieBIBusiness.findAll(null));
            loadClientesFacturasGsParam();

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BI_FACTURA_CLIENTE_PASO_COBRO);
            biPasoCobro = (param != null && !StringUtils.isBlank(param.getValor()));

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BI_FACTURA_CLIENTE_MULTIPROCESO);
            if (param == null) {
                procesos = 1;
                procesosDisabled = true;
            } else {
                procesos = Integer.parseInt(param.getValor());
                procesosDisabled = false;
            }

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void loadPeriodos() throws BusinessException, RuleException {
        periodos = new ArrayList<>();
        if (codCiclo != null) {
            PeriodosBIDTO filtro = new PeriodosBIDTO();
            filtro.setCodCiclo(codCiclo);
            filtro.setIndMostrar(1);
            filtro.setFechaLimite(periodosBIBusiness.fechaLimiteMostrarPeriodosCombo());
            elist = periodosBIBusiness.find(filtro);

            if (elist != null && !elist.isEmpty()) {
                for (PeriodosBIDTO item : elist) {
                    if (fechaLimite == null || UtilsEnum.instance.compararFechas(item.getFecHasta(), fechaLimite) < 0) {
                        periodos.add(new SelectItem(item.getId(), sdf.format(item.getFecDesde()) + " - " + sdf.format(item.getFecHasta())));
                    }
                }
            }
        }
    }

    public void handleCiclos() {
        try {
            loadPeriodos();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void loadClientesFacturasGsParam() throws BusinessException {
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LANZADOR_FACTURA_CLIENTE_CUENTAS_FACTURABLES);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            clientesFacturasGsParam = new ArrayList<>();

            String[] items = StringUtils.split(param.getValor(), ":");

            for (String item : items) {

                String[] idDescripcion = StringUtils.split(item, "|");

                clientesFacturasGsParam.add(new SelectItem(idDescripcion[0], idDescripcion[1]));
            }
        }
    }

    public void abrir() {
        visible = true;
        simulacion = true;
        pasoCobro = biPasoCobro;
        estado = ST_INI;

        numFacturasProcesadas = 0;
        numFacturasExistentes = 0;
        numPasoCobroProcesadas = 0;
        numPasoCobroExistentes = 0;

        // estado
        total = 0d;
        maxFactura = 0d;
        minFactura = 0d;
        medFactura = 0d;
        totalAnt = 0d;
        maxFacturaAnt = 0d;
        minFacturaAnt = 0d;
        medFacturaAnt = 0d;
        periodoAnt = null;
    }

    public void cerrar() {
        visible = false;
    }

    private void calcularNumPasoCobroExistentes() {
        try {
            if (!simulacion) {
                numPasoCobroExistentes = introCarteraCOBusiness.totalMovimientos();
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    public void lanzarAccion(ActionEvent evt) {
        try {
            if (esUnaFechaValida()) {

                if (codPeriodo != null) {

                    if ((clienteDesde != null && clienteHasta != null) || (clienteDesde == null && this.clienteHasta == null)) {

                        if (clienteDesde == null || clienteDesde.compareTo(clienteHasta) <= 0) {

                            calcularNumPasoCobroExistentes();

                            if (simulacion) {
                                FacturaSimulacionBIDTO dto = new FacturaSimulacionBIDTO();
                                dto.setCodCliente(cliente);
                                dto.setCodClienteDesde(clienteDesde);
                                dto.setCodClienteHasta(clienteHasta);
                                dto.setCodPeriodo(codPeriodo);
                                dto.setIndFormapago(codFormaPago);

                                if (codNumSerie != null) {
                                    dto.setNumSerieBIDTO(new NumSerieBIDTO());
                                    dto.getNumSerieBIDTO().setId(codNumSerie);
                                }

                                facturaSimulacionBIBusiness.deleteCiclo(dto);
                            } else {
                                FacturaBIDTO dto = new FacturaBIDTO();
                                dto.setCodCliente(cliente);
                                dto.setCodClienteDesde(clienteDesde);
                                dto.setCodClienteHasta(clienteHasta);
                                dto.setCodPeriodo(codPeriodo);
                                dto.setIndFormapago(codFormaPago);

                                if (codNumSerie != null) {
                                    dto.setNumSerieBIDTO(new NumSerieBIDTO());
                                    dto.getNumSerieBIDTO().setId(codNumSerie);
                                }

                                numFacturasExistentes = facturaBIBusiness.facturasProcesadas(dto);
                            }

                            int orden = 0;
                            for (RangoCliente rangoCliente : generarRangosClienteMultiProceso(clienteDesde, clienteHasta)) {
                                lanzarFacturacion(rangoCliente.getCodClienteDesde(), rangoCliente.getCodClienteHasta(), orden++);
                            }

                        } else {
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_LANZADOR_FACTURAS_CICLICAS_CLIENTE_MENOR)));
                        }
                    } else {
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_LANZADOR_FACTURAS_CICLICAS_CLIENTE_DESDE_HASTA)));
                    }
                } else {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_LANZADOR_FACTURAS_CICLICAS_PERIODO)));
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    private boolean esUnaFechaValida() {
        GregorianCalendar limitDate = new GregorianCalendar();
        limitDate.add(GregorianCalendar.YEAR, -10);
        limitDate.set(GregorianCalendar.DAY_OF_YEAR, 1);
        if (fecha != null && fecha.before(limitDate.getTime())) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,

                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_LANZADOR_FACTURAS_CICLICAS_FECHA_FACTURA_LIMIT,
                            new SimpleDateFormat(Constantes.DateFormat.SHORT).format(limitDate.getTime()))

            ));
            return false;
        }

        return true;
    }

    private void setError() {
        error = 1;
    }

    public void actualizarEstado() {

        try {
            if (simulacion) {
                Long valor;
                FacturaSimulacionBIDTO dto = new FacturaSimulacionBIDTO();
                dto.setCodCliente(cliente);
                dto.setCodClienteDesde(clienteDesde);
                dto.setCodClienteHasta(clienteHasta);
                dto.setCodPeriodo(codPeriodo);
                dto.setIndFormapago(codFormaPago);

                if (codNumSerie != null) {
                    dto.setNumSerieBIDTO(new NumSerieBIDTO());
                    dto.getNumSerieBIDTO().setId(codNumSerie);
                }

                valor = facturaSimulacionBIBusiness.facturasProcesadas(dto);
                if (valor != null) {
                    numFacturasProcesadas = valor - numFacturasExistentes;
                }

            } else {
                Long valor;
                FacturaBIDTO dto = new FacturaBIDTO();
                dto.setCodCliente(cliente);
                dto.setCodClienteDesde(clienteDesde);
                dto.setCodClienteHasta(clienteHasta);
                dto.setCodPeriodo(codPeriodo);
                dto.setIndFormapago(codFormaPago);

                if (codNumSerie != null) {
                    dto.setNumSerieBIDTO(new NumSerieBIDTO());
                    dto.getNumSerieBIDTO().setId(codNumSerie);
                }

                valor = facturaBIBusiness.facturasProcesadas(dto);
                if (valor != null) {
                    numFacturasProcesadas = valor - numFacturasExistentes;
                }

                valor = introCarteraCOBusiness.totalMovimientos();
                if (valor != null) {
                    numPasoCobroProcesadas = valor - numPasoCobroExistentes;
                }
            }

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }

        if (facturaBIBusiness.isActiveProcCobro() && estado != ST_FIN) {
            estado = ST_PACOB; // mostramos avance cobros.
        }

        if (estado == ST_FIN) {
            // serán control para mostrar resutlados
            total = null;
            periodoAnt = null;

            try {
                if (isSimulacion()) {
                    FacturaSimulacionBIDTO dtoFacturacion = new FacturaSimulacionBIDTO();
                    dtoFacturacion.setCodCliente(cliente);
                    dtoFacturacion.setCodClienteDesde(clienteDesde);
                    dtoFacturacion.setCodClienteHasta(clienteHasta);
                    dtoFacturacion.setCodPeriodo(codPeriodo);
                    dtoFacturacion.setIndFormapago(codFormaPago);

                    if (codNumSerie != null) {
                        dtoFacturacion.setNumSerieBIDTO(new NumSerieBIDTO());
                        dtoFacturacion.getNumSerieBIDTO().setId(codNumSerie);
                    }

                    dtoFacturacion = facturaSimulacionBIBusiness.totalesFacturas(dtoFacturacion);
                    if (dtoFacturacion != null) {
                        maxFactura = dtoFacturacion.getImporteMax();
                        minFactura = dtoFacturacion.getImporteMin();
                        medFactura = dtoFacturacion.getTotPagar();
                        total = dtoFacturacion.getTotFactura();

                        periodoAnt = null;
                        FacturaBIDTO dtoFacturacionAnt = new FacturaBIDTO();
                        PeriodosBIDTO pold = obtenerPeriodoAnterior();
                        if (pold != null) {
                            SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);
                            periodoAnt = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_CORE_GENERIC_CICLO_PERIODO,
                                    String.valueOf(pold.getCodCiclo()), sdf.format(pold.getFecDesde()), sdf.format(pold.getFecHasta()));
                            dtoFacturacionAnt.setCodPeriodo(pold.getId());
                            dtoFacturacionAnt.setCodCliente(cliente);
                            dtoFacturacionAnt.setCodClienteDesde(clienteDesde);
                            dtoFacturacionAnt.setCodClienteHasta(clienteHasta);
                            dtoFacturacionAnt.setIndFormapago(codFormaPago);

                            if (codNumSerie != null) {
                                dtoFacturacionAnt.setNumSerieBIDTO(new NumSerieBIDTO());
                                dtoFacturacionAnt.getNumSerieBIDTO().setId(codNumSerie);
                            }

                            dtoFacturacionAnt = facturaBIBusiness.totalesFacturas(dtoFacturacionAnt);
                            if (dtoFacturacionAnt != null) {
                                maxFacturaAnt = dtoFacturacionAnt.getImporteMax();
                                minFacturaAnt = dtoFacturacionAnt.getImporteMin();
                                medFacturaAnt = dtoFacturacionAnt.getTotPagar();
                                totalAnt = dtoFacturacionAnt.getTotFactura();
                            }

                        }
                    }
                } else {
                    FacturaBIDTO dtoFacturacion = new FacturaBIDTO();
                    dtoFacturacion.setCodCliente(cliente);
                    dtoFacturacion.setCodClienteDesde(clienteDesde);
                    dtoFacturacion.setCodClienteHasta(clienteHasta);
                    dtoFacturacion.setCodPeriodo(codPeriodo);
                    dtoFacturacion.setIndFormapago(codFormaPago);

                    if (codNumSerie != null) {
                        dtoFacturacion.setNumSerieBIDTO(new NumSerieBIDTO());
                        dtoFacturacion.getNumSerieBIDTO().setId(codNumSerie);
                    }

                    dtoFacturacion = facturaBIBusiness.totalesFacturas(dtoFacturacion);
                    if (dtoFacturacion != null) {
                        maxFactura = dtoFacturacion.getImporteMax();
                        minFactura = dtoFacturacion.getImporteMin();
                        medFactura = dtoFacturacion.getTotPagar();
                        total = dtoFacturacion.getTotFactura();

                        periodoAnt = null;
                        PeriodosBIDTO pold = obtenerPeriodoAnterior();
                        if (pold != null) {
                            SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);
                            periodoAnt = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_CORE_GENERIC_CICLO_PERIODO,
                                    String.valueOf(pold.getCodCiclo()), sdf.format(pold.getFecDesde()), sdf.format(pold.getFecHasta()));
                            dtoFacturacion.setCodCliente(cliente);
                            dtoFacturacion.setCodClienteDesde(clienteDesde);
                            dtoFacturacion.setCodClienteHasta(clienteHasta);
                            dtoFacturacion.setCodPeriodo(pold.getId());
                            dtoFacturacion.setIndFormapago(codFormaPago);

                            if (codNumSerie != null) {
                                dtoFacturacion.setNumSerieBIDTO(new NumSerieBIDTO());
                                dtoFacturacion.getNumSerieBIDTO().setId(codNumSerie);
                            }

                            dtoFacturacion = facturaBIBusiness.totalesFacturas(dtoFacturacion);
                            if (dtoFacturacion != null) {
                                maxFacturaAnt = dtoFacturacion.getImporteMax();
                                minFacturaAnt = dtoFacturacion.getImporteMin();
                                medFacturaAnt = dtoFacturacion.getTotPagar();
                                totalAnt = dtoFacturacion.getTotFactura();
                            }
                        }
                    }
                }
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }
    }

    private PeriodosBIDTO obtenerPeriodoAnterior() throws BusinessException, RuleException {
        PeriodosBIDTO p = periodosBIBusiness.findById(new PeriodosBIDTO(codPeriodo));
        if (p != null) {
            GregorianCalendar gc = new GregorianCalendar();
            gc.setTime(p.getFecDesde());
            gc.add(GregorianCalendar.MONTH, -1);
            PeriodosBIDTO filter = new PeriodosBIDTO();
            filter.setFecDesde(gc.getTime());
            filter.setCodCiclo(p.getCodCiclo());
            List<PeriodosBIDTO> list = periodosBIBusiness.find(filter);
            if (list != null && !list.isEmpty())
                return list.get(0);

        }
        return null;
    }

    private void lanzarFacturacion(Long clienteDesde, Long clienteHasta, int orden) {

        FacturaBIDTO factura = new FacturaBIDTO();
        factura.setCodPeriodo(codPeriodo);
        factura.setIndFormapago(codFormaPago);
        factura.setCodCliente(cliente);
        factura.setCodClienteDesde(clienteDesde);
        factura.setCodClienteHasta(clienteHasta);
        factura.setFecEmision(fecha);
        factura.setIndPacobros(pasoCobro ? 1 : null);

        if (codNumSerie != null) {
            factura.setNumSerieBIDTO(new NumSerieBIDTO());
            factura.getNumSerieBIDTO().setId(codNumSerie);
        }

        factura.setCodClienteFacturaGsParam(codClienteFacturaGsParam);

        iniEstadoFacturacion();

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // Se realiza una pausa proporcional el orden de ejecución para que en la facturación multiproceso hacer una pausa entre cada
                    // rango de clientes.
                    UtilsEnum.instance.sleep(orden * 5000l);

                    facturaBIBusiness.facturacionCiclicaMultiProceso(factura, simulacion);

                    // Establecemos aquí la pausa para permitir que el pool de la pantalla se pueda ejecutar. Cuando el facturado se ejecuta muy
                    // rápido no le da tiempo a ejecutarse
                    UtilsEnum.instance.sleep(3000);

                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                    setError();
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
                } finally {
                    finEstadoFacturacion();
                }
            }
        }).start();
    }

    private List<RangoCliente> generarRangosClienteMultiProceso(Long inicioCodCliente, Long finCodigoCliente) throws BusinessException {

        if (cliente != null || (inicioCodCliente == null && finCodigoCliente == null && procesos == 1)) {
            return Collections.singletonList(new RangoCliente());
        }

        List<RangoCliente> listRangoCliente = new ArrayList<>();

        if (inicioCodCliente == null)
            inicioCodCliente = clienteCCBusiness.minCliente();

        if (finCodigoCliente == null)
            finCodigoCliente = clienteCCBusiness.maxCliente();

        long clientesPorProceso = (finCodigoCliente - inicioCodCliente + 1) / procesos;

        if (clientesPorProceso == 0)
            clientesPorProceso = 1;

        Long codClienteDesde = null;
        Long codClienteHasta = null;
        while (inicioCodCliente <= finCodigoCliente) {
            codClienteDesde = inicioCodCliente;
            codClienteHasta = inicioCodCliente + clientesPorProceso - 1;

            if (codClienteHasta > finCodigoCliente) {
                codClienteHasta = finCodigoCliente;
            }

            listRangoCliente.add(new RangoCliente(codClienteDesde, codClienteHasta));

            inicioCodCliente += clientesPorProceso;
        }

        return listRangoCliente;
    }

    private void iniEstadoFacturacion() {
        if (procesosActivos.addAndGet(1) == 1) {
            estado = ST_FACT;
        }
    }

    private void finEstadoFacturacion() {
        if (procesosActivos.addAndGet(-1) <= 0) {
            estado = ST_FIN;
        }
    }

    public ICiclosBIBusiness getCiclosBIBusiness() {
        return ciclosBIBusiness;
    }

    public void setCiclosBIBusiness(ICiclosBIBusiness ciclosBIBusiness) {
        this.ciclosBIBusiness = ciclosBIBusiness;
    }

    public IPeriodosBIBusiness getPeriodosBIBusiness() {
        return periodosBIBusiness;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public IFormaPagoCOBusiness getFormaPagoCOBusiness() {
        return formaPagoCOBusiness;
    }

    public void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

    public IFacturaBIBusiness getFacturaBIBusiness() {
        return facturaBIBusiness;
    }

    public void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    public IFacturaSimulacionBIBusiness getFacturaSimulacionBIBusiness() {
        return facturaSimulacionBIBusiness;
    }

    public void setFacturaSimulacionBIBusiness(IFacturaSimulacionBIBusiness facturaSimulacionBIBusiness) {
        this.facturaSimulacionBIBusiness = facturaSimulacionBIBusiness;
    }

    public IIntroCarteraCOBusiness getIntroCarteraCOBusiness() {
        return introCarteraCOBusiness;
    }

    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public List<SelectItem> getCiclos() {
        return ciclos;
    }

    public void setCiclos(List<SelectItem> ciclos) {
        this.ciclos = ciclos;
    }

    public List<SelectItem> getPeriodos() {
        return periodos;
    }

    public void setPeriodos(List<SelectItem> periodos) {
        this.periodos = periodos;
    }

    public List<SelectItem> getFormasPago() {
        return formasPago;
    }

    public void setFormasPago(List<SelectItem> formasPago) {
        this.formasPago = formasPago;
    }

    public Long getCodFormaPago() {
        return codFormaPago;
    }

    public void setCodFormaPago(Long codFormaPago) {
        this.codFormaPago = codFormaPago;
    }

    public Long getCodCiclo() {
        return codCiclo;
    }

    public void setCodCiclo(Long codCiclo) {
        this.codCiclo = codCiclo;
    }

    public Long getCodPeriodo() {
        return codPeriodo;
    }

    public void setCodPeriodo(Long codPeriodo) {
        this.codPeriodo = codPeriodo;
    }

    public Long getCliente() {
        return cliente;
    }

    public void setCliente(Long cliente) {
        this.cliente = cliente;
    }

    public Long getClienteDesde() {
        return clienteDesde;
    }

    public void setClienteDesde(Long clienteDesde) {
        this.clienteDesde = clienteDesde;
    }

    public Long getClienteHasta() {
        return clienteHasta;
    }

    public void setClienteHasta(Long clienteHasta) {
        this.clienteHasta = clienteHasta;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public boolean isSimulacion() {
        return simulacion;
    }

    public void setSimulacion(boolean simulacion) {
        this.simulacion = simulacion;
    }

    public int getEstado() {
        return estado;
    }

    public void setEstado(int estado) {
        this.estado = estado;
    }

    public long getNumFacturasProcesadas() {
        return numFacturasProcesadas;
    }

    public void setNumFacturasProcesadas(long numFacturasProcesadas) {
        this.numFacturasProcesadas = numFacturasProcesadas;
    }

    public long getNumPasoCobroProcesadas() {
        return numPasoCobroProcesadas;
    }

    public void setNumPasoCobroProcesadas(long numPasoCobroProcesadas) {
        this.numPasoCobroProcesadas = numPasoCobroProcesadas;
    }

    public int getError() {
        return error;
    }

    public void setError(int error) {
        this.error = error;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public boolean isPasoCobro() {
        return pasoCobro;
    }

    public void setPasoCobro(boolean pasoCobro) {
        this.pasoCobro = pasoCobro;
    }

    public long getNumFacturasExistentes() {
        return numFacturasExistentes;
    }

    public void setNumFacturasExistentes(long numFacturasExistentes) {
        this.numFacturasExistentes = numFacturasExistentes;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

    public Double getMaxFactura() {
        return maxFactura;
    }

    public void setMaxFactura(Double maxFactura) {
        this.maxFactura = maxFactura;
    }

    public Double getMinFactura() {
        return minFactura;
    }

    public void setMinFactura(Double minFactura) {
        this.minFactura = minFactura;
    }

    public Double getMedFactura() {
        return medFactura;
    }

    public void setMedFactura(Double medFactura) {
        this.medFactura = medFactura;
    }

    public Double getTotalAnt() {
        return totalAnt;
    }

    public void setTotalAnt(Double totalAnt) {
        this.totalAnt = totalAnt;
    }

    public Double getMaxFacturaAnt() {
        return maxFacturaAnt;
    }

    public void setMaxFacturaAnt(Double maxFacturaAnt) {
        this.maxFacturaAnt = maxFacturaAnt;
    }

    public Double getMinFacturaAnt() {
        return minFacturaAnt;
    }

    public void setMinFacturaAnt(Double minFacturaAnt) {
        this.minFacturaAnt = minFacturaAnt;
    }

    public Double getMedFacturaAnt() {
        return medFacturaAnt;
    }

    public void setMedFacturaAnt(Double medFacturaAnt) {
        this.medFacturaAnt = medFacturaAnt;
    }

    public String getPeriodoAnt() {
        return periodoAnt;
    }

    public void setPeriodoAnt(String periodoAnt) {
        this.periodoAnt = periodoAnt;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public Integer getProcesos() {
        return procesos;
    }

    public void setProcesos(Integer procesos) {
        this.procesos = procesos;
    }

    public boolean isProcesosDisabled() {
        return procesosDisabled;
    }

    public void setProcesosDisabled(boolean procesosDisabled) {
        this.procesosDisabled = procesosDisabled;
    }

    public List<SelectItem> getNumSeries() {
        return numSeries;
    }

    public void setNumSeries(List<SelectItem> numSeries) {
        this.numSeries = numSeries;
    }

    public Long getCodNumSerie() {
        return codNumSerie;
    }

    public void setCodNumSerie(Long codNumSerie) {
        this.codNumSerie = codNumSerie;
    }

    public List<SelectItem> getClientesFacturasGsParam() {
        return clientesFacturasGsParam;
    }

    public void setClientesFacturasGsParam(List<SelectItem> clientesFacturasGsParam) {
        this.clientesFacturasGsParam = clientesFacturasGsParam;
    }

    public Long getCodClienteFacturaGsParam() {
        return codClienteFacturaGsParam;
    }

    public void setCodClienteFacturaGsParam(Long codClienteFacturaGsParam) {
        this.codClienteFacturaGsParam = codClienteFacturaGsParam;
    }

    public INumSerieBIBusiness getNumSerieBIBusiness() {
        return numSerieBIBusiness;
    }

    public void setNumSerieBIBusiness(INumSerieBIBusiness numSerieBIBusiness) {
        this.numSerieBIBusiness = numSerieBIBusiness;
    }

}
