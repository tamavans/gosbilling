/**
 * 
 */
package es.gossan.gosbilling.almacen.cc.bean;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.SelectEvent;
import org.primefaces.model.StreamedContent;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.exception.NotYetImplemented;
import es.gossan.core.jsf.file.GosStreamedContent;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFOutCome;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.almacen.cc.business.IIVAlmacenCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVArticulosCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVOrdenListaCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVOrdenesCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVProveedorCCBusiness;
import es.gossan.gosbilling.almacen.cc.converter.ArticuloNameConverter;
import es.gossan.gosbilling.almacen.cc.dto.IVAlmacenCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVOrdenListaCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVOrdenesCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVProveedorCCDTO;
import es.gossan.gosbilling.param.re.business.IInformesREBusiness;
import es.gossan.gosbilling.param.re.dto.InformesREDTO;
import es.gossan.gosbilling.param.re.reporting.business.IReportingBusiness;
import es.gossan.gosbilling.param.re.reporting.dto.FieldItemDTO;
import es.gossan.gosbilling.param.re.reporting.dto.ReportingDTO;
import es.gossan.gosbilling.param.re.reporting.parser.ReportingException;
import es.gossan.gosbilling.param.re.reporting.parser.ReportingParserFacade;
import es.gossan.gosbilling.param.re.reporting.parser.TipoReportingEnum;
import es.gossan.gosbilling.param.sp.business.IEstadosSPBusiness;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;
import jakarta.faces.application.ConfigurableNavigationHandler;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

/**
 * @author jmsanchezmartagon
 * 
 *         Este bean gestiona 3 pantallas, alta, modificación y busqueda. La pantalla de búsqueda se divide en tres modos: normal, por proveedor, por
 *         almacen ; en función de los parámetros recibidos
 * 
 */
public class ManagerIVOrdenesCCBean extends CRUDBean<IVOrdenesCCDTO, IIVOrdenesCCBusiness> implements ListenerArticulosSearch {

    private static final String ELEMENTO_EN_EDICION = "itemEditOrdList";
    private static final String VIEW_EDIT = "/user/almacen/cu-cc-vi-ordenes.xhtml";
    private static final long ESTADO_INICIAL = 1l;
    /**
     * serial uid
     */
    private static final long serialVersionUID = -1962681489372976531L;
    /**
     * log4classs
     */
    public static final Logger logger = Logger.getLogger(ManagerIVOrdenesCCBean.class);

    /**
     * Negocio acceso a los tipos de conceptos.
     */
    private IIVAlmacenCCBusiness ivAlmacenCCBusiness;
    private IIVProveedorCCBusiness ivProveedorCCBusiness;
    private IEstadosSPBusiness estadosSPBusiness;
    private IVArticulosSearchComponent articulosSearch;
    private IIVOrdenListaCCBusiness ivOrdenListaCCBusiness;
    private ControlStockAtributosBean controlStockAtributosBean;
    private IInformesREBusiness informesREBusiness;
    private IReportingBusiness reportingBusiness;
    private IIVArticulosCCBusiness ivArticulosCCBusiness;

    private IVOrdenListaCCDTO edicion;
    private List<SelectItem> ccIVProveedor;
    private List<SelectItem> ccIVAlmacen;
    private List<SelectItem> spEstados;
    private List<SelectItem> articulos;

    // true crea, false modifica.
    private boolean mode;
    private Integer tipoOrden;
    private int filtroOrigen;
    private IVOrdenListaCCDTO delrow;

    private StreamedContent fileImpresion;

    private String activeIndex = "0";

    private Boolean provalm; // filtro para el buscador, si es true indica una busqueda por el proveedor y si es false indica busqueda por almacen

    private long seq = 0l;

    // Gestiona a donde puede volver ---> almacen = 1, proveedor = 2, ordenes = 3
    private int back = 3;

