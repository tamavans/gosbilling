/**
 * 
 */
package es.gossan.gosbilling.cobros.co.bean;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.codehaus.jackson.map.ObjectMapper;
import org.primefaces.model.StreamedContent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.RestUtils;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.validate.ValidateCCCIBAN;
import es.gossan.gosbilling.cajas.co.business.ControladorCajasEnum;
import es.gossan.gosbilling.cajas.co.business.ICabecerasCajaCOBusiness;
import es.gossan.gosbilling.cajas.co.business.ICajasUsuariosCOBusiness;
import es.gossan.gosbilling.cajas.co.dto.CabecerasCajaCODTO;
import es.gossan.gosbilling.cajas.co.dto.CajasCODTO;
import es.gossan.gosbilling.cajas.co.dto.CajasUsuariosCODTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteBloqueoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteBloqueoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.co.bean.FormaPagoEnum;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.cobros.co.business.ICanceladoCOBusiness;
import es.gossan.gosbilling.cobros.co.business.ICarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.business.ICollectionCOBusiness;
import es.gossan.gosbilling.cobros.co.business.ICtasPagosCOBusiness;
import es.gossan.gosbilling.cobros.co.business.IIntroCarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.business.IMotivosDevCOBusiness;
import es.gossan.gosbilling.cobros.co.business.IPasarelaPagoCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CanceladoCODTO;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.cobros.co.dto.CodigoProcesoPagoEnum;
import es.gossan.gosbilling.cobros.co.dto.CodigoProcesoPagoSubTipoEnum;
import es.gossan.gosbilling.cobros.co.dto.CollectionsCODTO;
import es.gossan.gosbilling.cobros.co.dto.IntroCarteraCODTO;
import es.gossan.gosbilling.cobros.co.dto.MotivosDevCODTO;
import es.gossan.gosbilling.cobros.co.dto.PayDTO;
import es.gossan.gosbilling.facturas.bi.bean.ModoFacturaEnum;
import es.gossan.gosbilling.facturas.bi.bean.TipoDocumentoEnum;
import es.gossan.gosbilling.facturas.bi.business.IClientesBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ClientesBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaConceptoBIDTO;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasPasosSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.re.reporting.business.IReportingBusiness;
import es.gossan.gosbilling.param.re.reporting.parser.ReportingException;

/**
 * @author jmsanchezmartagon
 * 
 */
