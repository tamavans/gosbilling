package es.gossan.gosbilling.clientes.cc.bean;

import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.validator.routines.EmailValidator;
import org.apache.log4j.Logger;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.StreamedContent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.BasicDTO;
import es.gossan.core.jsf.table.ColumnModel;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.excel.IExcelFacade;
import es.gossan.excel.billing.request.RequestBuscadorCliente;
import es.gossan.excel.exception.ExcelException;
import es.gossan.excel.parser.TipoParser;
import es.gossan.gosbilling.callcenter.cl.business.IBlackListCLBusiness;
import es.gossan.gosbilling.callcenter.cl.dto.BlackListCLDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteAtributoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteBuscadorCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.comunicaciones.procesos.ProcesoEnvioCorreoBusqueda;
import es.gossan.gosbilling.comunicaciones.procesos.ProcesoEnvioSMSBusqueda;
import es.gossan.gosbilling.direccion.ge.business.ILocalidadGEBusiness;
import es.gossan.gosbilling.direccion.ge.business.IProvinciaGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.ProvinciaGEDTO;
import es.gossan.gosbilling.facturas.bi.business.ICiclosBIBusiness;
import es.gossan.gosbilling.ge.business.ITipoImpresionGEBusiness;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;
import es.gossan.gosbilling.param.cc.business.IAtributosBusiness;
import es.gossan.gosbilling.param.cc.business.ICATClienteBusiness;
import es.gossan.gosbilling.param.cc.business.IGRPImpresionBusiness;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class SearchClienteBean extends BasicBean {

    private static final String COMODINLIKE = "%";

    private static final long MAX_RESULT = 300l;

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6035558555558341194L;

    private static final Logger logger = Logger.getLogger(SearchClienteBean.class);

    private static final String CLIENTE_COOKIE = "columns.search.cliente";

    // combos
    private ICATClienteBusiness catClienteBusiness;
    private ICiclosBIBusiness ciclosBIBusiness;
    private IProvinciaGEBusiness provinciaGEBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private ILocalidadGEBusiness localidadGEBusiness;
    private IGRPImpresionBusiness grpImpresionBusiness;
    private IAtributosBusiness atributosCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    private IBlackListCLBusiness blackListCLBusiness;
    private ITipoImpresionGEBusiness tipoImpresionGEBusiness;

    // Exportación a excel
    private IExcelFacade excelFacade;

    // entidades
    private IClienteCCBusiness clienteCCBusiness;

    private ILogCCBusiness logCCBusiness;

    private List<ClienteBuscadorCCDTO> list;
    private List<ColumnModel> columns;
    private ClienteBuscadorCCDTO selected;

    private ClienteCCDTO filter;
    private ClienteCCDTO filterInterno;

    private List<SelectItem> categorias;
    private List<SelectItem> ciclos;
    private List<SelectItem> provincias;
    private List<SelectItem> formasPago;
    private List<SelectItem> grpImpresion;
    private List<SelectItem> tipoImpresion;
    private List<SelectItem> atributos;
    private CheckBoxPopup checkBoxPopup;

    private int size;

    private int ffechas = 0; // 1 fecha alta, 2 fecha baja, 0 = No filtrar, 3 solo en alta, 4 solo en baja

    private String fieldNameNDVencimiento = "";
    // Localidad seleccionada en el filtro.
    private BasicDTO localidad;

    private StreamedContent file;

    private String grpFieldImpresion;
    private boolean mostrarEnvioMail;
    private String subjectMail;
    private String bodyMail;
    private String mailNotificacion;
    private String bodySms;
    private String mailNotificacionSms;
    private boolean exportarAtributosExcel = false;
    private boolean exportarPaqueteExcel = false;

    private boolean callCenter = false;
    private String actionCallCenter = "";
    private boolean existBlacklistcall = false;

    private long limiteResultados = MAX_RESULT;

    private String comodin = COMODINLIKE;

    private List<AdjuntoDTO> adjuntos;

    private boolean mostrarFormulario;

    @Override
    public void init() {
        try {

            limiteResultados = MAX_RESULT;

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BUSCADOR_LIMITE_RESULTADOS);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                try {
                    limiteResultados = Long.parseLong(param.getValor());
                } catch (Exception e) {
                    limiteResultados = MAX_RESULT;
                }
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.EXCEL_CLIENTE_MOSTRAR_ATRIBUTOS);
            exportarAtributosExcel = (param != null && !StringUtils.isBlank(param.getValor()));

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.EXCEL_CLIENTE_MOSTRAR_PAQUETES);
            exportarPaqueteExcel = (param != null && !StringUtils.isBlank(param.getValor()));

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BUSCADOR_NO_USAR_COMODIN);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                comodin = "";
            }
            param = null;

            filter = new ClienteCCDTO();
            String defdir = GosSystemEnum.instance.value(GosSystemEnum.DEF_SEARCH_DIR);
            if (!StringUtils.isBlank(defdir) && "4".equalsIgnoreCase(defdir)) {
                filter.setTipoDireccion(4);// Instalación
            } else {
                filter.setTipoDireccion(2);// Facturacion
            }
            categorias = UtilsEnum.instance.parser2SelectItem(catClienteBusiness.findAll(null));
            ciclos = UtilsEnum.instance.parser2SelectItem(ciclosBIBusiness.findAll(null));
            formasPago = UtilsEnum.instance.parser2SelectItem(formaPagoCOBusiness.find(new FormaPagoCODTO().setIndVisibleObject(1)));
            grpImpresion = UtilsEnum.instance.parser2SelectItem(grpImpresionBusiness.findAll(null));
            grpFieldImpresion = UtilsMessagesEnum.instance.getMessage(GosSystemEnum.instance.value(GosSystemEnum.FIELD_CLIENT_CLASIFICACION));
            tipoImpresion = UtilsEnum.instance.parser2SelectItem(tipoImpresionGEBusiness.findAll(null));

            AtributosDTO filtro = new AtributosDTO();
            filtro.setTipo(2);
            atributos = UtilsEnum.instance.parser2SelectItem(atributosCCBusiness.find(filtro));
            filtro = null;

            try {
                fieldNameNDVencimiento = UtilsMessagesEnum.instance.getMessage(GosSystemEnum.instance.value(GosSystemEnum.FIELD_CLIENT_NDVENC));
            } catch (Exception e) {
                logger.error(e.getMessage(), new BusinessException(e.getMessage(), e));
            }

            ProvinciaGEDTO fprov = new ProvinciaGEDTO();
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEF_PROVINCIA);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                try {
                    fprov.setPaisGEDTO(new PaisGEDTO(Long.parseLong(param.getValor()), null, null));
                } catch (NumberFormatException nfe) {
                    fprov.setPaisGEDTO(new PaisGEDTO(PaisGEDTO.SPAIN, null, null));
                    logger.error("Error al parsear el parametro del sistema pais por defecto, revisar configuración.", nfe);
                }
            }
            provincias = UtilsEnum.instance.parser2SelectItem(provinciaGEBusiness.findAll(fprov));

            initColumns();
            file = null;

            try {
                ffechas = Integer.parseInt(GosSystemEnum.instance.value(GosSystemEnum.DEF_SEARCH_CLIENTE));
            } catch (Exception ex) {
                ffechas = 0;
                logger.error(ex.getMessage(), ex);
            }

            callCenter = (!StringUtils.isBlank(JSFUtils.instance.getParameter("cc")));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void initColumns() {
        columns = new ArrayList<ColumnModel>();
        String cookie = JSFUtils.instance.getCookie(CLIENTE_COOKIE);

        CallBackAction cbAction = new CallBackAction() {
            @Override
            public void action() {
                List<String> fields = checkBoxPopup.obtenerElmentosSeleccionados();
                if (fields != null && !fields.isEmpty()) {
                    columns = new ArrayList<ColumnModel>();
                    for (String ele : fields) {
                        addColumns(ele);
                    }
                }

            }
        };

        // Eliminamos "ccc", por seguridad, si el cliente necesita poder ver este campo dsd el buscador habría que aplicar si tiene permisos para
        // verlo.
        checkBoxPopup.init(
                Arrays.asList("name", "primerApellido", "segundoApellido", "direccion", "fecAlta", "fecBaja", "facturable", "tipoImpresion",
                        "diasVencimiento", "formaPago", "dni", "catCliente", "telefono1", "telefono2", "grupo", "fax", "mail", "observaciones",
                        "obsFactura", "usuario", "passwd", "localidad"),
                cbAction, ClienteBuscadorCCDTO.class, CLIENTE_COOKIE, FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SEARCH_LIST_FIELD);

        if (!StringUtils.isBlank(cookie)) {
            for (String attr : cookie.split(" ")) {
                try {
                    if (StringUtils.equals(attr, "name") || ClienteBuscadorCCDTO.class.getDeclaredField(attr) != null) {
                        addColumns(attr);
                        checkBoxPopup.markItem(attr);
                    }
                } catch (SecurityException e) {
                } catch (NoSuchFieldException e) {

                }
            }
        } else {
            int numMaxFieldShow = 0;
            // sera fijo xhtml --> columns.add(new
            // ColumnModel(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SEARCH_LIST_FIELD + "id"), "id"));
            columns.add(new ColumnModel(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SEARCH_LIST_FIELD + "name"),
                    "name"));
            checkBoxPopup.markItem("name");
            for (Field field : ClienteBuscadorCCDTO.class.getDeclaredFields()) {
                if (!field.getName().equalsIgnoreCase("serialVersionUID")) {
                    addColumns(field.getName());
                    checkBoxPopup.markItem(field.getName());
                    if (numMaxFieldShow > 3) {
                        break;
                    }
                    numMaxFieldShow++;
                }
            }
        }

    }

    /**
     * @param ele
     */
    private void addColumns(String ele) {

        if (StringUtils.equalsIgnoreCase("direccion", ele)) {
            columns.add(new ColumnModel(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SEARCH_LIST_FIELD + ele), ele,
                    "300"));
        } else if (StringUtils.equalsIgnoreCase("fecAlta", ele)) {
            columns.add(new ColumnModel(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SEARCH_LIST_FIELD + ele), ele,
                    "90"));
        } else if (StringUtils.equalsIgnoreCase("fecBaja", ele)) {
            columns.add(new ColumnModel(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SEARCH_LIST_FIELD + ele), ele,
                    "90"));
        } else if (StringUtils.equalsIgnoreCase("telefono1", ele)) {
            columns.add(new ColumnModel(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SEARCH_LIST_FIELD + ele), ele,
                    "100"));
        } else if (StringUtils.equalsIgnoreCase("telefono2", ele)) {
            columns.add(new ColumnModel(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SEARCH_LIST_FIELD + ele), ele,
                    "100"));
        } else if (StringUtils.equalsIgnoreCase("fax", ele)) {
            columns.add(new ColumnModel(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SEARCH_LIST_FIELD + ele), ele,
                    "100"));
        } else if (StringUtils.equalsIgnoreCase("name", ele)) {
            columns.add(new ColumnModel(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SEARCH_LIST_FIELD + ele), ele,
                    "120"));
        } else if (StringUtils.equalsIgnoreCase("primerApellido", ele)) {
            columns.add(new ColumnModel(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SEARCH_LIST_FIELD + ele), ele,
                    "100"));
        } else if (StringUtils.equalsIgnoreCase("segundoApellido", ele)) {
            columns.add(new ColumnModel(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SEARCH_LIST_FIELD + ele), ele,
                    "100"));
        } else {
            columns.add(
                    new ColumnModel(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SEARCH_LIST_FIELD + ele), ele, ""));
        }
    }

    public void search(ActionEvent evt) {
        List<ClienteCCDTO> elist = null;
        list = null;
        size = 0;
        try {
            if (validar()) {
                filterInterno = new ClienteCCDTO();
                try {
                    BeanUtils.copyProperties(filterInterno, filter);
                } catch (Exception e) {
                    filterInterno = filter;
                    logger.error(e.getMessage(), e);
                }

                filterInterno.setTxtIndfiscal(UtilsEnum.instance
                        .comodinUnico(!StringUtils.isBlank(filter.getTxtIndfiscal()) ? comodin + filter.getTxtIndfiscal() + comodin : null));
                filterInterno.setTxtNombre(UtilsEnum.instance
                        .comodinUnico(!StringUtils.isBlank(filter.getTxtNombre()) ? COMODINLIKE + filter.getTxtNombre() + COMODINLIKE : null));
                filterInterno.setTxtApellido(UtilsEnum.instance
                        .comodinUnico(!StringUtils.isBlank(filter.getTxtApellido()) ? comodin + filter.getTxtApellido() + comodin : null));
                filterInterno.setTxtLastApellido(UtilsEnum.instance
                        .comodinUnico(!StringUtils.isBlank(filter.getTxtLastApellido()) ? comodin + filter.getTxtLastApellido() + comodin : null));
                filterInterno.setTxtCalle(UtilsEnum.instance.comodinUnico(!StringUtils.isBlank(filter.getTxtCalle())
                        ? COMODINLIKE + StringUtils.replace(StringUtils.trim(filter.getTxtCalle()), " ", COMODINLIKE) + COMODINLIKE
                        : null));
                filterInterno.setTxtNumtelf1(UtilsEnum.instance
                        .comodinUnico(!StringUtils.isBlank(filter.getTxtNumtelf1()) ? comodin + filter.getTxtNumtelf1() + comodin : null));
                filterInterno.setTxtEmail(UtilsEnum.instance
                        .comodinUnico(!StringUtils.isBlank(filter.getTxtEmail()) ? comodin + filter.getTxtEmail() + comodin : null));
                filterInterno.setTxtObservaciones(UtilsEnum.instance
                        .comodinUnico(!StringUtils.isBlank(filter.getTxtObservaciones()) ? comodin + filter.getTxtObservaciones() + comodin : null));
                filterInterno
                        .setTxtObsFactura(!StringUtils.isBlank(filter.getTxtObsFactura()) ? comodin + filter.getTxtObsFactura() + comodin : null);
                filterInterno.setTxtAtributo(!StringUtils.isBlank(filter.getTxtAtributo()) ? comodin + filter.getTxtAtributo() + comodin : null);
                filterInterno.setNumDiasvenc(!StringUtils.isBlank(filter.getNumDiasvenc()) ? comodin + filter.getNumDiasvenc() + comodin : null);
                // filterInterno.setLocalidad(!StringUtils.isBlank(filter.getLocalidad()) ? "%" + filter.getLocalidad().trim().replace(" ", "%") + "%"
                // :
                // null);

                // filterInterno.setTipoDireccion(tipoDireccion)

                filterInterno.setIndFacturable(filter.getIndFacturable());
                if (!StringUtils.isBlank(filterInterno.getTxtNumformatopago())) {
                    filterInterno.setTxtNumformatopago(comodin + StringUtils.replace(
                            StringUtils.trim(StringUtils.replace(StringUtils.replace(filterInterno.getTxtNumformatopago(), "-", ""), " ", "")),
                            comodin, "") + comodin);
                } else {
                    filterInterno.setTxtNumformatopago(null);
                }
                if (localidad != null && localidad.getId() != null) {
                    filterInterno.setCodLocalidad(localidad.getId());
                } else {
                    filterInterno.setCodLocalidad(null);
                }

                switch (ffechas) {
                    case 1:
                        filterInterno.setFiltrarAltaBaja(null);
                        filterInterno.setFecBaja(null);
                        break;
                    case 2:
                        filterInterno.setFiltrarAltaBaja(null);
                        filterInterno.setFecAlta(null);
                        break;
                    case 3:
                        filterInterno.setFiltrarAltaBaja(3);
                        break;
                    case 4:
                        filterInterno.setFiltrarAltaBaja(4);
                        break;
                    default:
                        filterInterno.setFiltrarAltaBaja(null);
                        filterInterno.setFecBaja(null);
                        filterInterno.setFecAlta(null);
                        filterInterno.setFecHasta(null);
                }

                if (filter.getTipoImpresion() != null && filter.getTipoImpresion().getId() != null)
                    filterInterno.setTipoImpresion(filter.getTipoImpresion());
                filterInterno.setHistorico(filter.getHistorico());
                filterInterno.setLimiteResultados(limiteResultados);
                elist = clienteCCBusiness.find(filterInterno);

                if (elist != null && !elist.isEmpty()) {
                    list = new ArrayList<ClienteBuscadorCCDTO>();

                    for (ClienteCCDTO ele : elist) {
                        list.add(ClienteBuscadorCCDTO.clienteCC2ClienteBuscador(ele));
                    }

                    size = list.size();
                } else {
                    // si listado vacío
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SEARCH_EMPTY)));
                }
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

    /**
     * valida los datos antes de enviarlos
     * 
     * @return
     */
    private boolean validar() {
        boolean valid = true;

        if (ffechas == 1) {
            if (filter.getFecAlta() == null && filter.getFecHasta() != null || filter.getFecAlta() != null && filter.getFecHasta() == null) {
                valid = false;
                // MESSAGE_SEARCH_CLIENTE_FALTA =Debe iformas los dos campos para buscar por fecha alta
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SEARCH_CLIENTE_FALTA)));
            }

            if (filter.getFecAlta() != null && filter.getFecHasta() != null && filter.getFecAlta().after(filter.getFecHasta())) {
                valid = false;
                // MESSAGE_SEARCH_CLIENTE_FINIFIN = La fecha de inicio debe ser inferior al fecha fin.
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SEARCH_CLIENTE_FINIFIN)));
            }
        } else if (ffechas == 2) {

            if (filter.getFecBaja() == null && filter.getFecHasta() != null || filter.getFecBaja() != null && filter.getFecHasta() == null) {
                valid = false;
                // MESSAGE_SEARCH_CLIENTE_BAJA=Debe iformas los dos campos para buscar por fecha baja
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SEARCH_CLIENTE_FBAJA)));
            }

            if (filter.getFecBaja() != null && filter.getFecHasta() != null && filter.getFecBaja().after(filter.getFecHasta())) {
                valid = false;
                // MESSAGE_SEARCH_CLIENTE_FINIFIN = La fecha de inicio debe ser inferior al fecha fin.
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SEARCH_CLIENTE_FINIFIN)));
            }
        }
        return valid;
    }

    public void generarExcel(ActionEvent evt) {
        List<ClienteCCDTO> elist = null;
        try {
            file = null;
            if (filterInterno != null && list != null && !list.isEmpty()) {

                LogCCDTO log = new LogCCDTO();
                log.setCodAbonado(null);
                log.setCodCliente(null);
                log.setDescription("Exportada búsqueda");
                log.setTxtOperacion(LogCCBusiness.OPERACION.EXPORTAR.name());
                log.setClase(SearchClienteBean.class);
                logCCBusiness.create(log);

                filterInterno.setLimiteResultados(65000l);
                elist = clienteCCBusiness.find(filterInterno);

                /*
                 * (SELECT rtrim(xmlagg(xmlelement(ciudades, A.TXT_ATRIBUTO || ': ' || CA.TXT_VALOR ||', ')).extract('//text()'), ', ') as atributos
                 * FROM CC_CLIENTE_ATRIBUTO CA INNER JOIN CC_ATRIBUTOS A ON (CA.COD_ATRIBUTO = A.COD_ATRIBUTO) WHERE COD_CLIENTE =c.cod_cliente) as
                 * atributos
                 */
                if (elist != null && !elist.isEmpty()) {
                    RequestBuscadorCliente req = new RequestBuscadorCliente();
                    req.setTipo(TipoParser.BUSCADOR_CLIENTES);
                    req.setList(elist);
                    req.setImprimirAtributos(exportarAtributosExcel);
                    req.setImprimePaquete(exportarPaqueteExcel);
                    req.setNameFile(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.EXCEL_FILENAME_CLIENTE)
                            + new SimpleDateFormat("yyyyMMdd").format(new Date()));

                    if (exportarAtributosExcel || exportarPaqueteExcel) {
                        for (ClienteCCDTO c : elist) {
                            if (exportarAtributosExcel)
                                c.setAtributos(clienteAtributoCCBusiness.obtenerAtributosCliente(new ClienteAtributoCCDTO().setClienteObject(c)));
                            if (exportarPaqueteExcel)
                                c.setAbonados(clienteCCBusiness.obtenerAbonadosPaquetesBuscador(c));
                        }
                    }
                    file = excelFacade.exportarExcel(req);
                } else {
                    // si listado vacío
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SEARCH_EMPTY)));
                }
            } else {
                // si listado vacío
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SEARCH_EMPTY)));
            }
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (ExcelException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public List<LocalidadGEDTO> complete(String query) {
        List<LocalidadGEDTO> results = null;

        try {
            LocalidadGEDTO filtro = new LocalidadGEDTO();
            if (!StringUtils.isBlank(query)) {
                filtro.setName(COMODINLIKE + query + COMODINLIKE);
            }
            results = localidadGEBusiness.obtenerCombo(filtro);
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
        }

        return results;
    }

    public String accion() {
        String outcome;
        if (selected != null) {
            outcome = StaticRed.SERVICIOS_CLIENTE + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + selected.getId();
        } else {
            outcome = null;
        }
        return outcome;
    }

    public void abrirSeleccionColumnas(ActionEvent event) {
        this.checkBoxPopup.setVisible(true);
    }

    public void preparaAccion(ActionEvent evt) {
        selected = (ClienteBuscadorCCDTO) evt.getComponent().getAttributes().get("ele");
    }

    public void lanzarEnvioMasivo(ActionEvent evt) {
        boolean ok = true;

        try {
            if (StringUtils.isBlank(subjectMail)) {
                ok = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROCESO_ENVIO_MAIL_CLIENTE_BUSCADOR_VALIDAR_ASUNTO)));
            }

            if (StringUtils.isBlank(bodyMail)) {
                ok = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROCESO_ENVIO_MAIL_CLIENTE_BUSCADOR_VALIDAR_MENSAJE)));
            }

            if (!StringUtils.isBlank(mailNotificacion) && !EmailValidator.getInstance().isValid(StringUtils.trim(mailNotificacion))) {
                ok = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROCESO_ENVIO_MAIL_CLIENTE_BUSCADOR_VALIDAR_NOTIF)));
            }

            if (ok) {

                LogCCDTO log = new LogCCDTO();
                log.setCodAbonado(null);
                log.setCodCliente(null);
                log.setDescription("Envío correo a través de búsqueda");
                log.setTxtOperacion(LogCCBusiness.OPERACION.ENVIO_EMAIL.name());
                log.setClase(SearchClienteBean.class);
                logCCBusiness.create(log);

                ProcesoEnvioCorreoBusqueda proceso = new ProcesoEnvioCorreoBusqueda(subjectMail, bodyMail, this.filterInterno, null, mailNotificacion,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROCESO_ENVIO_MAIL_CLIENTE_BUSCADOR_INFO), adjuntos);
                proceso.start();
                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);

                mostrarFormulario = false;
            }
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void lanzarEnvioMasivoSMS(ActionEvent event) {
        boolean ok = true;

        try {
            if (StringUtils.isBlank(bodySms)) {
                ok = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROCESO_ENVIO_MAIL_CLIENTE_BUSCADOR_VALIDAR_MENSAJE)));
            }

            if (!StringUtils.isBlank(mailNotificacionSms) && !EmailValidator.getInstance().isValid(StringUtils.trim(mailNotificacionSms))) {
                ok = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROCESO_ENVIO_MAIL_CLIENTE_BUSCADOR_VALIDAR_NOTIF)));
            }

            if (ok) {

                LogCCDTO log = new LogCCDTO();
                log.setCodAbonado(null);
                log.setCodCliente(null);
                log.setDescription("Envío SMS a través de búsqueda");
                log.setTxtOperacion(LogCCBusiness.OPERACION.ENVIO_SMS.name());
                log.setClase(SearchClienteBean.class);
                logCCBusiness.create(log);

                ProcesoEnvioSMSBusqueda proceso = new ProcesoEnvioSMSBusqueda(bodySms, this.filterInterno, null, mailNotificacionSms,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROCESO_ENVIO_MAIL_CLIENTE_BUSCADOR_INFO));
                proceso.start();
                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);

                mostrarFormulario = false;
            }
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void checkBlackList(ActionEvent event) {
        ClienteBuscadorCCDTO cli = (ClienteBuscadorCCDTO) event.getComponent().getAttributes().get("ele");
        actionCallCenter = null;
        existBlacklistcall = false;
        if (cli != null) {
            try {
                List<BlackListCLDTO> elist = blackListCLBusiness
                        .find(new BlackListCLDTO().setTxtIdentificadorFiscalObject(cli.getDni()).setFiltrarFechaHastaActual(true));
                if (elist != null && !elist.isEmpty()) {
                    StringBuilder sbuild = new StringBuilder();
                    for (BlackListCLDTO item : elist) {
                        sbuild.append("\n").append(item.getTxtIdentificadorFiscal()).append(" - ").append(item.getTxtNombre());
                        if (!StringUtils.isBlank(item.getTxtApellidos())) {
                            sbuild.append(" ").append(item.getTxtApellidos()).append(", ");
                        }
                    }
                    JSFUtils.instance.addResponseParam("blackList", StringUtils.substring(sbuild.toString(), 0, sbuild.length() - 2));
                    existBlacklistcall = true;
                }

                actionCallCenter = StaticRed.CALL_CENTER_SELEC_ASISTENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                        + String.valueOf(cli.getId());
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public void handleFileUpload(FileUploadEvent event) {

        if (event.getFile() != null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Succesful", event.getFile().getFileName() + " is uploaded."));

            if (adjuntos == null) {
                adjuntos = new ArrayList<>();
            }
            adjuntos.add(new AdjuntoDTO(event.getFile().getFileName(), event.getFile().getContents()));
        }
    }

    public void handleMostrarFormulario() {
        mostrarFormulario = true;
    }

    public void handleOcultarFormulario() {
        mostrarFormulario = false;
    }

    public String goToAssistant() {
        if (existBlacklistcall) {
            return null;
        }
        return actionCallCenter;
    }

    public String forceToAssistant() {
        return actionCallCenter;
    }

    /**
     * @return the selected
     */
    public ClienteBuscadorCCDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(ClienteBuscadorCCDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the filterInterno
     */
    public ClienteCCDTO getFilterInterno() {
        return filterInterno;
    }

    /**
     * @param filterInterno
     *            the filterInterno to set
     */
    public void setFilterInterno(ClienteCCDTO filterInterno) {
        this.filterInterno = filterInterno;
    }

    /**
     * @return the mostrarEnvioMail
     */
    public boolean isMostrarEnvioMail() {
        return mostrarEnvioMail;
    }

    /**
     * @param mostrarEnvioMail
     *            the mostrarEnvioMail to set
     */
    public void setMostrarEnvioMail(boolean mostrarEnvioMail) {
        this.mostrarEnvioMail = mostrarEnvioMail;
    }

    /**
     * @return the subjectMail
     */
    public String getSubjectMail() {
        return subjectMail;
    }

    /**
     * @param subjectMail
     *            the subjectMail to set
     */
    public void setSubjectMail(String subjectMail) {
        this.subjectMail = subjectMail;
    }

    /**
     * @return the bodyMail
     */
    public String getBodyMail() {
        return bodyMail;
    }

    /**
     * @param bodyMail
     *            the bodyMail to set
     */
    public void setBodyMail(String bodyMail) {
        this.bodyMail = bodyMail;
    }

    /**
     * @return the mailNotificacion
     */
    public String getMailNotificacion() {
        return mailNotificacion;
    }

    /**
     * @param mailNotificacion
     *            the mailNotificacion to set
     */
    public void setMailNotificacion(String mailNotificacion) {
        this.mailNotificacion = mailNotificacion;
    }

    /**
     * @return the list
     */
    public List<ClienteBuscadorCCDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<ClienteBuscadorCCDTO> list) {
        this.list = list;
    }

    /**
     * @return the filter
     */
    public ClienteCCDTO getFilter() {
        return filter;
    }

    /**
     * @param filter
     *            the filter to set
     */
    public void setFilter(ClienteCCDTO filter) {
        this.filter = filter;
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
     * @return the catClienteBusiness
     */
    public ICATClienteBusiness getCatClienteBusiness() {
        return catClienteBusiness;
    }

    /**
     * @param catClienteBusiness
     *            the catClienteBusiness to set
     */
    public void setCatClienteBusiness(ICATClienteBusiness catClienteBusiness) {
        this.catClienteBusiness = catClienteBusiness;
    }

    /**
     * @return the ciclosBIBusiness
     */
    public ICiclosBIBusiness getCiclosBIBusiness() {
        return ciclosBIBusiness;
    }

    /**
     * @param ciclosBIBusiness
     *            the ciclosBIBusiness to set
     */
    public void setCiclosBIBusiness(ICiclosBIBusiness ciclosBIBusiness) {
        this.ciclosBIBusiness = ciclosBIBusiness;
    }

    /**
     * @return the provinciaGEBusiness
     */
    public IProvinciaGEBusiness getProvinciaGEBusiness() {
        return provinciaGEBusiness;
    }

    /**
     * @param provinciaGEBusiness
     *            the provinciaGEBusiness to set
     */
    public void setProvinciaGEBusiness(IProvinciaGEBusiness provinciaGEBusiness) {
        this.provinciaGEBusiness = provinciaGEBusiness;
    }

    /**
     * @return the categorias
     */
    public List<SelectItem> getCategorias() {
        return categorias;
    }

    /**
     * @param categorias
     *            the categorias to set
     */
    public void setCategorias(List<SelectItem> categorias) {
        this.categorias = categorias;
    }

    /**
     * @return the ciclos
     */
    public List<SelectItem> getCiclos() {
        return ciclos;
    }

    /**
     * @param ciclos
     *            the ciclos to set
     */
    public void setCiclos(List<SelectItem> ciclos) {
        this.ciclos = ciclos;
    }

    /**
     * @return the provincias
     */
    public List<SelectItem> getProvincias() {
        return provincias;
    }

    /**
     * @param provincias
     *            the provincias to set
     */
    public void setProvincias(List<SelectItem> provincias) {
        this.provincias = provincias;
    }

    /**
     * @return the ffechas
     */
    public int getFfechas() {
        return ffechas;
    }

    /**
     * @param ffechas
     *            the ffechas to set
     */
    public void setFfechas(int ffechas) {
        this.ffechas = ffechas;

        switch (ffechas) {
            case 1:
                filter.setFecBaja(null);
                break;
            case 2:
                filter.setFecAlta(null);
                break;
            default:
                filter.setFecBaja(null);
                filter.setFecAlta(null);
                filter.setFecHasta(null);
        }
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
     * @return the formasPago
     */
    public List<SelectItem> getFormasPago() {
        return formasPago;
    }

    /**
     * @param formasPago
     *            the formasPago to set
     */
    public void setFormasPago(List<SelectItem> formasPago) {
        this.formasPago = formasPago;
    }

    /**
     * @return the columns
     */
    public List<ColumnModel> getColumns() {
        return columns;
    }

    /**
     * @param columns
     *            the columns to set
     */
    public void setColumns(List<ColumnModel> columns) {
        this.columns = columns;
    }

    /**
     * @return the size
     */
    public int getSize() {
        return size;
    }

    /**
     * @param size
     *            the size to set
     */
    public void setSize(int size) {
        this.size = size;
    }

    /**
     * @return the checkBoxPopup
     */
    public CheckBoxPopup getCheckBoxPopup() {
        return checkBoxPopup;
    }

    /**
     * @param checkBoxPopup
     *            the checkBoxPopup to set
     */
    public void setCheckBoxPopup(CheckBoxPopup checkBoxPopup) {
        this.checkBoxPopup = checkBoxPopup;
    }

    /**
     * @return the file
     */
    public StreamedContent getFile() {
        return file;
    }

    /**
     * @param file
     *            the file to set
     */
    public void setFile(StreamedContent file) {
        this.file = file;
    }

    /**
     * @return the excelFacade
     */
    public IExcelFacade getExcelFacade() {
        return excelFacade;
    }

    /**
     * @param excelFacade
     *            the excelFacade to set
     */
    public void setExcelFacade(IExcelFacade excelFacade) {
        this.excelFacade = excelFacade;
    }

    /**
     * @return the localidadGEBusiness
     */
    public ILocalidadGEBusiness getLocalidadGEBusiness() {
        return localidadGEBusiness;
    }

    /**
     * @param localidadGEBusiness
     *            the localidadGEBusiness to set
     */
    public void setLocalidadGEBusiness(ILocalidadGEBusiness localidadGEBusiness) {
        this.localidadGEBusiness = localidadGEBusiness;
    }

    /**
     * @return the localidad
     */
    public BasicDTO getLocalidad() {
        return localidad;
    }

    /**
     * @param localidad
     *            the localidad to set
     */
    public void setLocalidad(BasicDTO localidad) {
        this.localidad = localidad;
    }

    /**
     * @return the grpImpresionBusiness
     */
    public IGRPImpresionBusiness getGrpImpresionBusiness() {
        return grpImpresionBusiness;
    }

    /**
     * @param grpImpresionBusiness
     *            the grpImpresionBusiness to set
     */
    public void setGrpImpresionBusiness(IGRPImpresionBusiness grpImpresionBusiness) {
        this.grpImpresionBusiness = grpImpresionBusiness;
    }

    /**
     * @return the grpImpresion
     */
    public List<SelectItem> getGrpImpresion() {
        return grpImpresion;
    }

    /**
     * @param grpImpresion
     *            the grpImpresion to set
     */
    public void setGrpImpresion(List<SelectItem> grpImpresion) {
        this.grpImpresion = grpImpresion;
    }

    /**
     * @return the grpFieldImpresion
     */
    public String getGrpFieldImpresion() {
        return grpFieldImpresion;
    }

    /**
     * @param grpFieldImpresion
     *            the grpFieldImpresion to set
     */
    public void setGrpFieldImpresion(String grpFieldImpresion) {
        this.grpFieldImpresion = grpFieldImpresion;
    }

    /**
     * @return the atributos
     */
    public List<SelectItem> getAtributos() {
        return atributos;
    }

    /**
     * @param atributos
     *            the atributos to set
     */
    public void setAtributos(List<SelectItem> atributos) {
        this.atributos = atributos;
    }

    /**
     * @return the atributosCCBusiness
     */
    public IAtributosBusiness getAtributosCCBusiness() {
        return atributosCCBusiness;
    }

    /**
     * @param atributosCCBusiness
     *            the atributosCCBusiness to set
     */
    public void setAtributosCCBusiness(IAtributosBusiness atributosCCBusiness) {
        this.atributosCCBusiness = atributosCCBusiness;
    }

    /**
     * @return the fieldNameNDVencimiento
     */
    public String getFieldNameNDVencimiento() {
        return fieldNameNDVencimiento;
    }

    /**
     * @param fieldNameNDVencimiento
     *            the fieldNameNDVencimiento to set
     */
    public void setFieldNameNDVencimiento(String fieldNameNDVencimiento) {
        this.fieldNameNDVencimiento = fieldNameNDVencimiento;
    }

    /**
     * @return the paramGSBusiness
     */
    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    /**
     * @return the limiteResultados
     */
    public final long getLimiteResultados() {
        return limiteResultados;
    }

    /**
     * @param limiteResultados
     *            the limiteResultados to set
     */
    public final void setLimiteResultados(long limiteResultados) {
        this.limiteResultados = limiteResultados;
    }

    /**
     * @return the clienteAtributoCCBusiness
     */
    public final IClienteAtributoCCBusiness getClienteAtributoCCBusiness() {
        return clienteAtributoCCBusiness;
    }

    /**
     * @param clienteAtributoCCBusiness
     *            the clienteAtributoCCBusiness to set
     */
    public final void setClienteAtributoCCBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
    }

    /**
     * @return the callCenter
     */
    public final boolean isCallCenter() {
        return callCenter;
    }

    /**
     * @param callCenter
     *            the callCenter to set
     */
    public final void setCallCenter(boolean callCenter) {
        this.callCenter = callCenter;
    }

    /**
     * @return the blackListCLBusiness
     */
    public final IBlackListCLBusiness getBlackListCLBusiness() {
        return blackListCLBusiness;
    }

    /**
     * @param blackListCLBusiness
     *            the blackListCLBusiness to set
     */
    public final void setBlackListCLBusiness(IBlackListCLBusiness blackListCLBusiness) {
        this.blackListCLBusiness = blackListCLBusiness;
    }

    public String getBodySms() {
        return bodySms;
    }

    public void setBodySms(String bodySms) {
        this.bodySms = bodySms;
    }

    public List<AdjuntoDTO> getAdjuntos() {
        return adjuntos;
    }

    public void setAdjuntos(List<AdjuntoDTO> adjuntos) {
        this.adjuntos = adjuntos;
    }

    public List<SelectItem> getTipoImpresion() {
        return tipoImpresion;
    }

    public void setTipoImpresion(List<SelectItem> tipoImpresion) {
        this.tipoImpresion = tipoImpresion;
    }

    public ITipoImpresionGEBusiness getTipoImpresionGEBusiness() {
        return tipoImpresionGEBusiness;
    }

    public void setTipoImpresionGEBusiness(ITipoImpresionGEBusiness tipoImpresionGEBusiness) {
        this.tipoImpresionGEBusiness = tipoImpresionGEBusiness;
    }

    public String getMailNotificacionSms() {
        return mailNotificacionSms;
    }

    public void setMailNotificacionSms(String mailNotificacionSms) {
        this.mailNotificacionSms = mailNotificacionSms;
    }

    public ILogCCBusiness getLogCCBusiness() {
        return logCCBusiness;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public boolean isMostrarFormulario() {
        return mostrarFormulario;
    }

    public void setMostrarFormulario(boolean mostrarFormulario) {
        this.mostrarFormulario = mostrarFormulario;
    }
}
