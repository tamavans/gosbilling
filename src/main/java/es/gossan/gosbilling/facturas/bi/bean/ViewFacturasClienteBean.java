package es.gossan.gosbilling.facturas.bi.bean;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.model.StreamedContent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.mail.business.ConfigMailDTO;
import es.gossan.core.mail.business.IConfigMailBusiness;
import es.gossan.core.utils.DigestUtilsEnum;
import es.gossan.core.utils.DigestUtilsEnum.AlgorithmDigest;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.clientes.cc.business.IClienteBloqueoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteBloqueoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.cobros.co.business.ICarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.business.ICollectionCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.facturas.bi.business.IClientesBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IViewFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ClientesBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaConceptoBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ViewFacturaBIDTO;
import es.gossan.gosbilling.facturas.impresion.OrigenPeticionEnum;
import es.gossan.gosbilling.integracion.GosResourcesConn;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.re.reporting.business.IReportingBusiness;
import es.gossan.gosbilling.param.re.reporting.parser.ReportingException;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.process.bean.ProcesoImpresionFactura;
import es.gossan.gosbilling.simulacion.facturas.bi.business.IFacturaSimulacionBIBusiness;
import es.gossan.gosbilling.simulacion.facturas.bi.dto.FacturaSimulacionBIDTO;
import es.gossan.gosbilling.ssh.business.ISSHBusiness;

public class ViewFacturasClienteBean extends BasicBean {

    /**
     * serial uid;
     */
    private static final long serialVersionUID = -2352901369074416837L;

    public static final Logger logger = Logger.getLogger(ViewFacturasClienteBean.class);
    /**
     * acceso a negocio
     */
    private ICollectionCOBusiness collectionCOBusiness;
    private IViewFacturaBIBusiness viewFacturaBIBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private IFacturaSimulacionBIBusiness facturaSimulacionBIBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private IClienteBloqueoCCBusiness clienteBloqueoCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private ICarteraCOBusiness carteraCOBusiness;
    private IClientesBIBusiness clientesBIBusiness;
    private CambiarClienteFacturaBean cambiarClienteFacturaBean;

    private IReportingBusiness reportingBusiness;
    private IConfigMailBusiness configMailBusiness;
    private GosResourcesConn gosResourcesConn;

    // NEGOCIO
    private ISSHBusiness sshBusiness;

    /**
     * información de la pantalla
     */
    private ClienteCCDTO cliente;
    private ClientesBIDTO bcliente;
    private List<ViewFacturaBIDTO> list;
    private ViewFacturaBIDTO selected;
    private String outcome; // flujo de navegación.
    private List<SelectItem> periodos = null;
    private Long codPeriodo;
    private String urlFile;

    private String serviciosExternos;
    private String email;
    private boolean bloqueado = true;
    private boolean mostrarAvisoCobros = false;
    private boolean mostrarAvisoCartera = false;
    private boolean mostrarAvisoContable = false;
    private String passwdConfirmacion;
    private Date fecEmision;
    private Boolean pasoCobro;

    private boolean imprFacturae = false;
    private boolean mostrarImprimirRecibo = true;

    private StreamedContent recibo;

    public ViewFacturasClienteBean() {
    }