    @Override
    public void init() {
        Long idOrden = null;
        seq = 0l;

        // inicializar
        clean();

        // comprobamos si es la vista de edición.
        if (VIEW_EDIT.equalsIgnoreCase(FacesContext.getCurrentInstance().getViewRoot().getViewId())) {
            try {
                String sid = JSFUtils.instance.getParameter(AttributeEnum.ELEMENT.name().toLowerCase());
                idOrden = (StringUtils.isBlank(sid)) ? null : Long.parseLong(sid);
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }

            if (idOrden != null) {
                mode = false;
                try {
                    setDto(getBusiness().findById(new IVOrdenesCCDTO(idOrden, null)));
                    seq = nextSeq();
                    articulosSearch.addListener(this);
                    tipoOrden = getDto().getIndOrden();
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                }
            } else {
                mode = true;
                try {
                    String sid = JSFUtils.instance.getParameter(AttributeEnum.TIPO_ORDEN_ALMACEN.name().toLowerCase());
                    tipoOrden = (StringUtils.isBlank(sid)) ? null : Integer.parseInt(sid);
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }
                if (tipoOrden != null) {
                    inicializarAltaOrden();
                }
            }
        } else {
            // modo buscar
            Long idAlm = null;
            Long idprov = null;

            // Xdefecto buscamos por proveedor
            provalm = Boolean.TRUE;

            setList(new ArrayList<IVOrdenesCCDTO>());
            try {
                String sid = JSFUtils.instance.getParameter(AttributeEnum.PROV_ELEMENT.name().toLowerCase());
                idprov = (StringUtils.isBlank(sid)) ? null : Long.parseLong(sid);
                sid = JSFUtils.instance.getParameter(AttributeEnum.ALM_ELEMENT.name().toLowerCase());
                idAlm = (StringUtils.isBlank(sid)) ? null : Long.parseLong(sid);
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
                idAlm = null;
                idprov = null;
            }

            try {
                List<IVArticulosCCDTO> elist = ivArticulosCCBusiness.findAll(null);
                if (elist != null && !elist.isEmpty()) {
                    articulos = new ArrayList<SelectItem>();
                    ArticuloNameConverter anc = new ArticuloNameConverter();
                    for (IVArticulosCCDTO a : elist) {
                        articulos.add(new SelectItem(a.getId(), anc.getAsString(null, null, a)));
                    }
                }
                elist = null;
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }

            // Busqueda por proveedor
            if (idprov != null) {
                tipoOrden = TipoOrdenesEnum.PROVEEDOR_ALMACEN.getValue();
                getCriteria().setCodOrigen(idprov);
                getCriteria().setIndOrden(tipoOrden);
            }

            // Busqueda por almacen
            if (idAlm != null) {
                // buscamos por almacen
                provalm = Boolean.FALSE;
                tipoOrden = TipoOrdenesEnum.ALMACEN_ALMACEN.getValue();
                getCriteria().setCodOrigen(idAlm);
                getCriteria().setIndOrden(tipoOrden);
            }
            find();

            activeIndex = getList() != null && !getList().isEmpty() ? "1" : "0";
        }

        inicializarCombos();

        if (tipoOrden != null && tipoOrden == TipoOrdenesEnum.ALMACEN_ALMACEN.getValue()) {
            articulosSearch.getFiltro().setCodAlmacen(getDto().getCodOrigen());
        } else {
            articulosSearch.getFiltro().setCodAlmacen(null);
        }
    }

    /**
     * 
     */
    private void inicializarAltaOrden() {
        switch (TipoOrdenesEnum.inverse(tipoOrden)) {
            case PROVEEDOR_ALMACEN:
                inicializarProveedor();
                back = 2;
                break;
            case ALMACEN_ALMACEN:
                inicializarAlmacen();
                back = 1;
                break;
            case ALMACEN_CLIENTE:
                inicializarCliente();
                break;
        }

        if (getDto().getArticulos() == null || getDto().getArticulos().isEmpty()) {
            getDto().setArticulos(new ArrayList<IVOrdenListaCCDTO>());
            getDto().getArticulos().add(new IVOrdenListaCCDTO(1l, null, null, null, 0));
            seq = 1;
        }

        articulosSearch.addListener(this);
    }