public class GestionCobrosBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1L;

    private static final Logger log = Logger.getLogger(GestionCobrosBean.class);

    private IClienteCCBusiness clienteCCBusiness;
    private ICarteraCOBusiness carteraCOBusiness;
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private ICollectionCOBusiness collectionCOBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    private ICajasUsuariosCOBusiness cajasUsuariosCOBusiness;
    private ICabecerasCajaCOBusiness cabecerasCajaCOBusiness;
    private IClienteBloqueoCCBusiness clienteBloqueoCCBusiness;
    private ILogCCBusiness logCCBusiness;
    private ICanceladoCOBusiness canceladoCOBusiness;
    private IMotivosDevCOBusiness motivosDevCOBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IReportingBusiness reportingBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private ICtasPagosCOBusiness ctasPagosCOBusiness;
    private IClientesBIBusiness clientesBIBusiness;
    private IPasarelaPagoCOBusiness pasarelaPagoCOBusiness;

    // listado de cartera
    private List<CarteraCODTO> cartera;
    private List<CarteraCODTO> carteraRefinanciacion;
    // elementos seleccionados en el popup de ajuste interno
    private CarteraCODTO[] selectedRefinanciacion;
    // elemento seleccionado
    private CarteraCODTO selectedCartera;
    // referencia a los datos de cobros
    private List<IntroCarteraCODTO> datoscobros;
    // gestion de cobros
    private List<IntroCarteraCODTO> cobros;
    // elemento seleccionado
    private IntroCarteraCODTO selectedCobros;
    // Datos del cliente.
    private ClienteCCDTO cliente;
    // listado de formas de pago.
    private List<FormaPagoCODTO> formaPago;
    // tipos de pago manual
    private List<SelectItem> tipoPago;
    private Long tipoSelect;

    private List<SelectItem> tipoPagoSubTipo;
    private Integer tipoPagoSubTipoSelect;

    private List<SelectItem> listadoCuentas;

    private CollectionsCODTO dtoCO;
    private CarteraCODTO carteraCODTO;

    private Double totalCancelado;
    private Double totalDeuda;

    private Map<Long, String> motivos = null;

    private boolean todos = false;
    private int indTipoFormaPago = FormaPagoEnum.DEFECTO.getId();
    private int indTipoFormaPagoGen = FormaPagoEnum.DEFECTO.getId();

    private Date copiaFecGen;
    // private Date copiaFecVen;

    private String observacionesDevolucion = "";
    /*
     * popups
     */
    private boolean popupRefinanciar;
    private boolean popupPagoManual;
    private boolean popupAjusteInterno;
    private boolean popupSistemaPago;
    private boolean popupSistemaPagoGeneral;
    private boolean popupDesaplica;
    private boolean bloqueado = true;
    private boolean popupIngresoACuenta = false;

    private boolean bloqueoFechaPagoManual = false;
    private boolean mostrarCargoDevolucionPagoManual = false;

    // pago con tarjeta
    private PayDTO payDTO;

    private String outcome;

    // 0 = simplemente se paga, 1= se abre la factura, 2 = se imprime el recibo
    private int pagoEImpresion = 0;

    private StreamedContent recibo;
    // indica que la caja esta bloqueada xq se está haciendo el recuento previo al cierre.
    private boolean bloqueadoPorCaja = false;
    private Long idCaja = null;

    private String informeJustificantePago = null;
    private Boolean mostrarImporteCobroAdicional;

    private Map<Long, FacturaBIDTO> cacheFacturas = new HashMap<>();

    @Override
    public void init() {

        dtoCO = new CollectionsCODTO();
        selectedCartera = new CarteraCODTO();
        popupPagoManual = false;
        popupAjusteInterno = false;
        popupSistemaPago = false;
        popupRefinanciar = false;
        popupSistemaPagoGeneral = false;
        popupDesaplica = false;

        cliente = processRequest();
        if (cliente != null) {

            try {
                bloqueoFechaPagoManual = false;

                cliente = clienteCCBusiness.findById(cliente);
                bloqueado = clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(cliente.getId())) >= 1;

                inicializarCartera();

                formaPago = formaPagoCOBusiness.find(new FormaPagoCODTO().setIndVisibleObject(1));
                filtrarPasoCobros();

                GosUser gosUser = JSFUtils.instance.getUser();
                if (gosUser != null && !StringUtils.isBlank(gosUser.getUsername())) {
                    CajasUsuariosCODTO filtro = new CajasUsuariosCODTO();
                    filtro.setTxtUsuario(gosUser.getUsername());
                    List<CajasUsuariosCODTO> ilist = cajasUsuariosCOBusiness.find(filtro);
                    filtro = null;
                    if (ilist == null || ilist.isEmpty()) {
                        // FacesContext.getCurrentInstance().addMessage(
                        // null,
                        // new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                        // .getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_BARRAS_USUARIO_SIN_CAJA)));
                    } else {
                        idCaja = ilist.get(0).getCodCaja();
                        bloqueadoPorCaja = ControladorCajasEnum.instance.estaBloqueada(idCaja);
                    }
                }

                tipoPago = new ArrayList<SelectItem>();
                tipoPago.add(new SelectItem(CodigoProcesoPagoEnum.PAGO_MANUAL.getId(), CodigoProcesoPagoEnum.PAGO_MANUAL.getName()));
                tipoPago.add(new SelectItem(CodigoProcesoPagoEnum.PAGO_TARJETA.getId(), CodigoProcesoPagoEnum.PAGO_TARJETA.getName()));
                tipoPago.add(new SelectItem(CodigoProcesoPagoEnum.PAGO_TRANSFERENCIA.getId(), CodigoProcesoPagoEnum.PAGO_TRANSFERENCIA.getName()));
                tipoPago.add(new SelectItem(CodigoProcesoPagoEnum.PAGO_CHEQUE.getId(), CodigoProcesoPagoEnum.PAGO_CHEQUE.getName()));
                tipoPago.add(new SelectItem(CodigoProcesoPagoEnum.PAYPAL.getId(), CodigoProcesoPagoEnum.PAYPAL.getName()));
                tipoPago.add(new SelectItem(CodigoProcesoPagoEnum.PAYME.getId(), CodigoProcesoPagoEnum.PAYME.getName()));
                tipoPago.add(new SelectItem(CodigoProcesoPagoEnum.STRIPE.getId(), CodigoProcesoPagoEnum.STRIPE.getName()));
                tipoSelect = 3l;

                tipoPagoSubTipo = CodigoProcesoPagoSubTipoListSelectItem();
                tipoPagoSubTipoSelect = CodigoProcesoPagoSubTipoEnum.PAGO_EFECTIVO.getId();
                //
                // CarteraCODTO cfiltro = new CarteraCODTO();
                // cfiltro.setCodCliente(cliente.getCodCliente());
                // totalDeuda = carteraCOBusiness.deudaTotalCliente(cfiltro);

                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GC_BLQ_FEC_PAGO_MANUAL);
                bloqueoFechaPagoManual = (param != null && !StringUtils.isBlank(param.getValor())
                        && "1".equalsIgnoreCase(StringUtils.trim(param.getValor())));

                pagoEImpresion = 0;
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAGO_MANUAL_E_IMPRESION);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    try {
                        pagoEImpresion = Integer.parseInt(param.getValor());
                    } catch (Exception ex) {
                        log.debug(ex.getMessage(), ex);
                    }
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CARTERA_CONCEPTO_DEVOLUCION);
                mostrarCargoDevolucionPagoManual = param != null && !StringUtils.isBlank(param.getValor());

                informeJustificantePago = null;
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INFORME_JUSTIFICANTE_PAGO);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    informeJustificantePago = param.getValor();
                }
                param = null;

                listadoCuentas = UtilsEnum.instance.parser2SelectItem(ctasPagosCOBusiness.findAll(null));

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAGO_MANUAL_MOSTRAR_IMPORTE_COBRO_ADICIONAL);
                mostrarImporteCobroAdicional = param != null && !StringUtils.isBlank(param.getValor());

            } catch (BusinessException e) {
                cliente = null;
                log.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                cliente = null;
                log.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    private List<SelectItem> CodigoProcesoPagoSubTipoListSelectItem() {
        List<SelectItem> listSelectItem = new ArrayList<SelectItem>();

        for (CodigoProcesoPagoSubTipoEnum item : CodigoProcesoPagoSubTipoEnum.values()) {
            listSelectItem.add(new SelectItem(item.getId(), item.getName()));
        }

        return listSelectItem;
    }

    private ClienteCCDTO processRequest() {
        ClienteCCDTO cliente = null;
        String sid = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());

        if (!StringUtils.isBlank(sid)) {
            try {
                cliente = new ClienteCCDTO();
                cliente.setId(Long.parseLong(sid));
            } catch (Exception ex) {
                log.error(ex.getMessage(), ex);
                log.error("sid: " + sid);
                cliente = null;
            }

        }
        return cliente;
    }

    /**
     * @throws BusinessException
     * @throws RuleException
     */
    private void inicializarCartera() throws BusinessException, RuleException {

        // motivos de las devoluciones
        motivos = new HashMap<>();
        List<MotivosDevCODTO> elist = motivosDevCOBusiness.findAll(null);
        if (elist != null && !elist.isEmpty()) {
            for (MotivosDevCODTO m : elist) {
                motivos.put(m.getId(), m.getName());
            }
        }

        CarteraCODTO filtroCartera = new CarteraCODTO();
        filtroCartera.setCodCliente(cliente.getId());
        cartera = carteraCOBusiness.find(filtroCartera);

        if (cartera != null && !cartera.isEmpty()) {
            FacturaBIDTO factura = null;

            for (CarteraCODTO carteraLoop : cartera) {

                if (carteraLoop.getTipDocum() != null && carteraLoop.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
                    if (cacheFacturas.containsKey(carteraLoop.getFactura().getId())) {
                        carteraLoop.setName(cacheFacturas.get(carteraLoop.getFactura().getId()).getNumFactura());
                    } else {
                        factura = facturaBIBusiness.obtenerFacturaDelAbono(carteraLoop.getFactura());

                        if (factura != null && factura.getId() != null) {
                            carteraLoop.setName(factura.getNumFactura());
                            cacheFacturas.put(factura.getId(), factura);
                        }
                    }
                }

                if (carteraLoop.getFactura() != null && carteraLoop.getFactura().getId() != null && carteraLoop.getFactura().getId() > 0) {
                    if (cacheFacturas.containsKey(carteraLoop.getFactura().getId())) {
                        carteraLoop.setFactura(cacheFacturas.get(carteraLoop.getFactura().getId()));
                    } else {
                        factura = facturaBIBusiness.findHeader(carteraLoop.getFactura());

                        if (factura != null && factura.getId() != null) {
                            carteraLoop.setFactura(factura);
                            cacheFacturas.put(factura.getId(), factura);
                        }
                    }
                }
            }
        }

        IntroCarteraCODTO filtroIntroCartera = new IntroCarteraCODTO();
        filtroIntroCartera.setCodCliente(cliente.getCodCliente());
        datoscobros = introCarteraCOBusiness.find(filtroIntroCartera);

        if (datoscobros != null && !datoscobros.isEmpty()) {
            FacturaBIDTO factura = null;

            for (IntroCarteraCODTO introCarteraLoop : datoscobros) {

                if (introCarteraLoop.getIndDesaplicado() != null && introCarteraLoop.getIndDesaplicado() > 0
                        && motivos.containsKey(introCarteraLoop.getIndDesaplicado())) {
                    introCarteraLoop.setDescription(motivos.get(introCarteraLoop.getIndDesaplicado()));
                }

                if (introCarteraLoop.getTipDocum() != null && introCarteraLoop.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
                    if (cacheFacturas.containsKey(introCarteraLoop.getFactura().getId())) {
                        introCarteraLoop.setName(cacheFacturas.get(introCarteraLoop.getFactura().getId()).getNumFactura());
                    } else {
                        factura = facturaBIBusiness.obtenerFacturaDelAbono(introCarteraLoop.getFactura());

                        if (factura != null && factura.getId() != null) {
                            introCarteraLoop.setName(factura.getNumFactura());
                            cacheFacturas.put(factura.getId(), factura);
                        }
                    }
                }

                if (introCarteraLoop.getFactura() != null && introCarteraLoop.getFactura().getId() != null
                        && introCarteraLoop.getFactura().getId() > 0) {
                    if (cacheFacturas.containsKey(introCarteraLoop.getFactura().getId())) {
                        introCarteraLoop.setFactura(cacheFacturas.get(introCarteraLoop.getFactura().getId()));
                    } else {
                        factura = facturaBIBusiness.findHeader(introCarteraLoop.getFactura());

                        if (factura != null && factura.getId() != null) {
                            introCarteraLoop.setFactura(factura);
                            cacheFacturas.put(factura.getId(), factura);
                        }
                    }
                }
            }
        }

        todos = !todos;

        aplicarFiltro(null);

        CanceladoCODTO filtroCancelado = new CanceladoCODTO();
        filtroCancelado.setCodCliente(cliente.getId());
        totalCancelado = canceladoCOBusiness.totalDeudaCancelada(filtroCancelado);

        if (totalCancelado == null) {
            totalCancelado = 0.0;
        }

        filtroCartera = new CarteraCODTO();
        filtroCartera.setCodCliente(cliente.getCodCliente());
        totalDeuda = carteraCOBusiness.deudaTotalCliente(filtroCartera);
    }

    public void redireccionCliente(ActionEvent evt) {
        if (cliente != null && cliente.getId() != null && cliente.getCodSec() != null) {
            outcome = StaticRed.EDITAR_CLIENTE + "?faces-redirect=true&amp;id=" + cliente.getId() + "&amp;codSec=" + cliente.getCodSec();
        }
    }

    public String redireccion() {
        return outcome;
    }

    // acción de la pantalla principal
    public void refinanciar(ActionEvent evt) {
        dtoCO = new CollectionsCODTO();
        dtoCO.setImpSegur(new Double(0.0));
        indTipoFormaPago = FormaPagoEnum.DEFECTO.getId();
        carteraRefinanciacion = new ArrayList<CarteraCODTO>();
        if (cartera != null && !cartera.isEmpty()) {
            for (CarteraCODTO e : cartera) {
                if (e.getTipDocum() != null && e.getTipDocum().longValue() != TipoDocumentoEnum.ABONO.getId()) {
                    carteraRefinanciacion.add(e);
                }
            }
        }
        popupRefinanciar = true;
    }

    // acción del popup
    public void realizarRefinanciacion(ActionEvent evt) {
        boolean valid = true;

        if (dtoCO.getFecIni() == null) {
            valid = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_VALIDAR_FECH_VENCIMIENTO)));
        }

        GregorianCalendar gc = new GregorianCalendar();
        gc.setTime(new Date());
        gc.set(GregorianCalendar.DAY_OF_MONTH, 1);
        if (dtoCO.getFecIni() != null && UtilsEnum.instance.compararFechas(dtoCO.getFecIni(), gc.getTime()) < 0) {
            valid = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_VALIDAR_FECH_VENCIMIENTO_SUPERIOR)));
        }
        gc = null;

        if (dtoCO.getNumMeses() == null || dtoCO.getNumMeses().intValue() <= 0) {
            valid = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_VALIDAR_VAL_MESES)));
        }

        if (selectedRefinanciacion == null || selectedRefinanciacion.length == 0) {
            valid = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_VALIDAR_FACTURAS)));
        }

        if (valid) {
            dtoCO.setDeuda(Arrays.asList(selectedRefinanciacion));
            try {
                dtoCO.setCodCliente(cliente.getId());
                dtoCO.setTitular(cliente.getTxtNombre() + (StringUtils.isBlank(cliente.getTxtApellido()) ? "" : cliente.getTxtApellido())
                        + (StringUtils.isBlank(cliente.getTxtLastApellido()) ? "" : cliente.getTxtLastApellido()));
                if (dtoCO.getCodFormaPago() == null) {
                    dtoCO.setCodFormaPago(selectedRefinanciacion[0].getIndFormapago());
                    dtoCO.setTxtFormaPago(selectedRefinanciacion[0].getTxtNumformatopago());
                }
                this.collectionCOBusiness.refinanciarDeuda(dtoCO);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_DEUDA_REFINANCIADA)));
                popupRefinanciar = false;
                inicializarCartera();

            } catch (BusinessException e) {
                log.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                log.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public void cancelar(ActionEvent event) {
        popupRefinanciar = false;
        popupAjusteInterno = false;
        popupPagoManual = false;
        popupSistemaPago = false;
        popupSistemaPagoGeneral = false;
        popupIngresoACuenta = false;
    }

    // acción general de la pantalla principal
    public void cambioSPago(ActionEvent evt) {
        dtoCO = new CollectionsCODTO();
        indTipoFormaPagoGen = FormaPagoEnum.DEFECTO.getId();
        popupSistemaPagoGeneral = true;
    }

    // acción del popup de cambio sistema pago.
    public void realizarCambioSPago(ActionEvent evt) {

        boolean valid = true;
        if (dtoCO.getCodFormaPago() == null) {
            valid = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_VALIDAR_FORMA_PAGO)));
        }

        if (indTipoFormaPagoGen == FormaPagoEnum.DOMICILIACION.getId() && !StringUtils.isBlank(dtoCO.getTxtFormaPago())) {
            String ccc = StringUtils.upperCase(dtoCO.getTxtFormaPago().replaceAll("-", "").replaceAll(" ", ""));
            if (!ValidateCCCIBAN.instance.validarIBAN(ccc)) {
                valid = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CCC_NVALID)));
            } else {
                if (valid) {
                    dtoCO.setTxtFormaPago(ccc);
                }
            }
        }

        if (valid) {
            try {
                if (cartera != null && !cartera.isEmpty()) {
                    for (CarteraCODTO item : cartera) {
                        item.setIndFormapago(dtoCO.getCodFormaPago());
                        item.setTxtNumformatopago(dtoCO.getTxtFormaPago());
                        item.setCodCliente(cliente.getCodCliente());
                        if (StringUtils.isBlank(cliente.getTxtTitular())) {
                            String nombre = cliente.getTxtNombre();
                            if (!StringUtils.isBlank(cliente.getTxtApellido())) {
                                nombre += " " + cliente.getTxtApellido();
                            }
                            if (!StringUtils.isBlank(cliente.getTxtLastApellido())) {
                                nombre += " " + cliente.getTxtLastApellido();
                            }
                            item.setTxtTitular(nombre);
                        } else {
                            item.setTxtTitular(cliente.getTxtTitular());
                        }
                        carteraCOBusiness.modify(item);
                    }
                }
                inicializarCartera();
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_SISTEMA_PAGO_ACTUALIZADO)));
                popupSistemaPagoGeneral = false;

                LogCCDTO log = new LogCCDTO();
                log.setClase(GestionCobrosBean.class);
                log.setCodCliente(String.valueOf(cliente.getId()));
                log.setTxtOperacion(LogCCBusiness.OPERACION.CAMBIO_SISTEMA_PAGO_GENERAL.name());
                log.setDescription("Cambiar Sistema Pago General [forma pago: " + String.valueOf(dtoCO.getCodFormaPago()) + "; ccc:"
                        + (dtoCO.getTxtFormaPago() != null ? dtoCO.getTxtFormaPago() : "null") + "] ");
                logCCBusiness.create(log);

            } catch (BusinessException e) {
                log.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                log.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }

        }
    }

    private int buscarIndTipoFormaPago(Long codFormaPago) {
        for (FormaPagoCODTO item : formaPago) {
            if (item.getId().longValue() == codFormaPago) {
                if (item.getCodN19() != null && item.getCodN19() > 0) {
                    return FormaPagoEnum.DOMICILIACION.getId();
                } else {
                    return item.getIndTipo();
                }
            }
        }

        return FormaPagoEnum.DEFECTO.getId();
    }

    public void handleFormaPagoGeneral() {
        indTipoFormaPagoGen = FormaPagoEnum.DEFECTO.getId();
        if (dtoCO != null) {
            dtoCO.setTxtFormaPago("");
            if (dtoCO.getCodFormaPago() != null && formaPago != null) {
                indTipoFormaPagoGen = buscarIndTipoFormaPago(dtoCO.getCodFormaPago().longValue());
                if (indTipoFormaPagoGen == FormaPagoEnum.DOMICILIACION.getId()) {
                    if (buscarIndTipoFormaPago(cliente.getFormapago().getId()) == FormaPagoEnum.DOMICILIACION.getId()) {
                        dtoCO.setTxtFormaPago(cliente.getTxtNumformatopago());
                    }
                } else if (indTipoFormaPagoGen == FormaPagoEnum.TARJETA.getId()) {
                    if (buscarIndTipoFormaPago(cliente.getFormapago().getId()) == FormaPagoEnum.TARJETA.getId()) {
                        dtoCO.setTxtFormaPago(cliente.getTxtNumformatopago());
                    }
                }
            }
        }
    }

    public void prepagoTelefonico(ActionEvent evt) {
        // TODO: No será implementado de momento.
    }

    /**
     * acción de las facturas mostradas en cobros
     * 
     * @param evt
     */
    public void pagoManual(ActionEvent evt) {
        if (ControladorCajasEnum.instance.estaBloqueada(idCaja)) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_AVISO_BLOQUEO)));
        } else {
            if (selectedCartera != null) {
                dtoCO = new CollectionsCODTO();
                dtoCO.setCodCliente(this.selectedCartera.getCodCliente());
                dtoCO.setCodFormaPago(this.selectedCartera.getIndFormapago());
                dtoCO.setTxtFormaPago(this.selectedCartera.getTxtNumformatopago());
                if (this.selectedCartera.getFactura() != null) {
                    dtoCO.setNumfactinterno(this.selectedCartera.getFactura().getId());
                    dtoCO.setNumFact(this.selectedCartera.getFactura().getNumFactura());
                }
                dtoCO.setCodtipdocum(this.selectedCartera.getTipDocum() != null ? this.selectedCartera.getTipDocum().intValue() : null);
                if (this.selectedCartera.getTipDocum() != null && this.selectedCartera.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
                    dtoCO.setImporte(Math.abs(this.selectedCartera.getImpHaber()) * -1);
                } else {
                    dtoCO.setImporte(this.selectedCartera.getImpDebe());
                }
                dtoCO.setFecCargo(new Date());
                dtoCO.setFecIntro(new Date());
                dtoCO.setRealizaPago(3);
                dtoCO.setCodProceso(CodigoProcesoPagoEnum.PAGO_MANUAL.getId()); // 3
                dtoCO.setCodIntroCartera(selectedCartera.getId());

                popupPagoManual = true;
            }
        }
    }

    /***
     * acción del popup
     * 
     * @param evt
     */
    public void realizarPagoManual(ActionEvent evt) {
        boolean valid = true;

        if (dtoCO.getFecCargo() == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_FECHA_CARGO)));
            valid = false;
        }

        if (dtoCO.getImporte() == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_IMP_OBLIGATORIO)));
            valid = false;
        }

        if (dtoCO.getCodtipdocum() != null && TipoDocumentoEnum.ABONO.getId() == dtoCO.getCodtipdocum().longValue()) {
            if (dtoCO.getImporte() != null && dtoCO.getImporte().doubleValue() > 0.0) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_IMPORTE_NEGATIVO)));
                valid = false;
            }

            if (valid && Math.abs(dtoCO.getImporte()) > selectedCartera.getImpSaldo()) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_CANTIDAD_ABONAR)));
                valid = false;
            }
        } else {
            if (dtoCO.getImporte() != null && dtoCO.getImporte().doubleValue() <= 0.0) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_IMP_SUP_CERO)));
                valid = false;
            }
        }

        if (valid) {
            try {

                Long codCabeceraCaja = null;

                if (idCaja != null) {
                    CabecerasCajaCODTO cabecera = new CabecerasCajaCODTO();
                    cabecera.setCaja(new CajasCODTO(idCaja));
                    cabecera.setActiva(true);
                    List<CabecerasCajaCODTO> clist = cabecerasCajaCOBusiness.find(cabecera);
                    if (clist != null && !clist.isEmpty()) {
                        codCabeceraCaja = clist.get(0).getId();
                    } else {
                        codCabeceraCaja = null;
                    }
                }

                dtoCO.setCodProceso((tipoSelect != null) ? tipoSelect.intValue() : CodigoProcesoPagoEnum.PAGO_MANUAL.getId());
                // ((tipoSelect != null) ? tipoSelect.intValue() : 3);
                dtoCO.setCodCabeceraCaja(codCabeceraCaja);

                if (Boolean.TRUE.equals(dtoCO.getCheckCargoDevolucion()) && dtoCO.getImporteDevolucion() != null
                        && dtoCO.getImporteDevolucion().doubleValue() > 0) {
                    if (!facturaBIBusiness.comprobarEstadoProceso()) {
                        facturaBIBusiness.arrancarProceso();
                        // FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        // UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_INMEDIATA_PROCESO_ARRANCADO)));
                    }
                    FacturaBIDTO fbi = crearEnCobroFacturaDevolucion(dtoCO.getNumFact());
                    if (fbi != null && fbi.getId() != null) {
                        CollectionsCODTO cdto = new CollectionsCODTO();
                        try {
                            BeanUtils.copyProperties(cdto, dtoCO);
                        } catch (IllegalAccessException | InvocationTargetException e) {
                            log.error(e.getMessage(), e);
                        }
                        cdto.setNumfactinterno(fbi.getId());
                        cdto.setNumFact(fbi.getNumFactura());
                        List<CarteraCODTO> cartera = carteraCOBusiness.find(new CarteraCODTO(fbi));
                        if (cartera != null && !cartera.isEmpty()) {
                            CarteraCODTO c = cartera.get(0);
                            cdto.setImporte(c.getImpDebe());
                            cdto.setCodIntroCartera(c.getId());
                            if (fbi.getConceptos() != null && !fbi.getConceptos().isEmpty())
                                cdto.setTxtObservaciones(fbi.getConceptos().get(0).getDesConcepto());
                            collectionCOBusiness.vfnPagos(cdto);
                        }
                    }
                }

                collectionCOBusiness.vfnPagos(dtoCO);
                popupPagoManual = false;
                inicializarCartera();
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_PAGO_MANUAL)));
                popupRefinanciar = false;

                if (!StringUtils.isBlank(dtoCO.getNumFact()) && dtoCO.getNumfactinterno() != null) {
                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
                    switch (pagoEImpresion) {
                        case 1: // impresion como factura
                            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.TIPO_IMPRESION, "factura");
                            break;
                        case 2: // impresion como recibo
                            prepararRecibo();
                            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.TIPO_IMPRESION, "recibo");
                            break;
                        case 3: // impresion en funcion del tipo documetno
                            Long tipDocum = facturaBIBusiness.obtenerTipoDocumento(new FacturaBIDTO(dtoCO.getNumfactinterno()));
                            if (tipDocum != null && tipDocum.intValue() == 8) {
                                prepararRecibo();
                                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.TIPO_IMPRESION, "recibo");
                            } else {
                                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.TIPO_IMPRESION, "factura");
                            }
                            break;
                        default:
                            break;
                    }
                }
            } catch (BusinessException e) {
                log.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                log.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }

        }
    }

    private FacturaBIDTO crearEnCobroFacturaDevolucion(String nombreFactura) throws BusinessException {
        FacturaBIDTO fd = new FacturaBIDTO();
        ParamGSDTO param = null;
        try {
            FacturaConceptoBIDTO concepto = new FacturaConceptoBIDTO();
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CARTERA_CONCEPTO_DEVOLUCION);
            concepto.setCodConcepto(Long.parseLong(param.getValor()));
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CARTERA_CONCEPTO_DESC_DEVOLUCION);
            concepto.setDesConcepto(param.getValor() + " " + nombreFactura);

            if (concepto != null && !StringUtils.isBlank(concepto.getDesConcepto()) && concepto.getCodConcepto() != null) {
                ClientesBIDTO bcliente = clientesBIBusiness.findById(new ClientesBIDTO(cliente.getCodCliente()));
                fd.setCodCliente(cliente.getId());
                fd.setId(null);
                fd.setNumFactura(null);
                fd.setFecVencimiento(new Date());
                fd.setFecEmision(new Date());
                fd.setModoFactura(ModoFacturaEnum.INMEDIATA.getValue());
                List<FacturaConceptoBIDTO> c = new ArrayList<FacturaConceptoBIDTO>();
                concepto.setFactura(fd);
                concepto.setNumUnidades(1d);
                concepto.setImpConcepto(dtoCO.getImporteDevolucion());
                c.add(concepto);
                Long numf = facturaBIBusiness.crearFactura(bcliente, fd, c, LogCCBusiness.OPERACION.CREAR_FACTURA);
                if (numf != null) {
                    fd.setId(numf);
                    fd.setConceptos(c);
                    facturaBIBusiness.pasoACobros(new FacturaBIDTO(numf));
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "NF null!");
                }

            }
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return fd;
    }

    private void prepararRecibo() {
        recibo = null;

        try {
            recibo = reportingBusiness.generarRecibo(dtoCO.getNumfactinterno(), dtoCO.getNumFact());
            if (recibo != null && recibo.getStream() != null) {
                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.TRUE);
            }
        } catch (BusinessException e) {
            log.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            log.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (ReportingException e) {
            log.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
    }

    /**
     * accion popup de ajuste
     * 
     * @param evt
     */
    public void ajuste(ActionEvent evt) {

        if (this.selectedCartera.getTipDocum() != null && this.selectedCartera.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_ERROR_AJUSTE_INTERNO_ABONO)));
            popupAjusteInterno = false;
        } else {

            dtoCO = new CollectionsCODTO();
            dtoCO.setCodCliente(this.selectedCartera.getCodCliente());
            dtoCO.setCodFormaPago(this.selectedCartera.getIndFormapago());
            dtoCO.setTxtFormaPago(this.selectedCartera.getTxtNumformatopago());
            dtoCO.setNumfactinterno(this.selectedCartera.getFactura().getId());
            dtoCO.setNumFact(this.selectedCartera.getFactura().getNumFactura());
            dtoCO.setCodtipdocum(this.selectedCartera.getTipDocum() != null ? this.selectedCartera.getTipDocum().intValue() : null);
            dtoCO.setImporte(this.selectedCartera.getImpDebe());
            dtoCO.setFecCargo(new Date());
            dtoCO.setRealizaPago(2);
            dtoCO.setCodProceso(CodigoProcesoPagoEnum.AJUSTE_INTERNO.getId()); // 2
            dtoCO.setCodIntroCartera(selectedCartera.getId());

            popupAjusteInterno = true;
        }
    }

    /**
     * realiza el ajuste interno
     * 
     * @param evt
     */
    public void realizarAjuste(ActionEvent evt) {

        boolean valid = true;

        if (dtoCO.getFecCargo() == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_FECHA_CARGO)));
            valid = false;
        }

        if (dtoCO.getImporte() == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_IMP_OBLIGATORIO)));
            valid = false;
        }

        if (dtoCO.getImporte() != null && dtoCO.getImporte().doubleValue() <= 0.0) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_IMP_SUP_CERO)));
            valid = false;
        }

        if (valid) {
            try {
                // Ojo este código no tiene transaccionabilidad, si fuese necesario debería estar en un método de negocio.
                collectionCOBusiness.vfnPagos(dtoCO);
                popupAjusteInterno = false;

                // IntroCarteraCODTO intro = new IntroCarteraCODTO();
                // intro.setCodIntroCartera(selectedCartera.getId());
                // intro.setTxtObservaciones(dtoCO.getTxtObservaciones());
                // introCarteraCOBusiness.modify(intro);
                //
                // intro.setFactura(selectedCartera.getFactura());
                // list = introCarteraCOBusiness.obtenerCodIncidencias(intro);
                // if (list != null && !list.isEmpty()) {
                // for (IntroCarteraCODTO item : list) {
                // incidenciasPasosSPBusiness.avanzarIncidencia(new IncidenciasPasosSPDTO(item.getCodIncidencia()));
                // }
                // }

                inicializarCartera();
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_AJUSTE_INTERNO)));
                popupRefinanciar = false;

            } catch (BusinessException e) {
                log.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                log.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }

        }
    }

    /**
     * abre el popup cambio de pago
     * 
     * @param evt
     */
    public void cambioSPagoElemento(ActionEvent evt) {
        popupSistemaPago = true;
        handleFormaPagoSelect();
        if (this.selectedCartera != null && this.selectedCartera.getIndFormapago() != null) {
            copiaFecGen = this.selectedCartera.getFecGeneracion();

            if (this.selectedCartera.getFecGeneracion() == null) {
                this.selectedCartera.setFecGeneracion(new Date());
            }
            if (indTipoFormaPago == FormaPagoEnum.DOMICILIACION.getId() && StringUtils.isBlank(this.selectedCartera.getTxtNumformatopago())) {
                this.selectedCartera.setTxtNumformatopago(cliente.getTxtNumformatopago());
            }
        }
    }

    public void cancelarCambioSPagoElemento(ActionEvent evt) {
        popupSistemaPago = false;
        selectedCartera.setFecGeneracion(copiaFecGen);
    }

    /**
     * realiza el cambio del sistema de pago para el elementos seleccionado
     * 
     * @param evt
     */
    public void realizarCambioSPagoElemento(ActionEvent evt) {
        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.FALSE);
        boolean valid = true;
        if (selectedCartera.getIndFormapago() == null) {
            valid = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_VALIDAR_CSP_FORMA_PAGO)));
        }

        // if (selectedCartera.getFecGeneracion() == null) {
        // valid = false;
        // FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
        // UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_VALIDAR_CSP_FECH_GENERACION)));
        // }

        if (selectedCartera.getFecVencimiento() == null) {
            valid = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_VALIDAR_CSP_FECH_VENCIMIENTO)));
        }

        if (indTipoFormaPago == FormaPagoEnum.DOMICILIACION.getId() && !StringUtils.isBlank(selectedCartera.getTxtNumformatopago())) {
            String ccc = StringUtils.upperCase(selectedCartera.getTxtNumformatopago().replaceAll("-", "").replaceAll(" ", ""));
            if (!ValidateCCCIBAN.instance.validarIBAN(ccc)) {
                valid = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CCC_NVALID)));
            } else {
                if (valid) {
                    selectedCartera.setTxtNumformatopago(ccc);
                }
            }
        }

        if (valid) {
            try {
                selectedCartera.setCodCliente(cliente.getCodCliente());
                if (StringUtils.isBlank(cliente.getTxtTitular())) {
                    String nombre = cliente.getTxtNombre();
                    if (!StringUtils.isBlank(cliente.getTxtApellido())) {
                        nombre += " " + cliente.getTxtApellido();
                    }
                    if (!StringUtils.isBlank(cliente.getTxtLastApellido())) {
                        nombre += " " + cliente.getTxtLastApellido();
                    }
                    selectedCartera.setTxtTitular(nombre);
                } else {
                    selectedCartera.setTxtTitular(cliente.getTxtTitular());
                }
                carteraCOBusiness.modify(selectedCartera);
                if (selectedCartera.getFactura() != null && selectedCartera.getFactura().getId() != null) {
                    IntroCarteraCODTO intro = new IntroCarteraCODTO();
                    intro.setFactura(selectedCartera.getFactura());
                    List<IntroCarteraCODTO> list = introCarteraCOBusiness.obtenerCodIncidencias(intro);
                    if (list != null && !list.isEmpty()) {
                        for (IntroCarteraCODTO item : list) {
                            incidenciasPasosSPBusiness.avanzarIncidencia(new IncidenciasPasosSPDTO(item.getCodIncidencia()));
                        }
                    }
                }
                inicializarCartera();
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_SISTEMA_PAGO_ACTUALIZADO)));
                popupSistemaPago = false;
                copiaFecGen = null;

                LogCCDTO log = new LogCCDTO();
                log.setClase(GestionCobrosBean.class);
                log.setCodCliente(String.valueOf(cliente.getId()));
                log.setTxtOperacion(LogCCBusiness.OPERACION.CAMBIO_SISTEMA_PAGO_ELEMENTO.name());
                log.setDescription("Cambio sistema pago elemento [nf: "
                        + String.valueOf(selectedCartera.getFactura() != null ? selectedCartera.getFactura().getId() : "null") + "; fpago:"
                        + String.valueOf(selectedCartera.getIndFormapago()) + "; ccc: " + String.valueOf(selectedCartera.getTxtNumformatopago())
                        + "] ");
                logCCBusiness.create(log);

                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.TRUE);
                // copiaFecVen = null;
            } catch (BusinessException e) {
                log.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                log.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public void handleFormaPagoSelect() {
        indTipoFormaPago = FormaPagoEnum.DEFECTO.getId();
        if (selectedCartera != null) {
            selectedCartera.setTxtNumformatopago("");
            if (selectedCartera.getIndFormapago() != null && formaPago != null) {
                indTipoFormaPago = buscarIndTipoFormaPago(selectedCartera.getIndFormapago());
                if (indTipoFormaPago == FormaPagoEnum.DOMICILIACION.getId()) {
                    if (buscarIndTipoFormaPago(cliente.getFormapago().getId()) == FormaPagoEnum.DOMICILIACION.getId()) {
                        selectedCartera.setTxtNumformatopago(cliente.getTxtNumformatopago());
                    }
                } else if (indTipoFormaPago == FormaPagoEnum.TARJETA.getId()) {
                    if (buscarIndTipoFormaPago(cliente.getFormapago().getId()) == FormaPagoEnum.TARJETA.getId()) {
                        selectedCartera.setTxtNumformatopago(cliente.getTxtNumformatopago());
                    }
                }
            }
        }
    }

    public void handleFormaPagoSelectDTOCO() {
        indTipoFormaPago = FormaPagoEnum.DEFECTO.getId();
        if (dtoCO != null) {
            dtoCO.setTxtFormaPago("");
            if (dtoCO.getCodFormaPago() != null && formaPago != null) {
                indTipoFormaPago = buscarIndTipoFormaPago(dtoCO.getCodFormaPago());
                if (indTipoFormaPago == FormaPagoEnum.DOMICILIACION.getId()) {
                    if (buscarIndTipoFormaPago(cliente.getFormapago().getId()) == FormaPagoEnum.DOMICILIACION.getId()) {
                        dtoCO.setTxtFormaPago(cliente.getTxtNumformatopago());
                    }
                } else if (indTipoFormaPago == FormaPagoEnum.TARJETA.getId()) {
                    if (buscarIndTipoFormaPago(cliente.getFormapago().getId()) == FormaPagoEnum.TARJETA.getId()) {
                        dtoCO.setTxtFormaPago(cliente.getTxtNumformatopago());
                    }
                }
            }
        }
    }

    public void cerrarDesaplicar(ActionEvent evt) {
        popupDesaplica = false;
    }

    public void preparaDesaplicar(ActionEvent evt) {
        if (ControladorCajasEnum.instance.estaBloqueada(idCaja)) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_AVISO_BLOQUEO)));
        } else {
            selectedCobros = (IntroCarteraCODTO) evt.getComponent().getAttributes().get("ele");
            popupDesaplica = selectedCobros != null;
            observacionesDevolucion = "";
        }
    }

    public void desaplicar(ActionEvent evt) {
        popupDesaplica = false;

        if (selectedCobros != null) {
            try {

                Long codCabeceraCaja = null;

                CabecerasCajaCODTO cabecera = new CabecerasCajaCODTO();
                cabecera.setCaja(new CajasCODTO(idCaja));
                cabecera.setActiva(true);
                List<CabecerasCajaCODTO> clist = cabecerasCajaCOBusiness.find(cabecera);
                if (clist != null && !clist.isEmpty()) {
                    codCabeceraCaja = clist.get(0).getId();
                } else {
                    codCabeceraCaja = null;
                }

                // Negocio collections.desaplicar.
                CollectionsCODTO dto = new CollectionsCODTO();
                dto.setCodIntroCartera(selectedCobros.getCodIntroCartera());
                dto.setCodCausa(null);
                dto.setNomFichero(null);
                dto.setTxtObservaciones(observacionesDevolucion);
                dto.setCodCabeceraCaja(codCabeceraCaja);
                collectionCOBusiness.bfnDesAplicarPago(dto);
                inicializarCartera();

                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_DESAPLICAR)));

            } catch (BusinessException e) {
                log.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                log.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public void aplicarFiltro(ActionEvent evt) {
        if (todos) {
            filtrarPasoCobros();
        } else {
            todos = true;
            cobros = datoscobros;
        }
    }

    private void filtrarPasoCobros() {
        cobros = new ArrayList<IntroCarteraCODTO>();
        if (datoscobros != null && !datoscobros.isEmpty()) {
            for (IntroCarteraCODTO intro : datoscobros) {
                if (intro.getCodOrigenIntro() != null && intro.getCodOrigenIntro().longValue() != CodigoProcesoPagoEnum.PASO_COBROS.getId()
                        && intro.getCodOrigenIntro().longValue() != CodigoProcesoPagoEnum.REFINANCIACION.getId()) {
                    cobros.add(intro);
                }
            }
        }
        todos = false;
    }

    /**
     * refrescarAjusteInterno
     */
    private void refrescarAjusteInterno() {
        Double impTotal = new Double(0.0);

        if (selectedRefinanciacion != null && selectedRefinanciacion.length > 0) {
            for (CarteraCODTO item : selectedRefinanciacion) {
                impTotal += item.getImpDebe();
            }
        }
        dtoCO.setImpSegur(impTotal);
    }

    public void ingresoACuenta(ActionEvent evt) {
        if (ControladorCajasEnum.instance.estaBloqueada(idCaja)) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_AVISO_BLOQUEO)));
        } else {
            popupIngresoACuenta = true;
            dtoCO = new CollectionsCODTO();
            dtoCO.setImporte(0d);
            dtoCO.setCodProceso(CodigoProcesoPagoEnum.INGRESO_A_CUENTA.getId());
            dtoCO.setCodProcesoSubtipo(CodigoProcesoPagoSubTipoEnum.PAGO_EFECTIVO.getId());
        }
    }

    public void realizarIngresoACuenta(ActionEvent evt) {
        if (dtoCO.getImporte() != null && dtoCO.getImporte() > 0) {
            try {

                Long codCabeceraCaja = null;

                CabecerasCajaCODTO cabecera = new CabecerasCajaCODTO();
                cabecera.setCaja(new CajasCODTO(idCaja));
                cabecera.setActiva(true);
                List<CabecerasCajaCODTO> clist = cabecerasCajaCOBusiness.find(cabecera);

                dtoCO.setCodProcesoSubtipo(this.tipoPagoSubTipoSelect);

                if (dtoCO.getCodProcesoSubtipo() == CodigoProcesoPagoSubTipoEnum.PAGO_EFECTIVO.getId() && clist != null && !clist.isEmpty()) {
                    codCabeceraCaja = clist.get(0).getId();
                } else {
                    codCabeceraCaja = null;
                }

                dtoCO.setCodCliente(this.cliente.getId());
                dtoCO.setTitular(cliente.getTxtNombre() + (StringUtils.isBlank(cliente.getTxtApellido()) ? "" : cliente.getTxtApellido())
                        + (StringUtils.isBlank(cliente.getTxtLastApellido()) ? "" : cliente.getTxtLastApellido()));
                dtoCO.setCodFormaPago(cliente.getFormapago().getId());
                dtoCO.setTxtFormaPago(cliente.getTxtNumformatopago());
                dtoCO.setCodCabeceraCaja(codCabeceraCaja);
                collectionCOBusiness.ingresoACuenta(dtoCO);
                inicializarCartera();
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_EXITO_INGRESO_CUENTA)));
                popupIngresoACuenta = false;
            } catch (BusinessException e) {
                log.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                cliente = null;
                log.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_ERROR_INGRESO_CUENTA)));
        }
    }

    /**
     * acción de las facturas mostradas en cobros
     * 
     * @param evt
     */
    public void amortizar(ActionEvent evt) {
        Double importeAmortizado;

        if (selectedCartera != null) {
            if (selectedCartera.getTipDocum() != null && selectedCartera.getTipDocum().longValue() != TipoDocumentoEnum.ABONO.getId()
                    && selectedCartera.getImpDebe() != null && selectedCartera.getImpDebe() > 0) {

                dtoCO = new CollectionsCODTO();
                dtoCO.setCodCliente(this.selectedCartera.getCodCliente());
                if (this.selectedCartera.getFactura() != null) {
                    dtoCO.setNumfactinterno(this.selectedCartera.getFactura().getId());
                    dtoCO.setNumFact(this.selectedCartera.getFactura().getNumFactura());
                }
                dtoCO.setTipDocum(selectedCartera.getTipDocum());
                dtoCO.setCodIntroCartera(selectedCartera.getId());

                try {

                    importeAmortizado = collectionCOBusiness.amortizar(dtoCO);

                    if (importeAmortizado == 0) {
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_ERROR_AMORTIZAR_NO_VALIDAD)));
                    } else {
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_ERROR_AMORTIZAR_INFO, dtoCO.getNumFact())));
                    }

                    inicializarCartera();
                } catch (BusinessException e) {
                    log.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                } catch (RuleException e) {
                    log.debug(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                }
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_ERROR_AMORTIZAR_ABONO)));
            }
        }
    }

    public void pagoTarjeta() {
        if (selectedCartera != null) {
            try {
                pasarelaPagoCOBusiness.sendCharge(selectedCartera);

                inicializarCartera();

                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_PAGO_MANUAL)));

                if (!StringUtils.isBlank(dtoCO.getNumFact()) && dtoCO.getNumfactinterno() != null) {
                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
                    switch (pagoEImpresion) {
                        case 1: // impresion como factura
                            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.TIPO_IMPRESION, "factura");
                            break;
                        case 2: // impresion como recibo
                            prepararRecibo();
                            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.TIPO_IMPRESION, "recibo");
                            break;
                        case 3: // impresion en funcion del tipo documetno
                            Long tipDocum = facturaBIBusiness.obtenerTipoDocumento(new FacturaBIDTO(dtoCO.getNumfactinterno()));
                            if (tipDocum != null && tipDocum.intValue() == 8) {
                                prepararRecibo();
                                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.TIPO_IMPRESION, "recibo");
                            } else {
                                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.TIPO_IMPRESION, "factura");
                            }
                            break;
                        default:
                            break;
                    }
                }
            } catch (BusinessException e) {
                log.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FAIL)));
            } catch (RuleException e) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public void pagoTarjetaTPV() {
        String url = null;
        if (selectedCartera != null) {
            try {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_EXTERNOS);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    url = param.getValor() + "&PagoTarjeta=REDSYS&cod_intro=" + String.valueOf(selectedCartera.getId()) + "&cod_cliente="
                            + String.valueOf(selectedCartera.getCodCliente());
                }
                if (!StringUtils.isBlank(url)) {
                    String json = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.POST, url, "", null);
                    payDTO = new ObjectMapper().readValue(json, PayDTO.class);
                }
            } catch (Exception ex) {
                log.error(ex.getMessage(), ex);
            }
        }
    }

    public void pagoMailSms() {
        try {
            pasarelaPagoCOBusiness.sendPayEmailSMS(selectedCartera);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } catch (BusinessException e) {
            log.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FAIL)));
        } catch (RuleException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void handleCargoDevolucion() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CARTERA_CONCEPTO_DEVOLUCION);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                ConceptosBIDTO concepto = new ConceptosBIDTO(Long.parseLong(StringUtils.trim(param.getValor())));
                if (concepto != null && concepto.getImporte() != null) {
                    dtoCO.setImporteDevolucion(concepto.getImporte());
                }
            }
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
        }
    }

    /**
     * redirección generica para las acciones secundarias.
     * 
     * @return
     */
    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + cliente.getId();
    }

    /**
     * @return the clienteCCBusiness
     */
    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    /**
     * @param clienteCCBusiness
     *            the clienteCCBusiness to set
     */
    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    /**
     * @return the carteraCOBusiness
     */
    public ICarteraCOBusiness getCarteraCOBusiness() {
        return carteraCOBusiness;
    }

    /**
     * @param carteraCOBusiness
     *            the carteraCOBusiness to set
     */
    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    /**
     * @return the introCarteraCOBusiness
     */
    public IIntroCarteraCOBusiness getIntroCarteraCOBusiness() {
        return introCarteraCOBusiness;
    }

    /**
     * @param introCarteraCOBusiness
     *            the introCarteraCOBusiness to set
     */
    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    /**
     * @return the cartera
     */
    public List<CarteraCODTO> getCartera() {
        return cartera;
    }

    /**
     * @param cartera
     *            the cartera to set
     */
    public void setCartera(List<CarteraCODTO> cartera) {
        this.cartera = cartera;
    }

    /**
     * @return the cobros
     */
    public List<IntroCarteraCODTO> getCobros() {
        return cobros;
    }

    /**
     * @param cobros
     *            the cobros to set
     */
    public void setCobros(List<IntroCarteraCODTO> cobros) {
        this.cobros = cobros;
    }

    /**
     * @return the cliente
     */
    public ClienteCCDTO getCliente() {
        return cliente;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    /**
     * @return the selectedCartera
     */
    public CarteraCODTO getSelectedCartera() {
        return selectedCartera;
    }

    /**
     * @param selectedCartera
     *            the selectedCartera to set
     */
    public void setSelectedCartera(CarteraCODTO selectedCartera) {
        this.selectedCartera = selectedCartera;
    }

    /**
     * @return the selectedCobros
     */
    public IntroCarteraCODTO getSelectedCobros() {
        return selectedCobros;
    }

    /**
     * @param selectedCobros
     *            the selectedCobros to set
     */
    public void setSelectedCobros(IntroCarteraCODTO selectedCobros) {
        this.selectedCobros = selectedCobros;
    }

    /**
     * @return the todos
     */
    public boolean isTodos() {
        return todos;
    }

    /**
     * @param todos
     *            the todos to set
     */
    public void setTodos(boolean todos) {
        this.todos = todos;
    }

    /**
     * @return the collectionCOBusiness
     */
    public ICollectionCOBusiness getCollectionCOBusiness() {
        return collectionCOBusiness;
    }

    /**
     * @param collectionCOBusiness
     *            the collectionCOBusiness to set
     */
    public void setCollectionCOBusiness(ICollectionCOBusiness collectionCOBusiness) {
        this.collectionCOBusiness = collectionCOBusiness;
    }

    /**
     * @return the datoscobros
     */
    public List<IntroCarteraCODTO> getDatoscobros() {
        return datoscobros;
    }

    /**
     * @param datoscobros
     *            the datoscobros to set
     */
    public void setDatoscobros(List<IntroCarteraCODTO> datoscobros) {
        this.datoscobros = datoscobros;
    }

    /**
     * @return the outcome
     */
    public String getOutcome() {
        return outcome;
    }

    /**
     * @param outcome
     *            the outcome to set
     */
    public void setOutcome(String outcome) {
        this.outcome = outcome;
    }

    /**
     * @return the dtoCO
     */
    public CollectionsCODTO getDtoCO() {
        return dtoCO;
    }

    /**
     * @param dtoCO
     *            the dtoCO to set
     */
    public void setDtoCO(CollectionsCODTO dtoCO) {
        this.dtoCO = dtoCO;
    }

    /**
     * @return the carteraCODTO
     */
    public CarteraCODTO getCarteraCODTO() {
        return carteraCODTO;
    }

    /**
     * @param carteraCODTO
     *            the carteraCODTO to set
     */
    public void setCarteraCODTO(CarteraCODTO carteraCODTO) {
        this.carteraCODTO = carteraCODTO;
    }

    /**
     * @return the popupPagoManual
     */
    public boolean isPopupPagoManual() {
        return popupPagoManual;
    }

    /**
     * @param popupPagoManual
     *            the popupPagoManual to set
     */
    public void setPopupPagoManual(boolean popupPagoManual) {
        this.popupPagoManual = popupPagoManual;
    }

    /**
     * @return the popupAjusteInterno
     */
    public boolean isPopupAjusteInterno() {
        return popupAjusteInterno;
    }

    /**
     * @param popupAjusteInterno
     *            the popupAjusteInterno to set
     */
    public void setPopupAjusteInterno(boolean popupAjusteInterno) {
        this.popupAjusteInterno = popupAjusteInterno;
    }

    /**
     * @return the popupSistemaPago
     */
    public boolean isPopupSistemaPago() {
        return popupSistemaPago;
    }

    /**
     * @param popupSistemaPago
     *            the popupSistemaPago to set
     */
    public void setPopupSistemaPago(boolean popupSistemaPago) {
        this.popupSistemaPago = popupSistemaPago;
    }

    /**
     * @return the popupRefinanciar
     */
    public boolean isPopupRefinanciar() {
        return popupRefinanciar;
    }

    /**
     * @param popupRefinanciar
     *            the popupRefinanciar to set
     */
    public void setPopupRefinanciar(boolean popupRefinanciar) {
        this.popupRefinanciar = popupRefinanciar;
    }

    /**
     * @return the popupSistemaPagoGeneral
     */
    public boolean isPopupSistemaPagoGeneral() {
        return popupSistemaPagoGeneral;
    }

    /**
     * @param popupSistemaPagoGeneral
     *            the popupSistemaPagoGeneral to set
     */
    public void setPopupSistemaPagoGeneral(boolean popupSistemaPagoGeneral) {
        this.popupSistemaPagoGeneral = popupSistemaPagoGeneral;
    }

    /**
     * @return the formaPagoCOBusiness
     */
    public IFormaPagoCOBusiness getFormaPagoCOBusiness() {
        return formaPagoCOBusiness;
    }

    /**
     * @param formaPagoCOBusiness
     *            the formaPagoCOBusiness to set
     */
    public void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

    /**
     * @return the selectedRefinanciacion
     */
    public CarteraCODTO[] getSelectedRefinanciacion() {
        return selectedRefinanciacion;
    }

    /**
     * @param selectedRefinanciacion
     *            the selectedRefinanciacion to set
     */
    public void setSelectedRefinanciacion(CarteraCODTO[] selectedRefinanciacion) {
        this.selectedRefinanciacion = selectedRefinanciacion;
        refrescarAjusteInterno();
    }

    /**
     * @return the totalCancelado
     */
    public Double getTotalCancelado() {
        return totalCancelado;
    }

    /**
     * @param totalCancelado
     *            the totalCancelado to set
     */
    public void setTotalCancelado(Double totalCancelado) {
        this.totalCancelado = totalCancelado;
    }

    /**
     * @return the incidenciasPasosSPBusiness
     */
    public IIncidenciasPasosSPBusiness getIncidenciasPasosSPBusiness() {
        return incidenciasPasosSPBusiness;
    }

    /**
     * @param incidenciasPasosSPBusiness
     *            the incidenciasPasosSPBusiness to set
     */
    public void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }

    /**
     * @return the cajasUsuariosCOBusiness
     */
    public ICajasUsuariosCOBusiness getCajasUsuariosCOBusiness() {
        return cajasUsuariosCOBusiness;
    }

    /**
     * @param cajasUsuariosCOBusiness
     *            the cajasUsuariosCOBusiness to set
     */
    public void setCajasUsuariosCOBusiness(ICajasUsuariosCOBusiness cajasUsuariosCOBusiness) {
        this.cajasUsuariosCOBusiness = cajasUsuariosCOBusiness;
    }

    /**
     * @return the cabecerasCajaCOBusiness
     */
    public ICabecerasCajaCOBusiness getCabecerasCajaCOBusiness() {
        return cabecerasCajaCOBusiness;
    }

    /**
     * @param cabecerasCajaCOBusiness
     *            the cabecerasCajaCOBusiness to set
     */
    public void setCabecerasCajaCOBusiness(ICabecerasCajaCOBusiness cabecerasCajaCOBusiness) {
        this.cabecerasCajaCOBusiness = cabecerasCajaCOBusiness;
    }

    /**
     * @return the clienteBloqueoCCBusiness
     */
    public IClienteBloqueoCCBusiness getClienteBloqueoCCBusiness() {
        return clienteBloqueoCCBusiness;
    }

    /**
     * @param clienteBloqueoCCBusiness
     *            the clienteBloqueoCCBusiness to set
     */
    public void setClienteBloqueoCCBusiness(IClienteBloqueoCCBusiness clienteBloqueoCCBusiness) {
        this.clienteBloqueoCCBusiness = clienteBloqueoCCBusiness;
    }

    /**
     * @return the formaPago
     */
    public List<FormaPagoCODTO> getFormaPago() {
        return formaPago;
    }

    /**
     * @param formaPago
     *            the formaPago to set
     */
    public void setFormaPago(List<FormaPagoCODTO> formaPago) {
        this.formaPago = formaPago;
    }

    /**
     * @return the logCCBusiness
     */
    public ILogCCBusiness getLogCCBusiness() {
        return logCCBusiness;
    }

    /**
     * @param logCCBusiness
     *            the logCCBusiness to set
     */
    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    /**
     * @return the tipoPago
     */
    public List<SelectItem> getTipoPago() {
        return tipoPago;
    }

    /**
     * @param tipoPago
     *            the tipoPago to set
     */
    public void setTipoPago(List<SelectItem> tipoPago) {
        this.tipoPago = tipoPago;
    }

    /**
     * @return the tipoSelect
     */
    public Long getTipoSelect() {
        return tipoSelect;
    }

    /**
     * @param tipoSelect
     *            the tipoSelect to set
     */
    public void setTipoSelect(Long tipoSelect) {
        this.tipoSelect = tipoSelect;
    }

    /**
     * @return the canceladoCOBusiness
     */
    public ICanceladoCOBusiness getCanceladoCOBusiness() {
        return canceladoCOBusiness;
    }

    /**
     * @param canceladoCOBusiness
     *            the canceladoCOBusiness to set
     */
    public void setCanceladoCOBusiness(ICanceladoCOBusiness canceladoCOBusiness) {
        this.canceladoCOBusiness = canceladoCOBusiness;
    }

    /**
     * @return the bloqueado
     */
    public boolean isBloqueado() {
        return bloqueado;
    }

    /**
     * @param bloqueado
     *            the bloqueado to set
     */
    public void setBloqueado(boolean bloqueado) {
        this.bloqueado = bloqueado;
    }

    /**
     * @return the totalDeuda
     */
    public Double getTotalDeuda() {
        return totalDeuda;
    }

    /**
     * @param totalDeuda
     *            the totalDeuda to set
     */
    public void setTotalDeuda(Double totalDeuda) {
        this.totalDeuda = totalDeuda;
    }

    /**
     * @return the motivosDevCOBusiness
     */
    public IMotivosDevCOBusiness getMotivosDevCOBusiness() {
        return motivosDevCOBusiness;
    }

    /**
     * @param motivosDevCOBusiness
     *            the motivosDevCOBusiness to set
     */
    public void setMotivosDevCOBusiness(IMotivosDevCOBusiness motivosDevCOBusiness) {
        this.motivosDevCOBusiness = motivosDevCOBusiness;
    }

    /**
     * @return the popupDesaplica
     */
    public boolean isPopupDesaplica() {
        return popupDesaplica;
    }

    /**
     * @param popupDesaplica
     *            the popupDesaplica to set
     */
    public void setPopupDesaplica(boolean popupDesaplica) {
        this.popupDesaplica = popupDesaplica;
    }

    /**
     * @return the observacionesDevolucion
     */
    public String getObservacionesDevolucion() {
        return observacionesDevolucion;
    }

    /**
     * @param observacionesDevolucion
     *            the observacionesDevolucion to set
     */
    public void setObservacionesDevolucion(String observacionesDevolucion) {
        this.observacionesDevolucion = observacionesDevolucion;
    }

    /**
     * @return the bloqueoFechaPagoManual
     */
    public boolean isBloqueoFechaPagoManual() {
        return bloqueoFechaPagoManual;
    }

    /**
     * @param bloqueoFechaPagoManual
     *            the bloqueoFechaPagoManual to set
     */
    public void setBloqueoFechaPagoManual(boolean bloqueoFechaPagoManual) {
        this.bloqueoFechaPagoManual = bloqueoFechaPagoManual;
    }

    /**
     * @return the paramGSBusiness
     */
    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    /**
     * @return the reportingBusiness
     */
    public IReportingBusiness getReportingBusiness() {
        return reportingBusiness;
    }

    /**
     * @param reportingBusiness
     *            the reportingBusiness to set
     */
    public void setReportingBusiness(IReportingBusiness reportingBusiness) {
        this.reportingBusiness = reportingBusiness;
    }

    /**
     * @return the recibo
     */
    public StreamedContent getRecibo() {
        return recibo;
    }

    /**
     * @param recibo
     *            the recibo to set
     */
    public void setRecibo(StreamedContent recibo) {
        this.recibo = recibo;
    }

    /**
     * @return the facturaBIBusiness
     */
    public IFacturaBIBusiness getFacturaBIBusiness() {
        return facturaBIBusiness;
    }

    /**
     * @param facturaBIBusiness
     *            the facturaBIBusiness to set
     */
    public void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    /**
     * @return the ctasPagosCOBusiness
     */
    public final ICtasPagosCOBusiness getCtasPagosCOBusiness() {
        return ctasPagosCOBusiness;
    }

    /**
     * @param ctasPagosCOBusiness
     *            the ctasPagosCOBusiness to set
     */
    public final void setCtasPagosCOBusiness(ICtasPagosCOBusiness ctasPagosCOBusiness) {
        this.ctasPagosCOBusiness = ctasPagosCOBusiness;
    }

    /**
     * @return the listadoCuentas
     */
    public final List<SelectItem> getListadoCuentas() {
        return listadoCuentas;
    }

    /**
     * @param listadoCuentas
     *            the listadoCuentas to set
     */
    public final void setListadoCuentas(List<SelectItem> listadoCuentas) {
        this.listadoCuentas = listadoCuentas;
    }

    /**
     * @return the carteraRefinanciacion
     */
    public final List<CarteraCODTO> getCarteraRefinanciacion() {
        return carteraRefinanciacion;
    }

    /**
     * @param carteraRefinanciacion
     *            the carteraRefinanciacion to set
     */
    public final void setCarteraRefinanciacion(List<CarteraCODTO> carteraRefinanciacion) {
        this.carteraRefinanciacion = carteraRefinanciacion;
    }

    /**
     * @return the popupIngresoACuenta
     */
    public final boolean isPopupIngresoACuenta() {
        return popupIngresoACuenta;
    }

    /**
     * @param popupIngresoACuenta
     *            the popupIngresoACuenta to set
     */
    public final void setPopupIngresoACuenta(boolean popupIngresoACuenta) {
        this.popupIngresoACuenta = popupIngresoACuenta;
    }

    /**
     * @return the bloqueadoPorCaja
     */
    public final boolean isBloqueadoPorCaja() {
        return bloqueadoPorCaja;
    }

    /**
     * @param bloqueadoPorCaja
     *            the bloqueadoPorCaja to set
     */
    public final void setBloqueadoPorCaja(boolean bloqueadoPorCaja) {
        this.bloqueadoPorCaja = bloqueadoPorCaja;
    }

    public Long getIdCaja() {
        return idCaja;
    }

    public void setIdCaja(Long idCaja) {
        this.idCaja = idCaja;
    }

    public PayDTO getPayDTO() {
        return payDTO;
    }

    public void setPayDTO(PayDTO payDTO) {
        this.payDTO = payDTO;
    }

    public IClientesBIBusiness getClientesBIBusiness() {
        return clientesBIBusiness;
    }

    public void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }

    public boolean isMostrarCargoDevolucionPagoManual() {
        return mostrarCargoDevolucionPagoManual;
    }

    public void setMostrarCargoDevolucionPagoManual(boolean mostrarCargoDevolucionPagoManual) {
        this.mostrarCargoDevolucionPagoManual = mostrarCargoDevolucionPagoManual;
    }

    public String getInformeJustificantePago() {
        return informeJustificantePago;
    }

    public void setInformeJustificantePago(String informeJustificantePago) {
        this.informeJustificantePago = informeJustificantePago;
    }

    public List<SelectItem> getTipoPagoSubTipo() {
        return tipoPagoSubTipo;
    }

    public void setTipoPagoSubTipo(List<SelectItem> tipoPagoSubTipo) {
        this.tipoPagoSubTipo = tipoPagoSubTipo;
    }

    public Integer getTipoPagoSubTipoSelect() {
        return tipoPagoSubTipoSelect;
    }

    public void setTipoPagoSubTipoSelect(Integer tipoPagoSubTipoSelect) {
        this.tipoPagoSubTipoSelect = tipoPagoSubTipoSelect;
    }

    public IPasarelaPagoCOBusiness getPasarelaPagoCOBusiness() {
        return pasarelaPagoCOBusiness;
    }

    public void setPasarelaPagoCOBusiness(IPasarelaPagoCOBusiness pasarelaPagoCOBusiness) {
        this.pasarelaPagoCOBusiness = pasarelaPagoCOBusiness;
    }

    public int getIndTipoFormaPago() {
        return indTipoFormaPago;
    }

    public void setIndTipoFormaPago(int indTipoFormaPago) {
        this.indTipoFormaPago = indTipoFormaPago;
    }

    public int getIndTipoFormaPagoGen() {
        return indTipoFormaPagoGen;
    }

    public void setIndTipoFormaPagoGen(int indTipoFormaPagoGen) {
        this.indTipoFormaPagoGen = indTipoFormaPagoGen;
    }

    public Boolean getMostrarImporteCobroAdicional() {
        return mostrarImporteCobroAdicional;
    }

    public void setMostrarImporteCobroAdicional(Boolean mostrarImporteCobroAdicional) {
        this.mostrarImporteCobroAdicional = mostrarImporteCobroAdicional;
    }

}