    @Override
    public void init() {
        ViewFacturaBIDTO dto = null;
        bcliente = null;
        try {

            dto = processRequest();

            if (dto != null && dto.getCodCliente() != null) {

                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FACTURAE_TIPO_PERSONA);
                imprFacturae = param != null && !StringUtils.isBlank(param.getValor());
                param = null;

                inicializarCliente(dto);
                if (cliente != null) {
                    list = viewFacturaBIBusiness.findFacturasByCliente(dto);
                    selected = null;
                }

                PeriodosBIDTO filtro = new PeriodosBIDTO();
                filtro.setCodCliente(dto.getCodCliente());
                List<PeriodosBIDTO> plist = periodosBIBusiness.obtenerPeriodosPendienteCliente(filtro);

                codPeriodo = null;
                if (plist != null && !plist.isEmpty()) {
                    if (plist.size() == 1) {
                        codPeriodo = plist.get(0).getId();
                    }

                    SimpleDateFormat sdf = new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT);
                    periodos = new ArrayList<>();
                    for (PeriodosBIDTO p : plist) {
                        periodos.add(new SelectItem(p.getId(),
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGOS_EXTRA_CICLOS_PERIODOS,
                                        String.valueOf(p.getCodCiclo()), sdf.format(p.getFecDesde()), sdf.format(p.getFecHasta()))));
                    }
                }
                urlFile = "";

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NO_MOSTRAR_IMPRIMIR_RECIBOS);
                mostrarImprimirRecibo = param == null || Integer.valueOf(param.getValor().trim()) == 0;
                param = null;
            } else {
                dto = null;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_NVALID)));
            }

            initURLExterno();

        } catch (BusinessException e) {
            list = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            list = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (NumberFormatException e) {
            mostrarImprimirRecibo = true;
        }
    }

    private void initURLExterno() throws BusinessException {
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_EXTERNOS);
        if (param != null) {
            serviciosExternos = param.getValor();
            if (StringUtils.isBlank(serviciosExternos)) {
                serviciosExternos = "https://localhost:8083/gossresources/FacadeServlet?GetConn=jdbc.1";
            }
        }
    }

    /**
     * @param dto
     * @throws BusinessException
     * @throws RuleException
     */
    private void inicializarCliente(ViewFacturaBIDTO dto) {
        if (dto != null) {

            try {
                cliente = clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodCliente()));
                cliente.setAtributos(null); // No mostramos los atributos en la información del cliente
                bloqueado = clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(cliente.getId())) >= 1;
            } catch (BusinessException e) {
                cliente = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                cliente = null;
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    private ViewFacturaBIDTO processRequest() {
        ViewFacturaBIDTO view = null;
        String sId = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());

        try {
            view = new ViewFacturaBIDTO();
            view.setCodCliente(Long.parseLong(sId));
        } catch (Exception ex) {
            logger.warn(ex);
            view = null;
        }

        return view;
    }

    /**
     * redirecciona a la pantalla de gestión de cobros.
     * 
     * @return
     */
    public String redireccionCobros() {
        if (cliente != null) {
            return StaticRed.GESTION_COBROS + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + cliente.getId();
        }
        return null;
    }

    /**
     * redirecciona a la pantalla generar factura inmediata.
     * 
     * @return
     */
    public String redireccionFacturaInmediata() {
        return StaticRed.FACTURAS_INMEDIATA + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + cliente.getId();
    }

    public void redireccionCliente(ActionEvent evt) {
        if (cliente != null && cliente.getId() != null && cliente.getCodSec() != null) {
            outcome = StaticRed.EDITAR_CLIENTE + "?faces-redirect=true&amp;id=" + cliente.getId() + "&amp;codSec=" + cliente.getCodSec();
        }
    }

    /**
     * redirección generica para las acciones secundarias.
     * 
     * @return
     */
    public String redireccion() {
        return outcome;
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
     * Redirecciona ala pantalla de mostrar factura
     */
    public void mostrarFactura(ActionEvent evt) {
        // FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, "Aún no implementado"));
        outcome = null;
        urlFile = StaticRed.DESCARGA_FACTURAS + ".xhtml?" + AttributeEnum.ID.name().toLowerCase() + "=" + selected.getNumFactinterno();
    }

    public void mostrarFacturaHTML(ActionEvent evt) {
        // FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, "Aún no implementado"));
        outcome = null;
        urlFile = StaticRed.VER_FACTURAS + ".xhtml?" + AttributeEnum.ID.name().toLowerCase() + "=" + selected.getNumFactinterno();
    }

    public void prepararMail(ActionEvent evt) {
        email = cliente.getTxtEmail();
    }

    /**
     * Debera mostrar un popup en la pantalla informando del resultado del envío de la factura.
     */
    public void enviarPorMail(ActionEvent evt) {

        if (selected != null && selected.getTipoFactura() != null && selected.getTipoFactura().intValue() == TipoFacturaEnum.REAL.getValue()) {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, false);

            try {
                ConfigMailDTO configMail = configMailBusiness.ofCliente(clienteCCBusiness.findById(new ClienteCCDTO(selected.getCodCliente())));

                if (configMail == null) {
                    configMail = configMailBusiness.ofGsParam();
                }

                if (configMail != null) {
                    FacturaBIDTO factura = new FacturaBIDTO(selected.getNumFactinterno());
                    factura.setFecEmision(selected.getFecEmision());
                    factura.setCodCliente(selected.getCodCliente());
                    factura.setNumFactura(selected.getNumFactura());
                    factura.setMail(email);

                    if (!configMail.getConfig().containsKey(Constantes.Mail.Config.TEMPLATE)) {
                        ParamGSDTO paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_INDIVIDUAL_FACTURA);
                        if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                            configMail.getConfig().put(Constantes.Mail.Config.TEMPLATE, paramMail.getValor());
                        }
                    }

                    if (!configMail.getConfig().containsKey(Constantes.Mail.Config.Facturas.ORIGEN_PETICION)) {
                        configMail.getConfig().put(Constantes.Mail.Config.Facturas.ORIGEN_PETICION,
                                Integer.toString(OrigenPeticionEnum.ENVIO_FACTURA.getValor()));
                    }

                    ProcesoImpresionFactura proceso = new ProcesoImpresionFactura(configMail.getConfig(), configMail.getProperties(), "", "",
                            serviciosExternos, new HashMap<>(), Arrays.asList(factura), false);

                    proceso.start();

                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROCESO_BUSCADOR_FACTURAS_ENVIO, email)));
                } else {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_MAIL_NOT_CONFIG, email)));
                }
            } catch (BusinessException | RuleException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROCESO_BUSCADOR_FACTURAS_ERROR_ENVIO)));
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ERROR_OPERACION_SIMULACION)));
            outcome = null;
        }
    }

    /**
     * Genera la factura de abono
     */
    public void generarFacturaAbonado(ActionEvent evt) {
        // if (selected != null && selected.getTipDocum() != null
        // && (selected.getTipDocum().longValue() == 2l || selected.getTipDocum().longValue() == 5l)) {
        if (selected != null && selected.getTipoFactura() != null && selected.getTipoFactura().intValue() == TipoFacturaEnum.REAL.getValue()
                && selected.getTotFactura() != null && selected.getTotFactura() > 0) {

            boolean valido = false;
            switch (TipoDocumentoEnum.inverse(selected.getTipDocum().longValue())) {
                case INSTANTANEA:
                case CICLICA:
                    valido = true;
                    break;

                case ABONO:
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_GEN_AB_FABONO_VALIDO)));
                    outcome = null;
                    break;

                case OTRA_LINEA_FACTURACION:
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_GEN_AB_FB_VALIDO)));
                    outcome = null;
                    break;

                default:
                    outcome = null;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ABONO_ERROR_TIP_DOCUM)));
            }
            if (valido) {
                if (!mostrarAvisoCobros && selected.getIndPacobros() != null && selected.getIndPacobros() < 1) {
                    mostrarAvisoCobros = true;
                } else {
                    Long count = 0l;
                    try {
                        count = carteraCOBusiness.existeEnCarteraPorNumFactInterno(new CarteraCODTO(selected.getNumFactinterno()));
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }
                    if (!mostrarAvisoCartera && (count == null || count == 0)) {
                        mostrarAvisoCartera = true;
                    } else {
                        outcome = StaticRed.FACTURA_ABONO + "?faces-redirect=true&amp;" + AttributeEnum.NUM_FACT.name().toLowerCase() + "="
                                + selected.getNumFactinterno();
                    }
                }
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_GEN_NO_VALIDO)));
            outcome = null;
        }
    }

    /**
     * Genera la factura del abonado
     */
    public void modificarDatosPorActuales(ActionEvent evt) {
        if (selected != null) {
            if (selected != null && selected.getTipoFactura() != null && selected.getTipoFactura().intValue() == TipoFacturaEnum.REAL.getValue()) {
                FacturaBIDTO factura = new FacturaBIDTO();
                factura.setTxtNombre(cliente.getTxtNombre());
                factura.setTxtApellido(cliente.getTxtApellido());
                factura.setTxtLastApellido(cliente.getTxtLastApellido());
                factura.setTxtIndfiscal(cliente.getTxtIndfiscal());
                DireccionCCDTO direccion = null;
                for (DireccionClienteCCDTO item : cliente.getDirecciones()) {
                    if (item.getDireccion().getTipoDireccion() != null && item.getDireccion().getTipoDireccion().getId() != null
                            && item.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValor()) {
                        direccion = item.getDireccion();
                    }
                }

                factura.setTxtPais(direccion.getLocalidad().getPaisGEDTO().getName());
                factura.setTxtProvincia(direccion.getLocalidad().getProvinciaGEDTO().getName());
                factura.setTxtLocalidad(direccion.getLocalidad().getName());

                factura.setTxtCalle(DireccionCCConverter.generarCalle(direccion));
                factura.setCodPostal(direccion.getCodPostal());
                factura.setLocalidad(direccion.getLocalidad());
                factura.setId(selected.getNumFactinterno());
                factura.setNumFactura(selected.getNumFactura());

                try {
                    facturaBIBusiness.actualizarPorDatosActuales(factura);
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_DATOS_ACTUALIZADOS)));
                } catch (BusinessException e) {
                    logger.error(UtilsMessagesEnum.instance.getError(e.getMessage()), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                }
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ERROR_OPERACION_SIMULACION)));
            }
        }
        outcome = null;
    }

    public void cambioFacturaDeCliente(ActionEvent evt) {
        if (selected != null && selected.getTipoFactura() != null && selected.getTipoFactura().intValue() == TipoFacturaEnum.REAL.getValue()
                && selected.getTipDocum() != null && selected.getTipDocum().intValue() == TipoDocumentoEnum.INSTANTANEA.getId()) {
            FacturaBIDTO factura = new FacturaBIDTO(selected.getNumFactinterno());
            factura.setTotFactura(selected.getTotFactura());
            cambiarClienteFacturaBean.abrir(new CallBackAction() {
                @Override
                public void action() {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_CAMBIO_CLIENTE_EXITO)));
                    list.remove(selected);
                }
            }, factura);
        } else {
            // Solo se pueden cambiar de clientes las factura inmediatas.
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_CAMBIO_CLIENTE_VAL_INMEDIATA)));
        }
    }

    public void pasoACobros(ActionEvent evt) {
        if (selected != null) {
            if (selected.getTipDocum() != null && selected.getTipDocum().longValue() < 9) {
                if (selected.getIndPacobros() == null || selected.getIndPacobros().intValue() == 0) {
                    // ind_pasocobros = 0 NO esta en cobros
                    // ind_pasocobros = 1 esta en cobros
                    // ind_pasocobros = 2 esta en cobros, es un abono que ha encontrado la factura y se pasa automáticamente

                    try {
                        facturaBIBusiness.pasoACobros(new FacturaBIDTO(selected.getNumFactinterno()));
                        selected.setIndPacobros(1);
                        selected.setImporteEnCartera(selected.getTotPagar());
                        // Message: la operación se ha realizado con éxito.
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_OPERATION)));
                    } catch (BusinessException e) {
                        logger.error(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getError(e.getMessage())));
                    }
                } else {
                    // Message: La factura selecte.numFact ya esta en cobro.
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURAS_CLIENTE_PASO_COBROS_EN_COBRO,
                                            StringUtils.isBlank(selected.getNumFactura()) ? "" : selected.getNumFactura())));
                }

            } else {
                // Message: Desde esta pantalla Solo puede pasar a cobros las facturas proforma
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURAS_CLIENTE_PASO_COBROS_NO_PROFORMA,
                                        StringUtils.isBlank(selected.getNumFactura()) ? "" : selected.getNumFactura())));
            }
        }
    }

    public void copiar(ActionEvent evt) {
        if (selected != null
                // TODO en el futuro debera ser != null y un and
                && (selected.getTipoFactura() == null || selected.getTipoFactura().intValue() == TipoFacturaEnum.REAL.getValue())
                && selected.getTipDocum() != null) {

            if (selected.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ERROR_DUPLICAR_ABONO)));
            } else {
                outcome = new StringBuilder(StaticRed.FACTURAS_INMEDIATA).append(StaticRed.JSF_STATIC_REDIRECT).append("cp=")
                        .append(selected.getNumFactinterno())

                        .append(StaticRed.AND).append(AttributeEnum.COD_CLIENTE.name().toLowerCase()).append("=").append(selected.getCodCliente())
                        .toString();
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ERROR_OPERACION_SIMULACION)));
            outcome = null;
        }
    }

    /**
     * redirección a la pantalla de modificación de factura
     */
    public void modificar(ActionEvent evt) {
        if (selected != null
                // TODO en el futuro debera ser != null y un and
                && (selected.getTipoFactura() == null || selected.getTipoFactura().intValue() == TipoFacturaEnum.REAL.getValue())
                && selected.getTipDocum() != null) {

            boolean valido = false;

            if (selected.getTipDocum().longValue() == TipoDocumentoEnum.CICLICA.getId()) {
                if (GosPermisosEnum.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_CICLICA)) {
                    valido = true;
                } else {
                    // No tiene permisos para modificar esta factura
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM)));
                    // /MESSAGE_CLIENTE_FACTURA_ELIMINAR_FACTURA_ERROR
                }
            } else {
                if (selected.getTipDocum().longValue() == TipoDocumentoEnum.OTRA_LINEA_FACTURACION.getId()) {
                    if (GosPermisosEnum.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_OTRAS_LINEAS)) {
                        valido = true;
                    } else {
                        // No tiene permisos para modificar esta factura
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM)));
                        // /MESSAGE_CLIENTE_FACTURA_ELIMINAR_FACTURA_ERROR
                    }
                } else {
                    if (selected.getTipDocum().longValue() == TipoDocumentoEnum.INSTANTANEA.getId()) {
                        if (GosPermisosEnum.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_INMEDIATA)) {
                            valido = true;
                        } else {
                            // No tiene permisos para modificar esta factura
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM)));
                            // /MESSAGE_CLIENTE_FACTURA_ELIMINAR_FACTURA_ERROR
                        }
                    } else {
                        if (selected.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
                            if (GosPermisosEnum.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_ABONO)) {
                                valido = true;
                            } else {
                                // No tiene permisos para modificar esta factura
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM)));
                                // /MESSAGE_CLIENTE_FACTURA_ELIMINAR_FACTURA_ERROR
                            }
                        } else {
                            if (selected.getTipDocum().longValue() == TipoDocumentoEnum.PROFORMA.getId()) {
                                if (GosPermisosEnum.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_PROFORMA)) {
                                    if (selected.getIndPacontable() != null && selected.getIndPacontable().intValue() == 1) {
                                        FacesContext.getCurrentInstance().addMessage(null,
                                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                                        FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_PROFORMA_EN_CONTABILIDAD)));
                                    } else {
                                        valido = true;
                                    }
                                } else {
                                    // No tiene permisos para modificar esta factura
                                    FacesContext.getCurrentInstance().addMessage(null,
                                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM)));
                                    // /MESSAGE_CLIENTE_FACTURA_ELIMINAR_FACTURA_ERROR
                                }
                            } else {
                                // No puede modificar esta factura
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_ERROR)));
                            }
                        }
                    }
                }
            }
            if (valido) {
                if (!mostrarAvisoContable && selected.getIndPacontable() != null && selected.getIndPacontable() > 0) {
                    mostrarAvisoContable = true;
                } else {
                    outcome = StaticRed.FACTURAS_INMEDIATA + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.NUM_FACT.name().toLowerCase() + "="
                            + selected.getNumFactinterno();
                }
            } else {
                outcome = null;
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ERROR_OPERACION_SIMULACION)));
            outcome = null;
        }
    }

    public String modificarEnContabilidad() {
        outcome = null;
        GosUser gosUser = JSFUtils.instance.getUser();
        if (!StringUtils.isBlank(passwdConfirmacion) && StringUtils.equals(gosUser.getDigestPasswd(),
                DigestUtilsEnum.instance.getStringMessageDigest(passwdConfirmacion, AlgorithmDigest.SHA1))) {
            modificar(null);
        } else {
            // La contraseña indicada es incorrecta
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_INCORRECT_PASSWORD)));
        }
        return outcome;
    }

    public void cancelarPACartera() {
        mostrarAvisoCartera = false;
        mostrarAvisoCobros = false;
    }

    public void cancelarPACobros() {
        mostrarAvisoCartera = false;
        mostrarAvisoCobros = false;
    }

    public void cancelarPAContable() {
        mostrarAvisoContable = false;
    }

    /**
     * elimina la factura
     */
    public void eliminar(ActionEvent evt) {
        if (selected != null) {
            try {

                if (selected.getTipoFactura() != null && selected.getTipoFactura().intValue() == TipoFacturaEnum.REAL.getValue()) {
                    if (selected.getTipDocum().intValue() == TipoDocumentoEnum.ABONO.getId()) {
                        facturaBIBusiness.deleteAbono(facturaBIBusiness.findHeader(new FacturaBIDTO(selected.getNumFactinterno())));
                    } else {
                        FacturaBIDTO f = new FacturaBIDTO(selected.getNumFactinterno());
                        f.setTipDocum(selected.getTipDocum());
                        f.setIndPacontable(selected.getIndPacontable());
                        f.setCodCliente(selected.getCodCliente());
                        facturaBIBusiness.delete(f);
                    }
                } else {
                    // Se trata de una simulacion
                    facturaSimulacionBIBusiness.delete(new FacturaSimulacionBIDTO(selected.getNumFactinterno()));
                }
                list.remove(selected);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_CLIENTES_INFO_DELETE,
                                        StringUtils.isBlank(selected.getNumFactura()) ? "" : selected.getNumFactura())));
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }

        }

        outcome = null;
    }

    public void prepararRecibo(ActionEvent event) {
        recibo = null;

        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.FALSE);
        if (selected != null) {
            recibo = null;

            try {
                recibo = reportingBusiness.generarRecibo(selected.getNumFactinterno(), selected.getNumFactura());
                if (recibo != null && recibo.getStream() != null) {
                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.TRUE);
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            } catch (ReportingException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            }
        } else {
            // todo no hay elemento seleccionado.
        }
    }

    public void generarProforma2Factura(ActionEvent event) {
        if (selected != null) {
            try {

                if (selected.getTipoFactura() != null && selected.getTipoFactura().intValue() == TipoFacturaEnum.REAL.getValue()
                        && selected.getTipDocum() != null && selected.getTipDocum().longValue() == TipoDocumentoEnum.PROFORMA.getId()) {
                    FacturaBIDTO f = facturaBIBusiness.findById(new FacturaBIDTO(selected.getNumFactinterno()));
                    if (bcliente == null) {
                        bcliente = clientesBIBusiness.findById(new ClientesBIDTO(cliente.getCodCliente()));
                    }
                    f.setId(null);
                    f.setNumFactura(null);
                    f.setFecEmision(new Date());
                    f.setFecVencimiento(null);

                    f.setModoFactura(ModoFacturaEnum.INMEDIATA.getValue());
                    List<FacturaConceptoBIDTO> c = new ArrayList<FacturaConceptoBIDTO>();
                    if (f.getConceptos() != null) {
                        for (FacturaConceptoBIDTO ele : f.getConceptos()) {
                            if (ele.getTipConcepto() != null && ele.getTipConcepto().intValue() != 1) {
                                c.add(ele);
                            }
                        }
                    }
                    Long numf = facturaBIBusiness.crearFactura(bcliente, f, c, LogCCBusiness.OPERACION.CREAR_FACTURA_BASE_PROFORMA);
                    if (numf != null) {
                        f = new FacturaBIDTO(selected.getNumFactinterno());
                        f.setTipDocum(TipoDocumentoEnum.PROFORMA.getId());
                        f.setCodCliente(selected.getCodCliente());
                        f.setIndPacontable(selected.getIndPacontable());
                        facturaBIBusiness.delete(f);
                        list = viewFacturaBIBusiness.findFacturasByCliente(new ViewFacturaBIDTO().setCodClienteObject(cliente.getId()));
                        selected = null;

                        pasoAContabilidad(facturaBIBusiness.findById(new FacturaBIDTO(numf)));
                    } else {
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ERROR_PASAR_FI)));
                    }
                } else {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM)));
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

        outcome = null;
    }

    private void pasoAContabilidad(FacturaBIDTO factura) {
        try {
            if (factura.getTipDocum() == TipoDocumentoEnum.ABONO.getId() || factura.getTipDocum() == TipoDocumentoEnum.INSTANTANEA.getId()
                    || factura.getTipDocum() == TipoDocumentoEnum.CICLICA.getId()) {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BI_DIR_CONTABLE_ACCOUNTING);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    FacturaBIDTO facturaCreada = facturaBIBusiness.findById(factura);
                    if (facturaCreada != null && !StringUtils.isBlank(facturaCreada.getNumFactura())) {
                        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
                        Date date = new Date(System.currentTimeMillis());

                        if (!gosResourcesConn.pasoAContabilidad(null, null, null, null, null,
                                facturaCreada.getNumFactura() + "_" + formatter.format(date), facturaCreada.getId(), true, false)) {
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_PROC_CONTABLE_ERROR)));
                        }
                    }
                }
            }
        } catch (BusinessException | RuleException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void generarFacturaSimulada(ActionEvent evt) {
        try {
            facturar(true);
        } catch (BusinessException e) {
            list = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            list = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void generarFactura(ActionEvent evt) {
        try {
            if (!StringUtils.isBlank(passwdConfirmacion) && StringUtils.equals(JSFUtils.instance.getUser().getDigestPasswd(),
                    DigestUtilsEnum.instance.getStringMessageDigest(passwdConfirmacion, AlgorithmDigest.SHA1))) {
                facturar(false);
            } else {
                // La contraseña indicada es incorrecta
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_INCORRECT_PASSWORD)));
            }
        } catch (BusinessException e) {
            list = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            list = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void facturar(boolean simulacion) throws BusinessException, RuleException {
        StringBuilder params = new StringBuilder();

        params.append(" -f").append(codPeriodo);
        params.append(" -c").append(cliente.getId());

        if (simulacion)
            params.append(" -s1");

        if (fecEmision != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            params.append(" -e " + sdf.format(fecEmision));
        }

        if (this.sshBusiness.ejecutarComando(FinalParamGSEnum.BI_CLIENTESTART, params.toString()) == 0) {

            if (pasoCobro != null && pasoCobro.equals(Boolean.TRUE)) {
                FacturaBIDTO facturaFind = new FacturaBIDTO();
                facturaFind.setCodCliente(cliente.getId());
                facturaFind.setCodPeriodo(codPeriodo);
                facturaFind.setIndPacobros(0);

                List<FacturaBIDTO> listFactura = facturaBIBusiness.find(facturaFind);

                if (listFactura != null && !listFactura.isEmpty()) {
                    for (FacturaBIDTO facturaLoop : listFactura) {
                        facturaBIBusiness.pasoACobros(facturaLoop);
                    }
                }
            }

            ViewFacturaBIDTO dto = new ViewFacturaBIDTO();
            dto.setCodCliente(cliente.getId());
            list = viewFacturaBIBusiness.findFacturasByCliente(dto);
            selected = null;
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
        }
    }

    /**
     * @return the viewFacturaBIBusiness
     */
    public IViewFacturaBIBusiness getViewFacturaBIBusiness() {
        return viewFacturaBIBusiness;
    }

    /**
     * @param viewFacturaBIBusiness
     *            the viewFacturaBIBusiness to set
     */
    public void setViewFacturaBIBusiness(IViewFacturaBIBusiness viewFacturaBIBusiness) {
        this.viewFacturaBIBusiness = viewFacturaBIBusiness;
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
     * @return the list
     */
    public List<ViewFacturaBIDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<ViewFacturaBIDTO> list) {
        this.list = list;
    }

    /**
     * @return the selected
     */
    public ViewFacturaBIDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(ViewFacturaBIDTO selected) {
        this.selected = selected;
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
     * @return the facturaSimulacionBIBusiness
     */
    public IFacturaSimulacionBIBusiness getFacturaSimulacionBIBusiness() {
        return facturaSimulacionBIBusiness;
    }

    /**
     * @param facturaSimulacionBIBusiness
     *            the facturaSimulacionBIBusiness to set
     */
    public void setFacturaSimulacionBIBusiness(IFacturaSimulacionBIBusiness facturaSimulacionBIBusiness) {
        this.facturaSimulacionBIBusiness = facturaSimulacionBIBusiness;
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

    public ISSHBusiness getSshBusiness() {
        return sshBusiness;
    }

    public void setSshBusiness(ISSHBusiness sshBusiness) {
        this.sshBusiness = sshBusiness;
    }

    /**
     * @return the urlFile
     */
    public String getUrlFile() {
        return urlFile;
    }

    /**
     * @param urlFile
     *            the urlFile to set
     */
    public void setUrlFile(String urlFile) {
        this.urlFile = urlFile;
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
     * @return the codPeriodo
     */
    public Long getCodPeriodo() {
        return codPeriodo;
    }

    /**
     * @param codPeriodo
     *            the codPeriodo to set
     */
    public void setCodPeriodo(Long codPeriodo) {
        this.codPeriodo = codPeriodo;
    }

    /**
     * @return the email
     */
    public String getEmail() {
        return email;
    }

    /**
     * @param email
     *            the email to set
     */
    public void setEmail(String email) {
        this.email = email;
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
     * @return the periodos
     */
    public List<SelectItem> getPeriodos() {
        return periodos;
    }

    /**
     * @param periodos
     *            the periodos to set
     */
    public void setPeriodos(List<SelectItem> periodos) {
        this.periodos = periodos;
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
     * @return the mostrarAvisoCobros
     */
    public boolean isMostrarAvisoCobros() {
        return mostrarAvisoCobros;
    }

    /**
     * @param mostrarAvisoCobros
     *            the mostrarAvisoCobros to set
     */
    public void setMostrarAvisoCobros(boolean mostrarAvisoCobros) {
        this.mostrarAvisoCobros = mostrarAvisoCobros;
    }

    /**
     * @return the mostrarAvisoContable
     */
    public boolean isMostrarAvisoContable() {
        return mostrarAvisoContable;
    }

    /**
     * @param mostrarAvisoContable
     *            the mostrarAvisoContable to set
     */
    public void setMostrarAvisoContable(boolean mostrarAvisoContable) {
        this.mostrarAvisoContable = mostrarAvisoContable;
    }

    /**
     * @return the passwdConfirmacion
     */
    public String getPasswdConfirmacion() {
        return passwdConfirmacion;
    }

    /**
     * @param passwdConfirmacion
     *            the passwdConfirmacion to set
     */
    public void setPasswdConfirmacion(String passwdConfirmacion) {
        this.passwdConfirmacion = passwdConfirmacion;
    }

    /**
     * @return the imprFacturae
     */
    public final boolean isImprFacturae() {
        return imprFacturae;
    }

    /**
     * @param imprFacturae
     *            the imprFacturae to set
     */
    public final void setImprFacturae(boolean imprFacturae) {
        this.imprFacturae = imprFacturae;
    }

    /**
     * @return the carteraCOBusiness
     */
    public final ICarteraCOBusiness getCarteraCOBusiness() {
        return carteraCOBusiness;
    }

    /**
     * @param carteraCOBusiness
     *            the carteraCOBusiness to set
     */
    public final void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    /**
     * @return the mostrarAvisoCartera
     */
    public final boolean isMostrarAvisoCartera() {
        return mostrarAvisoCartera;
    }

    /**
     * @param mostrarAvisoCartera
     *            the mostrarAvisoCartera to set
     */
    public final void setMostrarAvisoCartera(boolean mostrarAvisoCartera) {
        this.mostrarAvisoCartera = mostrarAvisoCartera;
    }

    /**
     * @return the bcliente
     */
    public final ClientesBIDTO getBcliente() {
        return bcliente;
    }

    /**
     * @param bcliente
     *            the bcliente to set
     */
    public final void setBcliente(ClientesBIDTO bcliente) {
        this.bcliente = bcliente;
    }

    /**
     * @return the clientesBIBusiness
     */
    public final IClientesBIBusiness getClientesBIBusiness() {
        return clientesBIBusiness;
    }

    /**
     * @param clientesBIBusiness
     *            the clientesBIBusiness to set
     */
    public final void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }

    public CambiarClienteFacturaBean getCambiarClienteFacturaBean() {
        return cambiarClienteFacturaBean;
    }

    public void setCambiarClienteFacturaBean(CambiarClienteFacturaBean cambiarClienteFacturaBean) {
        this.cambiarClienteFacturaBean = cambiarClienteFacturaBean;
    }

    public void setConfigMailBusiness(IConfigMailBusiness configMailBusiness) {
        this.configMailBusiness = configMailBusiness;
    }

    public GosResourcesConn getGosResourcesConn() {
        return gosResourcesConn;
    }

    public void setGosResourcesConn(GosResourcesConn gosResourcesConn) {
        this.gosResourcesConn = gosResourcesConn;
    }

    public Date getFecEmision() {
        return fecEmision;
    }

    public void setFecEmision(Date fecEmision) {
        this.fecEmision = fecEmision;
    }

    public Boolean getPasoCobro() {
        return pasoCobro;
    }

    public void setPasoCobro(Boolean pasoCobro) {
        this.pasoCobro = pasoCobro;
    }

    public boolean isMostrarImprimirRecibo() {
        return mostrarImprimirRecibo;
    }

    public void setMostrarImprimirRecibo(boolean mostrarImprimirRecibo) {
        this.mostrarImprimirRecibo = mostrarImprimirRecibo;
    }

}
