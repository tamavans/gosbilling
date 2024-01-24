package es.gossan.gosbilling.abonado.cc.bean;

import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import es.gossan.excel.billing.request.RequestBuscadorAbonado;
import es.gossan.excel.exception.ExcelException;
import es.gossan.excel.parser.TipoParser;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoArticuloCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoAtributoCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoBuscadorCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.almacen.cc.business.IIVArticulosCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.clientes.cc.bean.AdjuntoDTO;
import es.gossan.gosbilling.clientes.cc.bean.CheckBoxPopup;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.comercial.mk.business.IAgrupacionesMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IComercialMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IServiciosMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.comunicaciones.procesos.ProcesoEnvioCorreoBusqueda;
import es.gossan.gosbilling.comunicaciones.procesos.ProcesoEnvioSMSBusqueda;
import es.gossan.gosbilling.direccion.ge.business.ILocalidadGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.facturas.bi.business.ICiclosBIBusiness;
import es.gossan.gosbilling.ge.business.ITecnologiaGEBusiness;
import es.gossan.gosbilling.ge.dto.TecnologiaGEDTO;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;
import es.gossan.gosbilling.param.cc.business.IAtributosBusiness;
import es.gossan.gosbilling.param.cc.business.ICATClienteBusiness;
import es.gossan.gosbilling.param.cc.business.IGRPImpresionBusiness;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.param.cc.dto.CATClienteDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.tarificacion.ra.business.IPatDescuLlamMKRABusiness;
import es.gossan.gosbilling.tarificacion.ra.business.IPlanTarifRABusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.PatDescuLlamMKRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.PlanTarifRADTO;

public class SearchAbonadoBean extends BasicBean {

    private static final String FIELD_IDENTIFICADOR = "identificador";
    private static final String FIELD_SERIAL_VERSION_UID = "serialVersionUID";
    private static final String FIELD_MAIL = "mail";
    private static final String FIELD_LOCALIDAD = "localidad";
    private static final String FIELD_OBSERVACIONES = "observaciones";
    private static final String FIELD_CICLO = "ciclo";
    private static final String FIELD_DESCUENTO_TARIFARIO = "descuentoTarifario";
    private static final String FIELD_PLAN_TARIFARIO = "planTarifario";
    private static final String FIELD_AGRUPACION_DESCUENTO = "agrupacionDescuento";
    private static final String FIELD_PAQUETE = "paquete";
    private static final String FIELD_FEC_INSTALACION = "fecInstalacion";
    private static final String FIELD_FEC_BAJA = "fecBaja";
    private static final String FIELD_FEC_ALTA = "fecAlta";
    private static final String FIELD_DIRECCION = "direccion";
    private static final String FIELD_NOMBRE_CLIENTE = "nombreCliente";
    private static final String FIELD_ALIAS = "alias";

    private static final long serialVersionUID = -972194159339147917L;

    private static final Logger logger = Logger.getLogger(SearchAbonadoBean.class);
    private static final long MAX_RESULT = 300l;

    private static final String ABONADO_COOKIE = "columns.search.abonado";

    // combos
    private IServiciosMKBusiness serviciosMKBusiness;
    private IPaquetesMKBusiness paquetesMKBusiness;
    private IIVArticulosCCBusiness ivArticulosCCBusiness;
    private IAgrupacionesMKBusiness agrupacionesMKBusiness;
    private IPlanTarifRABusiness planTarifRABusiness;
    private IPatDescuLlamMKRABusiness patDescuLlamMKRABusiness;
    private ICiclosBIBusiness ciclosBIBusiness;
    private ITecnologiaGEBusiness tecnologiaGEBusiness;
    private ILocalidadGEBusiness localidadGEBusiness;
    private ICATClienteBusiness catClienteBusiness;
    private IGRPImpresionBusiness grpImpresionBusiness;
    private IAtributosBusiness atributosCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness;
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    private IComercialMKBusiness comercialMKBusiness;

    // Exportación a excel
    private transient IExcelFacade excelFacade;

    private ILogCCBusiness logCCBusiness;

    // entidades
    private IAbonadosCCBusiness abonadosCCBusiness;

    // resultados
    private List<AbonadoBuscadorCCDTO> list;
    private List<ColumnModel> columns;
    private AbonadoBuscadorCCDTO selected;

    private CheckBoxPopup checkBoxPopup;

    // filtrado
    private AbonadosCCDTO filter;
    private AbonadosCCDTO filterInterno;
    // combos
    private List<SelectItem> servicios;
    private List<SelectItem> paquetes;
    private List<SelectItem> articulos;
    private List<SelectItem> agrupaciones;
    private List<SelectItem> planestarifario;
    private List<SelectItem> descTarif;
    private List<SelectItem> ciclos;
    private List<SelectItem> catclientes;
    private List<SelectItem> grpImpresionClientes;
    private List<SelectItem> atributos;
    private List<SelectItem> tecnologias;
    private List<SelectItem> comerciales;

    private int size;
    private int ffechas = 0; // 1 fecha alta, 2 fecha baja, 3 fecha instalacion; 0 = No filtrar

    // Excel
    private transient StreamedContent file;

    // Localidad seleccionada en el filtro.
    private BasicDTO localidad;

    private String subjectMail;
    private String bodyMail;
    private String mailNotificacion;
    private String mailNotificacionSMS;

    private long limiteResultados = MAX_RESULT;

    private boolean modoDescTarif = false;
    private boolean exportarArticulosExcel = false;
    private boolean exportarAtributosExcel = false;

    private Map<String, PatDescuLlamMKRADTO> cacheDescuentos = null;
    private String bodySms;