    /**
     * 
     */
    private void inicializarCombos() {
        try {
            ccIVProveedor = UtilsEnum.instance.parser2SelectItem(ivProveedorCCBusiness.findAll(null));
            ccIVAlmacen = UtilsEnum.instance.parser2SelectItem(ivAlmacenCCBusiness.findAll(null));
            spEstados = UtilsEnum.instance.parser2SelectItem(estadosSPBusiness.findAll(null));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    private void inicializarProveedor() {

        Long identif = null;
        try {
            String sid = JSFUtils.instance.getParameter(AttributeEnum.PROV_ELEMENT.name().toLowerCase());
            identif = (StringUtils.isBlank(sid)) ? null : Long.parseLong(sid);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            identif = null;
        }
        try {
            if (identif != null) {
                getDto().setProveedorOrig(ivProveedorCCBusiness.findById(new IVProveedorCCDTO(identif, null)));
                getDto().setCodOrigen(identif);
                getDto().setIndOrden(TipoOrdenesEnum.PROVEEDOR_ALMACEN.getValue());
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
        }
    }

    private void inicializarAlmacen() {
        Long identif = null;
        try {
            String sid = JSFUtils.instance.getParameter(AttributeEnum.ALM_ELEMENT.name().toLowerCase());
            identif = (StringUtils.isBlank(sid)) ? null : Long.parseLong(sid);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            identif = null;
        }
        try {
            if (identif != null) {
                getDto().setAlmacenOrig(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(identif, null, null)));
                getDto().setCodOrigen(identif);
                getDto().setIndOrden(TipoOrdenesEnum.ALMACEN_ALMACEN.getValue());
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
        }
    }

    public void mostrar(ActionEvent event) {
        this.edicion = (IVOrdenListaCCDTO) event.getComponent().getAttributes().get(ELEMENTO_EN_EDICION);
        if (this.edicion != null) {
            articulosSearch.mostrar();
        }

    }

    @Override
    public void find() {
        getCriteria().setFecOrden(null);
        getCriteria().setName(UtilsEnum.instance.settingFilter(getCriteria().getName(), 1));

        if (getCriteria().getCodOrigen() != null && getCriteria().getCodOrigen().longValue() <= 0) {
            getCriteria().setCodOrigen(null);
        }

        if (getCriteria().getCodDestino() != null && getCriteria().getCodDestino().longValue() <= 0) {
            getCriteria().setCodDestino(null);
        }

        if (getCriteria().getEstado() != null && getCriteria().getEstado().getId() != null && getCriteria().getEstado().getId().longValue() <= 0) {
            getCriteria().getEstado().setId(null);
        }

        getCriteria().setIndOrden(null);
        getCriteria().setListaOrden(null);
        if (getCriteria().getCodOrigen() != null || getCriteria().getCodDestino() != null) {
            if (Boolean.TRUE.equals(provalm)) {
                // es proveedor
                getCriteria().setIndOrden(TipoOrdenesEnum.PROVEEDOR_ALMACEN.getValue());
            } else {
                // es almacen
                getCriteria().setListaOrden(Arrays.asList(TipoOrdenesEnum.ALMACEN_ALMACEN.getValue(), TipoOrdenesEnum.ALMACEN_CLIENTE.getValue()));
            }
        }
        // Sobra toda esta lógica.
        // if (getCriteria().getCodDestino() != null && getCriteria().getCodDestino().longValue() > 0 && this.filtroOrigen == 0) {
        //
        // if (getCriteria().getCodOrigen() != null && getCriteria().getCodOrigen().longValue() > 0l) {
        // FacesContext.getCurrentInstance().addMessage(
        // null,
        // new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
        // .getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_ORDEN_VAL_SEARCH)));
        // } else {
        // Long alm = getCriteria().getCodDestino();
        // getCriteria().setCodOrigen(getCriteria().getCodDestino());
        // getCriteria().setCodDestino(null);
        // super.find();
        // getCriteria().setCodOrigen(null);
        // getCriteria().setCodDestino(alm);
        // }
        // } else {
        super.find();
        // }
    }

    public String prepareUpdate() {
        if (getSelected() != null) {
            return StaticRed.CREAR_ORDEN + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ELEMENT.name().toLowerCase() + "="
                    + String.valueOf(getSelected().getId());
            // JSFUtils.instance.setSessionAttribute(AttributeEnum.ELEMENT.name(), getSelected().getId());
            // return JSFOutCome.MODIFY.name();
        } else {
            return null;
        }
    }

    public void openNewTab() {
        if (getSelected() != null) {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.URLOPEN, JSFUtils.instance.getContextPATH() + StaticRed.CREAR_ORDEN
                    + StaticRed.HTTP_STATIC_REDIRECT + AttributeEnum.ELEMENT.name().toLowerCase() + "=" + String.valueOf(getSelected().getId()));
        }
    }

    public void onRowDblselect(SelectEvent event) {

        if (getSelected() != null) {
            FacesContext context = FacesContext.getCurrentInstance();
            ConfigurableNavigationHandler handler = (ConfigurableNavigationHandler) context.getApplication().getNavigationHandler();

            handler.performNavigation(StaticRed.CREAR_ORDEN + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ELEMENT.name().toLowerCase() + "="
                    + String.valueOf(getSelected().getId()));
        }

    }

    private void inicializarCliente() {
        getDto().setIndOrden(TipoOrdenesEnum.ALMACEN_CLIENTE.getValue());
    }

    public void clean() {
        setDto(new IVOrdenesCCDTO());
        getDto().setEstado(new EstadosSPDTO());
        setCriteria(new IVOrdenesCCDTO());
        getCriteria().setEstado(new EstadosSPDTO());

    }

    public void addRow() {
        IVOrdenListaCCDTO item = new IVOrdenListaCCDTO();
        if (getDto().getArticulos() == null) {
            getDto().setArticulos(new ArrayList<IVOrdenListaCCDTO>());
        }
        item.setCodSeq(++seq);
        item.setArticulo(new IVArticulosCCDTO());
        item.setEstado(new EstadosSPDTO(ESTADO_INICIAL));
        item.setIndFacturado(0);
        getDto().getArticulos().add(item);
        edicion = item;
    }

    public void delRow(ActionEvent aEvent) {
        int pos2del = 0;
        boolean encontrado = false;
        if (delrow != null) {
            // Modo: borrar elemento nuevo
            if (getDto().getArticulos() != null && !getDto().getArticulos().isEmpty()) {
                for (IVOrdenListaCCDTO item : getDto().getArticulos()) {
                    if (item.getCodSeq() != null && item.getCodSeq().equals(delrow.getCodSeq())) {
                        encontrado = true;
                        break;
                    }
                    pos2del++;
                }

                if (encontrado) {
                    getDto().getArticulos().remove(pos2del);
                }
            }

        }
    }

    private long nextSeq() {
        long id = 0l;

        if (getDto() != null && getDto().getArticulos() != null && !getDto().getArticulos().isEmpty()) {
            for (IVOrdenListaCCDTO item : getDto().getArticulos()) {
                if (item.getCodSeq() != null && item.getCodSeq().longValue() > id) {
                    id = item.getCodSeq().longValue();
                }
            }
        }
        return id;
    }

    public void prepareDelRow(ActionEvent aEvent) {
        IVOrdenListaCCDTO item = (IVOrdenListaCCDTO) aEvent.getComponent().getAttributes().get(ELEMENTO_EN_EDICION);
        if (item != null) {
            delrow = item;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void success(OPERATIONS ope) {
        switch (ope) {

            case UPDATE:
                setOutcome(JSFOutCome.MENU_CC_VI_ORDENES_MANAGER.name());
                break;

            case SAVE:
                if (tipoOrden != null) {
                    switch (TipoOrdenesEnum.inverse(tipoOrden)) {
                        case PROVEEDOR_ALMACEN:
                            setOutcome(JSFOutCome.MENU_CC_VI_PROVEEDOR_MANAGER.name());
                            break;
                        case ALMACEN_ALMACEN:
                            setOutcome(JSFOutCome.MENU_CC_VI_ALMACEN_MANAGER.name());
                            break;
                        case ALMACEN_CLIENTE:
                            throw new NotYetImplemented("No implementado para clientes");
                    }
                } else {
                    setOutcome(JSFOutCome.MENU_CC_VI_ORDENES_MANAGER.name());
                }

                break;
            case DELETE:
                setDto(new IVOrdenesCCDTO());
                find();
                break;

            default:
                break;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void fail(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
        // No hacemos redirección
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Logger getLogger() {
        return logger;
    }

    @Override
    public void guardar(List<IVArticulosCCDTO> dir) {
        IVArticulosCCDTO dto = null;
        if (edicion != null && dir != null && !dir.isEmpty()) {
            if (edicion.getArticulo() == null) {
                edicion.setArticulo(new IVArticulosCCDTO());
            }
            dto = dir.get(0);
            // edicion.getArticulo().setId(dto.getId());
            // edicion.getArticulo().setName(dto.getName());
            edicion.setArticulo(dto);
            if (edicion.getNumUnidades() == null || edicion.getNumUnidades().longValue() <= 0) {
                edicion.setNumUnidades(1d);
            }

            if (tipoOrden != null && tipoOrden == TipoOrdenesEnum.ALMACEN_ALMACEN.getValue()) {
                // TODO: si articulo es con num atributo == 0 entonces no mostramos nada, en otro caso si.
                if (dto.getNumAtributos() != null && dto.getNumAtributos().intValue() >= 1) {
                    // Abrimos popups
                    edicion.setOrden(getDto());
                    controlStockAtributosBean.mostrarPopup(edicion);
                } else {
                    // marcamos a false el valor visible del popup.
                }
            }
        }

    }

    public void mostrarSeleccion(ActionEvent evt) {
        this.edicion = (IVOrdenListaCCDTO) evt.getComponent().getAttributes().get("ele");
        if (edicion != null && edicion.getArticulo() != null && edicion.getArticulo().getNumAtributos() != null
                && edicion.getArticulo().getNumAtributos().intValue() >= 1) {
            // Abrimos popups
            controlStockAtributosBean.mostrarPopup(edicion);
        }
    }

    @Override
    public long getIDBean() {
        return serialVersionUID;
    }

    public String redireccionEditarCliente() {
        String view = null;
        if (tipoOrden != null && tipoOrden.intValue() == 5) {
            if (getDto().getClienteOrigen() != null && getDto().getClienteOrigen().getId() != null
                    && getDto().getClienteOrigen().getCodSec() != null) {
                view = StaticRed.EDITAR_CLIENTE + "?faces-redirect=true&amp;id=" + getDto().getClienteOrigen().getId() + "&amp;codSec="
                        + getDto().getClienteOrigen().getCodSec();
            }
        }

        if (tipoOrden != null && tipoOrden.intValue() == 2) {
            if (getDto().getClienteDestino() != null && getDto().getClienteDestino().getId() != null
                    && getDto().getClienteDestino().getCodSec() != null) {
                view = StaticRed.EDITAR_CLIENTE + "?faces-redirect=true&amp;id=" + getDto().getClienteDestino().getId() + "&amp;codSec="
                        + getDto().getClienteDestino().getCodSec();
            }
        }
        return view;
    }

    public void handleTipoBusqueda() {
        // provalm: reseteamos al cambiar de uno a otro xq es el mismo campo
        getCriteria().setCodDestino(null);
        getCriteria().setCodOrigen(null);
    }

    public void handleFiltroOrigen() {
        if (filtroOrigen != 1) { // es origen
            getCriteria().setCodDestino(null);
        } else {
            // es destino
            getCriteria().setCodOrigen(null);
        }
    }

    public String volver() {
        String outcome = null;
        switch (back) {
            case 1: // Almacen
                outcome = StaticRed.BUSCAR_ALMACEN + StaticRed.JSF_STATIC_REDIRECT;
                break;
            case 2: // Proveedor
                outcome = StaticRed.BUSCAR_PROVEEDOR + StaticRed.JSF_STATIC_REDIRECT;
                break;
            default:
                outcome = StaticRed.BUSCAR_ORDEN + StaticRed.JSF_STATIC_REDIRECT;
        }
        return outcome;
    }

    public void prepararImpresion(ActionEvent event) {
        InformesREDTO dto = null;
        InputStream is = null;
        ReportingDTO repoDto = new ReportingDTO();
        fileImpresion = null;

        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.FALSE);
        if (getSelected() != null) {
            try {
                dto = new InformesREDTO();
                dto.setFichero("orden_stock.jrxml");
                dto = informesREBusiness.findById(dto);

                repoDto.setFieldItem(ReportingParserFacade.instance
                        .getParser(new ByteArrayInputStream(dto.getInforme().getBytes(Charset.forName("UTF-8")))).parserData());

                // Parametros y preparar subinformes
                if (repoDto.getFieldItem() != null && !repoDto.getFieldItem().isEmpty()) {
                    InformesREDTO infoFiltro = new InformesREDTO();
                    InformesREDTO infovalue = null;
                    for (FieldItemDTO item : repoDto.getFieldItem()) {
                        if (item.isSubreport()) {
                            logger.info("###> CARGANDO SUBINFORME " + String.valueOf(item.getValue()));
                            infoFiltro.setFichero(item.getValue());
                            infovalue = informesREBusiness.findById(infoFiltro);
                            if (infovalue == null || infovalue.getInforme() == null) {
                                logger.info("###> NO EXISTE");
                            }
                            item.setIs(new ByteArrayInputStream(infovalue.getInforme().getBytes(Charset.forName("UTF-8"))));
                        } else {
                            if (StringUtils.equalsIgnoreCase(item.getName(), "COD_ORDEN")) {
                                item.setValue(String.valueOf(getSelected().getId()));
                            }
                        }
                    }
                }

                repoDto.setName(dto.getFichero());
                repoDto.setIstream(new ByteArrayInputStream(dto.getInforme().getBytes(Charset.forName("UTF-8"))));
                repoDto.setTipo(TipoReportingEnum.PDF);
                is = reportingBusiness.generarInforme(repoDto);

                if (is != null) {
                    String fileName = "ORD" + String.valueOf(getSelected().getId());
                    fileName += TipoReportingEnum.PDF.getExtension();

                    fileImpresion = new GosStreamedContent(is, fileName, TipoReportingEnum.PDF.getContentType());

                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.TRUE);
                } else {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ORDEN_BUSCADOR_ERROR_IMPR_ORDEN)));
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

    // / getter && setter

    /**
     * @return the ivAlmacenCCBusiness
     */
    public IIVAlmacenCCBusiness getIvAlmacenCCBusiness() {
        return ivAlmacenCCBusiness;
    }

    /**
     * @param ivAlmacenCCBusiness
     *            the ivAlmacenCCBusiness to set
     */
    public void setIvAlmacenCCBusiness(IIVAlmacenCCBusiness ivAlmacenCCBusiness) {
        this.ivAlmacenCCBusiness = ivAlmacenCCBusiness;
    }

    /**
     * @return the ivProveedorCCBusiness
     */
    public IIVProveedorCCBusiness getIvProveedorCCBusiness() {
        return ivProveedorCCBusiness;
    }

    /**
     * @param ivProveedorCCBusiness
     *            the ivProveedorCCBusiness to set
     */
    public void setIvProveedorCCBusiness(IIVProveedorCCBusiness ivProveedorCCBusiness) {
        this.ivProveedorCCBusiness = ivProveedorCCBusiness;
    }

    /**
     * @return the estadosSPBusiness
     */
    public IEstadosSPBusiness getEstadosSPBusiness() {
        return estadosSPBusiness;
    }

    /**
     * @param estadosSPBusiness
     *            the estadosSPBusiness to set
     */
    public void setEstadosSPBusiness(IEstadosSPBusiness estadosSPBusiness) {
        this.estadosSPBusiness = estadosSPBusiness;
    }

    /**
     * @return the ccIVAlmacen
     */
    public List<SelectItem> getCcIVAlmacen() {
        return ccIVAlmacen;
    }

    /**
     * @param ccIVAlmacen
     *            the ccIVAlmacen to set
     */
    public void setCcIVAlmacen(List<SelectItem> ccIVAlmacen) {
        this.ccIVAlmacen = ccIVAlmacen;
    }

    /**
     * @return the spEstados
     */
    public List<SelectItem> getSpEstados() {
        return spEstados;
    }

    /**
     * @param spEstados
     *            the spEstados to set
     */
    public void setSpEstados(List<SelectItem> spEstados) {
        this.spEstados = spEstados;
    }

    /**
     * @return the mode
     */
    public boolean isMode() {
        return mode;
    }

    /**
     * @param mode
     *            the mode to set
     */
    public void setMode(boolean mode) {
        this.mode = mode;
    }

    /**
     * @return the tipoOrden
     */
    public Integer getTipoOrden() {
        return tipoOrden;
    }

    /**
     * @param tipoOrden
     *            the tipoOrden to set
     */
    public void setTipoOrden(Integer tipoOrden) {
        this.tipoOrden = tipoOrden;
    }

    /**
     * @return the articulosSearch
     */
    public IVArticulosSearchComponent getArticulosSearch() {
        return articulosSearch;
    }

    /**
     * @param articulosSearch
     *            the articulosSearch to set
     */
    public void setArticulosSearch(IVArticulosSearchComponent articulosSearch) {
        this.articulosSearch = articulosSearch;
    }

    /**
     * @return the ccIVProveedor
     */
    public List<SelectItem> getCcIVProveedor() {
        return ccIVProveedor;
    }

    /**
     * @param ccIVProveedor
     *            the ccIVProveedor to set
     */
    public void setCcIVProveedor(List<SelectItem> ccIVProveedor) {
        this.ccIVProveedor = ccIVProveedor;
    }

    /**
     * @return the filtroOrigen
     */
    public int getFiltroOrigen() {
        return filtroOrigen;
    }

    /**
     * @param filtroOrigen
     *            the filtroOrigen to set
     */
    public void setFiltroOrigen(int filtroOrigen) {
        this.filtroOrigen = filtroOrigen;
    }

    /**
     * @return the ivOrdenListaCCBusiness
     */
    public IIVOrdenListaCCBusiness getIvOrdenListaCCBusiness() {
        return ivOrdenListaCCBusiness;
    }

    /**
     * @param ivOrdenListaCCBusiness
     *            the ivOrdenListaCCBusiness to set
     */
    public void setIvOrdenListaCCBusiness(IIVOrdenListaCCBusiness ivOrdenListaCCBusiness) {
        this.ivOrdenListaCCBusiness = ivOrdenListaCCBusiness;
    }

    /**
     * @return the provalm
     */
    public Boolean getProvalm() {
        return provalm;
    }

    /**
     * @param provalm
     *            the provalm to set
     */
    public void setProvalm(Boolean provalm) {
        this.provalm = provalm;
    }

    /**
     * @return the activeIndex
     */
    public String getActiveIndex() {
        return activeIndex;
    }

    /**
     * @param activeIndex
     *            the activeIndex to set
     */
    public void setActiveIndex(String activeIndex) {
        this.activeIndex = activeIndex;
    }

    /**
     * @return the controlStockAtributosBean
     */
    public ControlStockAtributosBean getControlStockAtributosBean() {
        return controlStockAtributosBean;
    }

    /**
     * @param controlStockAtributosBean
     *            the controlStockAtributosBean to set
     */
    public void setControlStockAtributosBean(ControlStockAtributosBean controlStockAtributosBean) {
        this.controlStockAtributosBean = controlStockAtributosBean;
    }

    /**
     * @return the informesREBusiness
     */
    public IInformesREBusiness getInformesREBusiness() {
        return informesREBusiness;
    }

    /**
     * @param informesREBusiness
     *            the informesREBusiness to set
     */
    public void setInformesREBusiness(IInformesREBusiness informesREBusiness) {
        this.informesREBusiness = informesREBusiness;
    }

    /**
     * @return the fileImpresion
     */
    public StreamedContent getFileImpresion() {
        return fileImpresion;
    }

    /**
     * @param fileImpresion
     *            the fileImpresion to set
     */
    public void setFileImpresion(StreamedContent fileImpresion) {
        this.fileImpresion = fileImpresion;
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
     * @return the articulos
     */
    public final List<SelectItem> getArticulos() {
        return articulos;
    }

    /**
     * @param articulos
     *            the articulos to set
     */
    public final void setArticulos(List<SelectItem> articulos) {
        this.articulos = articulos;
    }

    /**
     * @return the ivArticulosCCBusiness
     */
    public final IIVArticulosCCBusiness getIvArticulosCCBusiness() {
        return ivArticulosCCBusiness;
    }

    /**
     * @param ivArticulosCCBusiness
     *            the ivArticulosCCBusiness to set
     */
    public final void setIvArticulosCCBusiness(IIVArticulosCCBusiness ivArticulosCCBusiness) {
        this.ivArticulosCCBusiness = ivArticulosCCBusiness;
    }

}