    private transient List<AdjuntoDTO> adjuntos;

    private Integer optionPaquetesVisible = 0; // 0 Todos, 1 Visibles, 2 No visibles
    private Integer optionServiciosVisible = 0; // 0 Todos, 1 Visibles, 2 No visibles
    private Long[] selectedPaquetes; // Dado que la pantalla al establecer los valores de filter.Fpaquetes los establece como string en
                                     // lugar de long se utiliza una variable intermedia para que opere correctamente

    private boolean mostrarFormulario;

    @Override
    public void init() {
        try {
            filter = new AbonadosCCDTO();
            filter.setTipoServicio(0);
            filter.setCliente(new ClienteCCDTO());
            filter.getCliente().setCatCliente(new CATClienteDTO());
            filter.setTecnologia(new TecnologiaGEDTO());

            limiteResultados = MAX_RESULT;

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BUSCADOR_LIMITE_RESULTADOS);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                try {
                    limiteResultados = Long.parseLong(param.getValor());
                } catch (Exception e) {
                    limiteResultados = MAX_RESULT;
                }
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DESC_TARIF_COMPATIBLE);
            modoDescTarif = param != null && !StringUtils.isBlank(param.getValor()) && "1".equalsIgnoreCase(param.getValor().trim());

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.EXCEL_ABONADO_MOSTRAR_ARTICULOS);
            exportarArticulosExcel = (param != null && !StringUtils.isBlank(param.getValor()));

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.EXCEL_ABONADO_MOSTRAR_ATRIBUTOS);
            exportarAtributosExcel = (param != null && !StringUtils.isBlank(param.getValor()));

            // carga de combos
            cargarServicios();
            cargarPaquetes();
            List<IVArticulosCCDTO> elist = ivArticulosCCBusiness.findAll(null);
            articulos = new ArrayList<>();
            if (elist != null && !elist.isEmpty()) {
                for (IVArticulosCCDTO item : elist) {
                    articulos.add(new SelectItem(item.getId(),
                            (StringUtils.isBlank(item.getTxtModelo())) ? item.getName() : item.getName() + " # " + item.getTxtModelo()));
                }
            }

            agrupaciones = UtilsEnum.instance.parser2SelectItem(agrupacionesMKBusiness.findAll(null));
            ciclos = UtilsEnum.instance.parser2SelectItem(ciclosBIBusiness.findAll(null));
            catclientes = UtilsEnum.instance.parser2SelectItem(catClienteBusiness.findAll(null));
            grpImpresionClientes = UtilsEnum.instance.parser2SelectItem(grpImpresionBusiness.findAll(null));
            tecnologias = UtilsEnum.instance.parser2SelectItem(tecnologiaGEBusiness.findAll(null));
            comerciales = UtilsEnum.instance.parser2SelectItem(comercialMKBusiness.findAll(null));

            planestarifario = new ArrayList<>();
            List<PlanTarifRADTO> listPlanTarif = planTarifRABusiness.findAll(null);
            if (listPlanTarif != null && !listPlanTarif.isEmpty()) {
                for (PlanTarifRADTO dto : listPlanTarif) {
                    planestarifario.add(new SelectItem(dto.getCodPlantarif(), dto.getName()));
                }
            }

            AtributosDTO filtroatr = new AtributosDTO();
            filtroatr.setTipo(1);
            atributos = UtilsEnum.instance.parser2SelectItem(atributosCCBusiness.find(filtroatr));

            initColumns();
            file = null;

            try {
                ffechas = Integer.parseInt(GosSystemEnum.instance.value(GosSystemEnum.DEF_SEARCH_ABONADO));
            } catch (Exception ex) {
                ffechas = 0;
                logger.error(ex.getMessage(), ex);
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

    private Boolean contieneSelectedItem(List<SelectItem> lista, SelectItem item) {
        for (SelectItem itemLoop : lista) {
            if (itemLoop.getValue().equals(item.getValue())) {
                return true;
            }
        }

        return false;
    }

    public void cargarServicios() {
        PaqueteServicioMKDTO paqueteServicio;
        List<PaqueteServicioMKDTO> serviciosDePaquetes;
        SelectItem selectItem;
        boolean addServicio;

        try {
            if (selectedPaquetes == null || selectedPaquetes.length == 0) {
                servicios = UtilsEnum.instance.parser2SelectItem(serviciosMKBusiness.findAll(null));
            } else {
                servicios = new ArrayList<>();

                for (Long paqueteId : selectedPaquetes) {
                    paqueteServicio = new PaqueteServicioMKDTO();

                    paqueteServicio.setPaquete(new PaquetesMKDTO(paqueteId));

                    serviciosDePaquetes = paqueteServicioMKBusiness.find(paqueteServicio);

                    for (PaqueteServicioMKDTO paqueteServicioLoop : serviciosDePaquetes) {
                        switch (optionServiciosVisible) {
                            case 1: // Visibles
                                if (paqueteServicioLoop.getbIndOpcional()) {
                                    addServicio = paqueteServicioLoop.getbIndVisible();
                                } else {
                                    addServicio = true;
                                }
                                break;
                            case 2: // No visibles
                                if (paqueteServicioLoop.getbIndOpcional()) {
                                    addServicio = !paqueteServicioLoop.getbIndVisible();
                                } else {
                                    addServicio = false;
                                }
                                break;
                            default:
                                addServicio = true;
                                break;
                        }

                        if (addServicio) {
                            selectItem = new SelectItem(paqueteServicioLoop.getServicio().getId(), paqueteServicioLoop.getServicio().getName());

                            if (!contieneSelectedItem(servicios, selectItem)) {
                                servicios.add(selectItem);
                            }
                        }
                    }
                }

                // Ordenamos
                if (servicios != null && !servicios.isEmpty()) {
                    Collections.sort(servicios, new Comparator<SelectItem>() {

                        @Override
                        public int compare(SelectItem o1, SelectItem o2) {
                            if (o1 == o2) {
                                return 0;
                            } else {
                                if (o1 != null && o1.getLabel() != null) {
                                    if (o2 != null && o2.getLabel() != null) {
                                        return o1.getLabel().compareTo(o2.getLabel());
                                    } else {
                                        return -1;
                                    }
                                } else {
                                    return 1;
                                }
                            }

                        }

                    });
                }
            }

            filter.setFservicios(new ArrayList<>());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void seleccionarNingunServicios() {
        filter.setFservicios(new ArrayList<>());
    }

    public void seleccionarTodosServicios() {
        filter.setFservicios(new ArrayList<>());

        for (SelectItem servicio : servicios) {
            filter.getFservicios().add(Long.parseLong(servicio.getValue().toString()));
        }
    }

    public void seleccionarNingunPaquetes() {
        selectedPaquetes = null;

        cargarServicios();

        optionServiciosVisible = 0;
    }

    public void seleccionarTodosPaquetes() {
        if (!paquetes.isEmpty()) {
            selectedPaquetes = new Long[paquetes.size()];

            for (int loop = 0; loop < paquetes.size(); loop++) {
                selectedPaquetes[loop] = Long.parseLong(paquetes.get(loop).getValue().toString());
            }

            cargarServicios();
        }
    }

    public void cargarPaquetes() {
        try {
            PaquetesMKDTO paquete = new PaquetesMKDTO();

            switch (optionPaquetesVisible) {
                case 1: // Visibles
                    paquete.setbMostrar(true);
                    paquetes = UtilsEnum.instance.parser2SelectItem(paquetesMKBusiness.find(paquete));
                    break;

                case 2: // No visibles
                    paquete.setbMostrar(false);
                    paquetes = UtilsEnum.instance.parser2SelectItem(paquetesMKBusiness.find(paquete));
                    break;

                default:
                    paquetes = UtilsEnum.instance.parser2SelectItem(paquetesMKBusiness.findAll(null));
                    break;
            }

            // Ordenamos
            if (paquetes != null && !paquetes.isEmpty()) {
                Collections.sort(paquetes, new Comparator<SelectItem>() {

                    @Override
                    public int compare(SelectItem o1, SelectItem o2) {
                        if (o1 == o2) {
                            return 0;
                        } else {
                            if (o1 != null && o1.getLabel() != null) {
                                if (o2 != null && o2.getLabel() != null) {
                                    return o1.getLabel().compareTo(o2.getLabel());
                                } else {
                                    return -1;
                                }
                            } else {
                                return 1;
                            }
                        }

                    }

                });
            }

            selectedPaquetes = null;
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
        columns = new ArrayList<>();
        String cookie = JSFUtils.instance.getCookie(ABONADO_COOKIE);

        CallBackAction cbAction = new CallBackAction() {
            @Override
            public void action() {
                List<CheckBoxPopup.Item> items = checkBoxPopup.obtenerElmentosSeleccionados();
                if (items != null && !items.isEmpty()) {
                    columns = new ArrayList<>();
                    for (CheckBoxPopup.Item item : items) {
                        addColumns(item.getName(), item.getLabel());
                    }
                }
            }
        };

        List<CheckBoxPopup.Item> listCheckBoxItem = new ArrayList<>();

        listCheckBoxItem.add(new CheckBoxPopup.Item(FIELD_ALIAS,
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_SEARCH_LIST_FIELD + FIELD_ALIAS)));
        listCheckBoxItem.add(new CheckBoxPopup.Item(FIELD_NOMBRE_CLIENTE,
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_SEARCH_LIST_FIELD + FIELD_NOMBRE_CLIENTE)));
        listCheckBoxItem.add(new CheckBoxPopup.Item(FIELD_DIRECCION,
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_SEARCH_LIST_FIELD + FIELD_DIRECCION)));
        listCheckBoxItem.add(new CheckBoxPopup.Item(FIELD_FEC_ALTA,
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_SEARCH_LIST_FIELD + FIELD_FEC_ALTA)));
        listCheckBoxItem.add(new CheckBoxPopup.Item(FIELD_FEC_BAJA,
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_SEARCH_LIST_FIELD + FIELD_FEC_BAJA)));
        listCheckBoxItem.add(new CheckBoxPopup.Item(FIELD_FEC_INSTALACION,
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_SEARCH_LIST_FIELD + FIELD_FEC_INSTALACION)));
        listCheckBoxItem.add(new CheckBoxPopup.Item(FIELD_PAQUETE,
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_SEARCH_LIST_FIELD + FIELD_PAQUETE)));
        listCheckBoxItem.add(new CheckBoxPopup.Item(FIELD_AGRUPACION_DESCUENTO,
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_SEARCH_LIST_FIELD + FIELD_AGRUPACION_DESCUENTO)));
        listCheckBoxItem.add(new CheckBoxPopup.Item(FIELD_PLAN_TARIFARIO,
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_SEARCH_LIST_FIELD + FIELD_PLAN_TARIFARIO)));
        listCheckBoxItem.add(new CheckBoxPopup.Item(FIELD_DESCUENTO_TARIFARIO,
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_SEARCH_LIST_FIELD + FIELD_DESCUENTO_TARIFARIO)));
        listCheckBoxItem.add(new CheckBoxPopup.Item(FIELD_CICLO,
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_SEARCH_LIST_FIELD + FIELD_CICLO)));
        listCheckBoxItem.add(new CheckBoxPopup.Item(FIELD_OBSERVACIONES,
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_SEARCH_LIST_FIELD + FIELD_OBSERVACIONES)));
        listCheckBoxItem.add(new CheckBoxPopup.Item(FIELD_LOCALIDAD,
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_SEARCH_LIST_FIELD + FIELD_LOCALIDAD)));
        listCheckBoxItem.add(new CheckBoxPopup.Item(FIELD_MAIL,
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_SEARCH_LIST_FIELD + FIELD_MAIL)));

        checkBoxPopup.init(listCheckBoxItem, cbAction, AbonadoBuscadorCCDTO.class, ABONADO_COOKIE);

        if (!StringUtils.isBlank(cookie)) {
            for (String fieldName : cookie.split(" ")) {
                try {
                    if (AbonadoBuscadorCCDTO.class.getDeclaredField(fieldName) != null) {
                        addColumns(fieldName,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_SEARCH_LIST_FIELD + fieldName));
                        checkBoxPopup.markItem(fieldName);
                    }
                } catch (SecurityException | NoSuchFieldException e) {
                    // No hacemos nada
                }
            }
        } else {
            int numMaxFieldShow = 0;

            for (Field field : AbonadoBuscadorCCDTO.class.getDeclaredFields()) {
                if (!field.getName().equalsIgnoreCase(FIELD_SERIAL_VERSION_UID) && !field.getName().equalsIgnoreCase(FIELD_IDENTIFICADOR)) {
                    addColumns(field.getName(),
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_SEARCH_LIST_FIELD + field.getName()));

                    checkBoxPopup.markItem(field.getName());

                    if (numMaxFieldShow > 3) {
                        break;
                    }

                    numMaxFieldShow++;
                }
            }
        }
    }

    private boolean showDescTarif() {
        String cookie = JSFUtils.instance.getCookie(ABONADO_COOKIE);

        if (!StringUtils.isBlank(cookie)) {
            return StringUtils.contains(cookie, FIELD_DESCUENTO_TARIFARIO);
        }
        return false;
    }

    private void addColumns(String name, String label) {
        if (StringUtils.equalsIgnoreCase(FIELD_DIRECCION, name)) {
            columns.add(new ColumnModel(label, name, "300"));
        } else if (StringUtils.equalsIgnoreCase(FIELD_FEC_ALTA, name)) {
            columns.add(new ColumnModel(label, name, "80"));
        } else if (StringUtils.equalsIgnoreCase(FIELD_FEC_BAJA, name)) {
            columns.add(new ColumnModel(label, name, "80"));
        } else if (StringUtils.equalsIgnoreCase(FIELD_FEC_INSTALACION, name)) {
            columns.add(new ColumnModel(label, name, "80"));
        } else {
            columns.add(new ColumnModel(label, name, ""));
        }
    }

    public void handlePlanesTarifario() {
        try {
            descTarif = null;
            if (filter.getPlanTarifario() != null && !StringUtils.isBlank(filter.getPlanTarifario().getCodPlantarif())) {
                filter.setDescuentoTarifario(new PatDescuLlamMKRADTO(null, ""));
                PatDescuLlamMKRADTO fil = new PatDescuLlamMKRADTO();
                fil.setPlanTarifario(filter.getPlanTarifario());
                descTarif = UtilsEnum.instance.parser2SelectItem(patDescuLlamMKRABusiness.find(fil));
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

    public void handleFileUpload(FileUploadEvent event) {

        if (event.getFile() != null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Succesful", event.getFile().getFileName() + " is uploaded."));

            if (adjuntos == null) {
                adjuntos = new ArrayList<>();
            }
            adjuntos.add(new AdjuntoDTO(event.getFile().getFileName(), event.getFile().getContent()));
        }
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void search(ActionEvent event) {
        List<AbonadosCCDTO> elist = null;

        size = 0;
        list = null;
        filterInterno = null;
        try {
            if (validar()) {
                // Añadir al filtro de texto %% en los like

                inicializarFiltros();
                filterInterno.setLimiteQuery(limiteResultados);

                elist = abonadosCCBusiness.findFineGranular(filterInterno, showDescTarif());

                if (elist != null && !elist.isEmpty()) {
                    list = new ArrayList<>();

                    for (AbonadosCCDTO ele : elist) {
                        list.add(AbonadoBuscadorCCDTO.toObject(ele));
                    }

                    size = list.size();
                } else {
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
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void generarExcel(ActionEvent event) {
        List<AbonadosCCDTO> elist = null;

        try {
            if (filterInterno != null && list != null && !list.isEmpty()) {

                LogCCDTO log = new LogCCDTO();
                log.setCodAbonado(null);
                log.setCodCliente(null);
                log.setDescription("Exportada búsqueda");
                log.setTxtOperacion(LogCCBusiness.OPERACION.EXPORTAR.name());
                log.setClase(SearchAbonadoBean.class);
                logCCBusiness.create(log);

                filterInterno.setLimiteQuery(65000l);
                elist = abonadosCCBusiness.findFineGranular(filterInterno, true);

                if (elist != null && !elist.isEmpty()) {

                    if (modoDescTarif && (cacheDescuentos == null || cacheDescuentos.isEmpty())) {
                        cacheDescuentos = new HashMap<>();
                        List<PatDescuLlamMKRADTO> clist = patDescuLlamMKRABusiness.findAll(null);
                        if (clist != null && !clist.isEmpty()) {
                            for (PatDescuLlamMKRADTO item : clist) {
                                cacheDescuentos.put(item.getPlanTarifario().getCodPlantarif() + String.valueOf(item.getId()), item);
                            }
                        }
                    }

                    if (exportarArticulosExcel || modoDescTarif || exportarAtributosExcel) {
                        PatDescuLlamMKRADTO desc = null;
                        for (AbonadosCCDTO item : elist) {
                            if (modoDescTarif) {
                                if (item.getPlanTarifario() != null && !StringUtils.isBlank(item.getPlanTarifario().getCodPlantarif())
                                        && item.getDescuentoTarifario() != null && item.getDescuentoTarifario().getId() != null) {
                                    desc = cacheDescuentos
                                            .get(item.getPlanTarifario().getCodPlantarif() + String.valueOf(item.getDescuentoTarifario().getId()));
                                    if (desc != null && !StringUtils.isBlank(desc.getName()))
                                        item.getDescuentoTarifario().setName(desc.getName());
                                }
                            }
                            if (exportarArticulosExcel) {
                                item.setArticulos(abonadoArticuloCCBusiness.find(new AbonadoArticuloCCDTO(item.getId(), null, null)));
                            }
                            if (exportarAtributosExcel) {
                                item.setAtributos(abonadoAtributoCCBusiness.obtenerAtributosAbonado(new AbonadoAtributoCCDTO(item)));
                            }
                        }
                    }

                    RequestBuscadorAbonado req = new RequestBuscadorAbonado();
                    req.setTipo(TipoParser.BUSCADOR_ABONADOS);
                    req.setList(elist);
                    req.setImprimirArticulos(exportarArticulosExcel);
                    req.setImprimirAtributos(exportarAtributosExcel);
                    req.setNameFile(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.EXCEL_FILENAME_ABONADO)
                            + new SimpleDateFormat("yyyyMMdd").format(new Date()));
                    file = excelFacade.exportarExcel(req);
                } else {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SEARCH_EMPTY)));
                }
            }
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (BusinessException | ExcelException e) {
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
                filtro.setName("%" + query + "%");
            }
            results = localidadGEBusiness.obtenerCombo(filtro);
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
        }

        return results;
    }

    private void inicializarFiltros() {
        filter.setFpaquetes(Arrays.asList(selectedPaquetes));

        filterInterno = new AbonadosCCDTO();

        if (filter.getPlanTarifario() == null || StringUtils.isBlank(filter.getPlanTarifario().getCodPlantarif())) {
            filter.setDescuentoTarifario(new PatDescuLlamMKRADTO(null, ""));
        }

        try {
            BeanUtils.copyProperties(filterInterno, filter);
        } catch (Exception e) {
            filterInterno = filter;
        }
        filterInterno.setModoDescuentoTarifario(this.modoDescTarif);

        switch (filterInterno.getFiltroFechaAltaBaja().intValue()) {
            case 1:// alta
                filterInterno.setFecBaja(null);
                break;
            case 2:// baja
                filterInterno.setFecAlta(null);
                break;
            default:
                filterInterno.setFecBaja(null);
                filterInterno.setFecAlta(null);
                filterInterno.setFecHasta(null);
        }

        if (filterInterno.getFservicios() != null && !filterInterno.getFservicios().isEmpty()) {
            switch (filterInterno.getFiltroFechaServicio().intValue()) {
                case 1:// alta
                    filterInterno.setFecBajaServicio(null);
                    break;
                case 2:// baja
                    filterInterno.setFecAltaServicio(null);
                    break;
                default:
                    filterInterno.setFecBajaServicio(null);
                    filterInterno.setFecAltaServicio(null);
                    filterInterno.setFecHastaServicio(null);
            }
        } else {
            filterInterno.setFecBajaServicio(null);
            filterInterno.setFecAltaServicio(null);
            filterInterno.setFecHastaServicio(null);
        }

        if (filterInterno.getFiltroFechaArticulo() == null || filterInterno.getFiltroFechaArticulo().intValue() == 0) {
            filterInterno.setFecInstalacionArticuloDesde(null);
            filterInterno.setFecInstalacionArticuloHasta(null);
        }

        filterInterno.setTxtTerminal(
                UtilsEnum.instance.comodinUnico(!StringUtils.isBlank(filter.getTxtTerminal()) ? "%" + filter.getTxtTerminal() + "%" : null));
        filterInterno
                .setTxtAlias(UtilsEnum.instance.comodinUnico(!StringUtils.isBlank(filter.getTxtAlias()) ? "%" + filter.getTxtAlias() + "%" : null));
        filterInterno.setCalle(UtilsEnum.instance.comodinUnico(!StringUtils.isBlank(filter.getCalle()) ? "%" + filter.getCalle() + "%" : null));
        filterInterno.setPostal(UtilsEnum.instance.comodinUnico(!StringUtils.isBlank(filter.getPostal()) ? "%" + filter.getPostal() + "%" : null));
        filterInterno.setTxtObservaciones(UtilsEnum.instance.comodinUnico(
                !StringUtils.isBlank(filter.getTxtObservaciones()) ? "%" + filter.getTxtObservaciones().trim().replace(" ", "%") + "%" : null));
        filterInterno.setNserie(UtilsEnum.instance.comodinUnico(!StringUtils.isBlank(filter.getNserie()) ? "%" + filter.getNserie() + "%" : null));
        filterInterno.setNreferencia(
                UtilsEnum.instance.comodinUnico(!StringUtils.isBlank(filter.getNreferencia()) ? "%" + filter.getNreferencia() + "%" : null));

        filterInterno.setTxtAtributo(
                UtilsEnum.instance.comodinUnico(!StringUtils.isBlank(filter.getTxtAtributo()) ? "%" + filter.getTxtAtributo() + "%" : null));

        if (localidad != null && localidad.getId() != null) {
            filterInterno.setCodLocalidad(localidad.getId());
        } else {
            filterInterno.setCodLocalidad(null);
        }

        filterInterno.setCalle(UtilsEnum.instance.comodinUnico(
                !StringUtils.isBlank(filter.getCalle()) ? "%" + StringUtils.replace(StringUtils.trim(filter.getCalle()), " ", "%") + "%" : null));
    }

    /**
     * Valida los datos antes de enviarlos
     */
    private boolean validar() {
        boolean valid = true;

        valid = validarFechasAbonados(valid);
        valid = validarFechasServicios(valid);
        valid = validarFechasArticulos(valid);
        return valid;
    }

    private boolean validarFechasArticulos(boolean valid) {
        // validar por fecha instalación artículo
        if (filter.getFiltroFechaArticulo() != null && (filter.getFiltroFechaArticulo() == 1 || filter.getFiltroFechaArticulo() == 2)) {
            // instalacion
            if (filter.getFecInstalacionArticuloDesde() == null && filter.getFecInstalacionArticuloHasta() != null
                    || filter.getFecInstalacionArticuloDesde() != null && filter.getFecInstalacionArticuloHasta() == null) {
                valid = false;

                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SEARCH_ABONADO_ARTICULOS_FINSTALACION)));
            }

            if (filter.getFecInstalacionArticuloDesde() != null && filter.getFecInstalacionArticuloHasta() != null
                    && filter.getFecInstalacionArticuloDesde().after(filter.getFecInstalacionArticuloHasta())) {
                valid = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SEARCH_ABONADO_FINIFIN)));
            }
        }
        return valid;
    }

    private boolean validarFechasAbonados(boolean valid) {
        if (filter.getFiltroFechaAltaBaja() == 1) {
            if (filter.getFecAlta() == null && filter.getFecHasta() != null || filter.getFecAlta() != null && filter.getFecHasta() == null) {
                valid = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SEARCH_ABONADO_FALTA)));
            }

            if (filter.getFecAlta() != null && filter.getFecHasta() != null && filter.getFecAlta().after(filter.getFecHasta())) {
                valid = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SEARCH_ABONADO_FINIFIN)));
            }
        } else if (filter.getFiltroFechaAltaBaja() == 2) {

            if (filter.getFecBaja() == null && filter.getFecHasta() != null || filter.getFecBaja() != null && filter.getFecHasta() == null) {
                valid = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SEARCH_ABONADO_FBAJA)));
            }

            if (filter.getFecBaja() != null && filter.getFecHasta() != null && filter.getFecBaja().after(filter.getFecHasta())) {
                valid = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SEARCH_ABONADO_FINIFIN)));
            }
        }

        // validar por fec install
        if (filter.getFiltroFechaInstall() != null && filter.getFiltroFechaInstall().intValue() == 2) {
            if (filter.getFecInstalacion() == null && filter.getFecHastaInstalacion() != null
                    || filter.getFecInstalacion() != null && filter.getFecHastaInstalacion() == null) {
                valid = false;

                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SEARCH_ABONADO_FINSTALACION)));
            }

            if (filter.getFecInstalacion() != null && filter.getFecHastaInstalacion() != null
                    && filter.getFecInstalacion().after(filter.getFecHastaInstalacion())) {
                valid = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SEARCH_ABONADO_FINIFIN)));
            }
        }
        return valid;
    }

    private boolean validarFechasServicios(boolean valid) {
        if (filter.getFiltroFechaServicio() != null) {
            if (filter.getFiltroFechaServicio().intValue() == 1) {
                if (filter.getFecAltaServicio() == null && filter.getFecHastaServicio() != null
                        || filter.getFecAltaServicio() != null && filter.getFecHastaServicio() == null) {
                    valid = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SEARCH_ABONADO_FALTA_SERV)));
                }

                if (filter.getFecAltaServicio() != null && filter.getFecHastaServicio() != null
                        && filter.getFecAltaServicio().after(filter.getFecHastaServicio())) {
                    valid = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SEARCH_ABONADO_FINIFIN_SERV)));
                }
            } else if (filter.getFiltroFechaServicio().intValue() == 2) {

                if (filter.getFecBajaServicio() == null && filter.getFecHastaServicio() != null
                        || filter.getFecBajaServicio() != null && filter.getFecHastaServicio() == null) {
                    valid = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SEARCH_ABONADO_FBAJA_SERV)));
                }

                if (filter.getFecBajaServicio() != null && filter.getFecHastaServicio() != null
                        && filter.getFecBajaServicio().after(filter.getFecHastaServicio())) {
                    valid = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SEARCH_ABONADO_FINIFIN_SERV)));
                }
            }
        }
        return valid;
    }

    public String accion() {
        String outcome;
        if (selected != null) {
            outcome = StaticRed.SERVICIOS_CLIENTE + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + selected.getCodCliente() + "&amp;" + AttributeEnum.COD_ABONADO.name().toLowerCase() + "=" + selected.getIdentificador();
        } else {
            outcome = null;
        }
        return outcome;
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void abrirSeleccionColumnas(ActionEvent event) {
        this.checkBoxPopup.setVisible(true);
    }

    public void preparaAccion(ActionEvent evt) {
        selected = (AbonadoBuscadorCCDTO) evt.getComponent().getAttributes().get("ele");
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void lanzarEnvioMasivo(ActionEvent event) {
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
                log.setClase(SearchAbonadoBean.class);
                logCCBusiness.create(log);

                ProcesoEnvioCorreoBusqueda proceso = new ProcesoEnvioCorreoBusqueda(subjectMail, bodyMail, null, this.filterInterno, mailNotificacion,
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

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void lanzarEnvioMasivoSMS(ActionEvent event) {
        boolean ok = true;

        try {
            if (StringUtils.isBlank(bodySms)) {
                ok = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROCESO_ENVIO_MAIL_CLIENTE_BUSCADOR_VALIDAR_MENSAJE)));
            }

            if (!StringUtils.isBlank(mailNotificacionSMS) && !EmailValidator.getInstance().isValid(StringUtils.trim(mailNotificacionSMS))) {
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
                log.setClase(SearchAbonadoBean.class);
                logCCBusiness.create(log);

                ProcesoEnvioSMSBusqueda proceso = new ProcesoEnvioSMSBusqueda(bodySms, null, this.filterInterno, mailNotificacionSMS,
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

    public void handleMostrarFormulario() {
        mostrarFormulario = true;
    }

    public void handleOcultarFormulario() {
        mostrarFormulario = false;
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
     * @return the abonadosCCBusiness
     */
    public IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    /**
     * @param abonadosCCBusiness
     *            the abonadosCCBusiness to set
     */
    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    /**
     * @return the list
     */
    public List<AbonadoBuscadorCCDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<AbonadoBuscadorCCDTO> list) {
        this.list = list;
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
     * @return the selected
     */
    public AbonadoBuscadorCCDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(AbonadoBuscadorCCDTO selected) {
        this.selected = selected;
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
     * @return the filter
     */
    public AbonadosCCDTO getFilter() {
        return filter;
    }

    /**
     * @param filter
     *            the filter to set
     */
    public void setFilter(AbonadosCCDTO filter) {
        this.filter = filter;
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
     * @return the servicios
     */
    public List<SelectItem> getServicios() {
        return servicios;
    }

    /**
     * @param servicios
     *            the servicios to set
     */
    public void setServicios(List<SelectItem> servicios) {
        this.servicios = servicios;
    }

    /**
     * @return the paquetes
     */
    public List<SelectItem> getPaquetes() {
        return paquetes;
    }

    /**
     * @param paquetes
     *            the paquetes to set
     */
    public void setPaquetes(List<SelectItem> paquetes) {
        this.paquetes = paquetes;
    }

    /**
     * @return the articulos
     */
    public List<SelectItem> getArticulos() {
        return articulos;
    }

    /**
     * @param articulos
     *            the articulos to set
     */
    public void setArticulos(List<SelectItem> articulos) {
        this.articulos = articulos;
    }

    /**
     * @return the agrupaciones
     */
    public List<SelectItem> getAgrupaciones() {
        return agrupaciones;
    }

    /**
     * @param agrupaciones
     *            the agrupaciones to set
     */
    public void setAgrupaciones(List<SelectItem> agrupaciones) {
        this.agrupaciones = agrupaciones;
    }

    /**
     * @return the planestarifario
     */
    public List<SelectItem> getPlanestarifario() {
        return planestarifario;
    }

    /**
     * @param planestarifario
     *            the planestarifario to set
     */
    public void setPlanestarifario(List<SelectItem> planestarifario) {
        this.planestarifario = planestarifario;
    }

    /**
     * @return the descTarif
     */
    public List<SelectItem> getDescTarif() {
        return descTarif;
    }

    /**
     * @param descTarif
     *            the descTarif to set
     */
    public void setDescTarif(List<SelectItem> descTarif) {
        this.descTarif = descTarif;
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
     * @return the serviciosMKBusiness
     */
    public IServiciosMKBusiness getServiciosMKBusiness() {
        return serviciosMKBusiness;
    }

    /**
     * @param serviciosMKBusiness
     *            the serviciosMKBusiness to set
     */
    public void setServiciosMKBusiness(IServiciosMKBusiness serviciosMKBusiness) {
        this.serviciosMKBusiness = serviciosMKBusiness;
    }

    /**
     * @return the paquetesMKBusiness
     */
    public IPaquetesMKBusiness getPaquetesMKBusiness() {
        return paquetesMKBusiness;
    }

    /**
     * @param paquetesMKBusiness
     *            the paquetesMKBusiness to set
     */
    public void setPaquetesMKBusiness(IPaquetesMKBusiness paquetesMKBusiness) {
        this.paquetesMKBusiness = paquetesMKBusiness;
    }

    /**
     * @return the ivArticulosCCBusiness
     */
    public IIVArticulosCCBusiness getIvArticulosCCBusiness() {
        return ivArticulosCCBusiness;
    }

    /**
     * @param ivArticulosCCBusiness
     *            the ivArticulosCCBusiness to set
     */
    public void setIvArticulosCCBusiness(IIVArticulosCCBusiness ivArticulosCCBusiness) {
        this.ivArticulosCCBusiness = ivArticulosCCBusiness;
    }

    /**
     * @return the agrupacionesMKBusiness
     */
    public IAgrupacionesMKBusiness getAgrupacionesMKBusiness() {
        return agrupacionesMKBusiness;
    }

    /**
     * @param agrupacionesMKBusiness
     *            the agrupacionesMKBusiness to set
     */
    public void setAgrupacionesMKBusiness(IAgrupacionesMKBusiness agrupacionesMKBusiness) {
        this.agrupacionesMKBusiness = agrupacionesMKBusiness;
    }

    /**
     * @return the planTarifRABusiness
     */
    public IPlanTarifRABusiness getPlanTarifRABusiness() {
        return planTarifRABusiness;
    }

    /**
     * @param planTarifRABusiness
     *            the planTarifRABusiness to set
     */
    public void setPlanTarifRABusiness(IPlanTarifRABusiness planTarifRABusiness) {
        this.planTarifRABusiness = planTarifRABusiness;
    }

    /**
     * @return the patDescuLlamMKRABusiness
     */
    public IPatDescuLlamMKRABusiness getPatDescuLlamMKRABusiness() {
        return patDescuLlamMKRABusiness;
    }

    /**
     * @param patDescuLlamMKRABusiness
     *            the patDescuLlamMKRABusiness to set
     */
    public void setPatDescuLlamMKRABusiness(IPatDescuLlamMKRABusiness patDescuLlamMKRABusiness) {
        this.patDescuLlamMKRABusiness = patDescuLlamMKRABusiness;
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
     * @return the catclientes
     */
    public List<SelectItem> getCatclientes() {
        return catclientes;
    }

    /**
     * @param catclientes
     *            the catclientes to set
     */
    public void setCatclientes(List<SelectItem> catclientes) {
        this.catclientes = catclientes;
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
     * @return the abonadoArticuloCCBusiness
     */
    public final IAbonadoArticuloCCBusiness getAbonadoArticuloCCBusiness() {
        return abonadoArticuloCCBusiness;
    }

    /**
     * @param abonadoArticuloCCBusiness
     *            the abonadoArticuloCCBusiness to set
     */
    public final void setAbonadoArticuloCCBusiness(IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness) {
        this.abonadoArticuloCCBusiness = abonadoArticuloCCBusiness;
    }

    /**
     * @return the abonadoAtributoCCBusiness
     */
    public final IAbonadoAtributoCCBusiness getAbonadoAtributoCCBusiness() {
        return abonadoAtributoCCBusiness;
    }

    /**
     * @param abonadoAtributoCCBusiness
     *            the abonadoAtributoCCBusiness to set
     */
    public final void setAbonadoAtributoCCBusiness(IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness) {
        this.abonadoAtributoCCBusiness = abonadoAtributoCCBusiness;
    }

    public String getBodySms() {
        return bodySms;
    }

    public void setBodySms(String bodySms) {
        this.bodySms = bodySms;
    }

    public final IGRPImpresionBusiness getGrpImpresionBusiness() {
        return grpImpresionBusiness;
    }

    public final List<SelectItem> getGrpImpresionClientes() {
        return grpImpresionClientes;
    }

    public final void setGrpImpresionBusiness(IGRPImpresionBusiness grpImpresionBusiness) {
        this.grpImpresionBusiness = grpImpresionBusiness;
    }

    public final void setGrpImpresionClientes(List<SelectItem> grpImpresionClientes) {
        this.grpImpresionClientes = grpImpresionClientes;
    }

    public List<AdjuntoDTO> getAdjuntos() {
        return adjuntos;
    }

    public void setAdjuntos(List<AdjuntoDTO> adjuntos) {
        this.adjuntos = adjuntos;
    }

    public ITecnologiaGEBusiness getTecnologiaGEBusiness() {
        return tecnologiaGEBusiness;
    }

    public void setTecnologiaGEBusiness(ITecnologiaGEBusiness tecnologiaGEBusiness) {
        this.tecnologiaGEBusiness = tecnologiaGEBusiness;
    }

    public List<SelectItem> getTecnologias() {
        return tecnologias;
    }

    public void setTecnologias(List<SelectItem> tecnologias) {
        this.tecnologias = tecnologias;
    }

    public String getMailNotificacionSMS() {
        return mailNotificacionSMS;
    }

    public void setMailNotificacionSMS(String mailNotificacionSMS) {
        this.mailNotificacionSMS = mailNotificacionSMS;
    }

    public ILogCCBusiness getLogCCBusiness() {
        return logCCBusiness;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public Integer getOptionPaquetesVisible() {
        return optionPaquetesVisible;
    }

    public void setOptionPaquetesVisible(Integer optionPaquetesVisible) {
        this.optionPaquetesVisible = optionPaquetesVisible;
    }

    public Integer getOptionServiciosVisible() {
        return optionServiciosVisible;
    }

    public void setOptionServiciosVisible(Integer optionServiciosVisible) {
        if (optionServiciosVisible == null) {
            this.optionServiciosVisible = 0;
        } else {
            this.optionServiciosVisible = optionServiciosVisible;
        }
    }

    public IPaqueteServicioMKBusiness getPaqueteServicioMKBusiness() {
        return paqueteServicioMKBusiness;
    }

    public void setPaqueteServicioMKBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
    }

    public Long[] getSelectedPaquetes() {
        return selectedPaquetes;
    }

    public void setSelectedPaquetes(Long[] selectedPaquetes) {
        this.selectedPaquetes = selectedPaquetes;
    }

    public IComercialMKBusiness getComercialMKBusiness() {
        return comercialMKBusiness;
    }

    public void setComercialMKBusiness(IComercialMKBusiness comercialMKBusiness) {
        this.comercialMKBusiness = comercialMKBusiness;
    }

    public List<SelectItem> getComerciales() {
        return comerciales;
    }

    public void setComerciales(List<SelectItem> comerciales) {
        this.comerciales = comerciales;
    }

    public boolean isMostrarFormulario() {
        return mostrarFormulario;
    }

    public void setMostrarFormulario(boolean mostrarFormulario) {
        this.mostrarFormulario = mostrarFormulario;
    }
}
