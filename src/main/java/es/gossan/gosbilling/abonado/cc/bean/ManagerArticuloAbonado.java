package es.gossan.gosbilling.abonado.cc.bean;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.component.autocomplete.AutoComplete;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.converter.DecimalNumberConverter;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.almacen.cc.bean.IVArticulosSearchComponent;
import es.gossan.gosbilling.almacen.cc.bean.ListenerArticulosSearch;
import es.gossan.gosbilling.almacen.cc.business.IIVAlmacenCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVStocksAtributosCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVStocksCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVAlmacenCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksAtributosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksCCDTO;
import es.gossan.gosbilling.facturas.bi.business.ICargosBIBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class ManagerArticuloAbonado extends BasicBean {

    private static final String ITEM = "item";

    /**
     * seria uid
     */
    private static final long serialVersionUID = -1814707036283039809L;

    private static Logger logger = Logger.getLogger(ManagerArticuloAbonado.class);

    private IVArticulosSearchComponent articulosSearch;
    private IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness;
    private IIVStocksCCBusiness ivStocksCCBusiness;
    private IIVAlmacenCCBusiness ivAlmacenCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private ICargosBIBusiness cargosBIBusiness;

    /**
     * Elemento al que se le asignará el articulo.
     */
    private AbonadoArticuloCCDTO elemento;
    private List<AbonadoArticuloCCDTO> list;
    private List<AbonadoArticuloCCDTO> original;
    private boolean editarArticulos;
    // private List<IVStocksAtributosCCDTO> equiposlibres = null;
    private CallBackAction cbAction;
    private Map<Long, List<IVStocksAtributosCCDTO>> cache = null;
    private boolean showDeshacer = false;
    private boolean genCargoExtra = false;
    private AbonadosCCDTO abonado = null;

    @Override
    public void init() {
        editarArticulos = false;

        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GEN_CARGO_EXTRA_AB_ARTICULO);
            genCargoExtra = param != null && "1".equalsIgnoreCase(param.getValor());
            articulosSearch.getFiltro().setIdentificadorAbonado(0);
        } catch (BusinessException bex) {
            logger.error(bex.getMessage(), bex);
            genCargoExtra = false;
        }

        cache = new HashMap<Long, List<IVStocksAtributosCCDTO>>();
        articulosSearch.addListener(new ListenerArticulosSearch() {
            @Override
            public void guardar(List<IVArticulosCCDTO> dir) {
                actualizarRefereciaPorArticulo(dir);
            }

            @Override
            public long getIDBean() {
                return serialVersionUID;
            }
        });
    }

    /**
     * Añade una nueva fila.
     * 
     * @param event
     */
    public void anadirFila(ActionEvent event) {
        showDeshacer = false;
        if (list == null) {
            list = new ArrayList<AbonadoArticuloCCDTO>();
        }
        AbonadoArticuloCCDTO item = new AbonadoArticuloCCDTO();
        item.setErasable(true);
        list.add(item);
        // abrir popupbusqueda.
        event.getComponent().getAttributes().put(ITEM, item);
        buscarArticulo(event);
    }

    /**
     * Muestra el popup para buscar y asignar un articulo.
     * 
     * @param event
     */
    public void buscarArticulo(ActionEvent event) {
        showDeshacer = false;
        this.elemento = (AbonadoArticuloCCDTO) event.getComponent().getAttributes().get(ITEM);
        if (this.elemento != null) {
            articulosSearch.mostrar();
        }
    }

    /**
     * Muestra el popup de edición
     * 
     * @param event
     */
    public void mostrar(ActionEvent event) {
        editarArticulos = true;
        showDeshacer = false;
        original = list;
        list = new ArrayList<AbonadoArticuloCCDTO>();
        // clonar
        if (original != null && !original.isEmpty()) {
            AbonadoArticuloCCDTO clonado = null;
            AbonadosCCDTO abTmp = null;
            for (AbonadoArticuloCCDTO item : original) {
                abTmp = item.getAbonado();
                item.setAbonado(null);
                clonado = UtilsEnum.instance.clone(item);
                clonado.setAbonado(abTmp);
                item.setAbonado(abTmp);
                list.add(clonado);

                //
                if (genCargoExtra) {
                    if (clonado.getCargosExtra() != null && clonado.getCargosExtra().getId() != null
                            && clonado.getCargosExtra().getCodAbonado() == null) {
                        try {
                            clonado.setCargosExtra(cargosBIBusiness.findById(clonado.getCargosExtra()));
                            clonado.setNumUnidades(clonado.getCargosExtra().getNumUnidades());
                        } catch (BusinessException e) {
                            logger.error(e.getMessage(), e);
                        } catch (RuleException e) {
                            logger.error(e.getMessage(), e);
                        }
                    }
                }

                IVStocksAtributosCCDTO ele = new IVStocksAtributosCCDTO();
                ele.setCodAtributo(1l);
                ele.setStock(new IVStocksCCDTO(null, clonado.getArticulo().getId()));
                ele.setCodAbonado(abonado.getId());
                ele.setTxtAtributo(clonado.getRefArticulo());
                // si es sin atributos nada que ver aquí....
                if (item.getArticulo().getNumAtributos() != null && item.getArticulo().getNumAtributos().intValue() > 0) {
                    List<IVStocksAtributosCCDTO> listado;
                    try {
                        listado = ivStocksAtributosCCBusiness.find(ele);
                        clonado.setRecuperable(listado == null || listado.isEmpty());
                        clonado.setEnstock(listado != null && !listado.isEmpty());
                    } catch (Exception e) {
                        clonado.setRecuperable(false);
                        clonado.setEnstock(false);
                        logger.error(e.getMessage(), e);
                    }
                }
            }
        }
    }

    /**
     * Elimina una fila
     * 
     * @param event
     */
    public void eliminar(ActionEvent event) {
        showDeshacer = true;
        this.elemento = (AbonadoArticuloCCDTO) event.getComponent().getAttributes().get(ITEM);
        if (this.elemento != null) {
            list.remove(this.elemento);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_ARTICULO_ELIMINAR,
                                    (this.elemento.getArticulo() != null && this.elemento.getArticulo().getName() != null)
                                            ? this.elemento.getArticulo().getName()
                                            : "''",
                                    this.elemento.getRefArticulo() != null ? this.elemento.getRefArticulo() : "''")));
        }
    }

    public void recuperarArticulo(ActionEvent event) {
        showDeshacer = true;
        this.elemento = (AbonadoArticuloCCDTO) event.getComponent().getAttributes().get(ITEM);
        if (this.elemento != null && elemento.isRecuperable()) {
            elemento.setFecDesinst(null);
            elemento.setDeshabilitado(false);
        }
    }

    public void deshacer(ActionEvent event) {
        showDeshacer = false;
        if (this.elemento != null) {
            list.add(this.elemento);
        }
    }

    public void reviewAll(AbonadoArticuloCCDTO ele) {

        if (ele != null && ele.getArticulo() != null && ele.getArticulo().getImpVenta() != null && ele.getArticulo().getIndGenCargoExtra() != null
                && ele.getArticulo().getIndGenCargoExtra().intValue() == 1) {
            if (ele.getNumUnidades() != null && ele.getNumUnidades().intValue() > 0) {
                DecimalFormat df = new DecimalFormat(DecimalNumberConverter.DEF_FORMATO);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_AVISO_ARTICULO_CARGO_EXTRA,
                                        df.format((double) ele.getNumUnidades().longValue() * ele.getArticulo().getImpVenta().doubleValue()))));
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_NUM_UNIDADES)));
            }
        }
    }

    public void reviewFecDesinst(AbonadoArticuloCCDTO ele) {

        if (ele != null && ele.getFecDesinst() != null && ele.getCargosExtra() != null && ele.getCargosExtra().getNumFactinterno() != null
                && ele.getCargosExtra().getNumFactinterno().longValue() <= 0) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_DESINSTALAR)));
        }
    }

    /**
     * guarda los cambios efectuados por el usuario.
     * 
     * @param event
     */
    public void guardar(ActionEvent event) {

        if (ValidarArticuloAbonado.newInstance(genCargoExtra).validar(FacesContext.getCurrentInstance(), list)) {
            if (cbAction != null) {
                actualizarDatosSeleccionados();
                cbAction.action();
            }
            editarArticulos = false;
            cache = new HashMap<Long, List<IVStocksAtributosCCDTO>>();
            original = null; // liberamos referencias.
        }
    }

    public void cerrar(ActionEvent evt) {
        // if (list != null && !list.isEmpty()) {
        // List<AbonadoArticuloCCDTO> eliminar = new ArrayList<AbonadoArticuloCCDTO>();
        // for (AbonadoArticuloCCDTO ele : list) {
        // if (ele.getId() == null && (ele.getArticulo() == null || ele.getArticulo().getId() == null)
        // && StringUtils.isBlank(ele.getRefArticulo())) {
        // eliminar.add(ele);
        // }
        // }
        // if (!eliminar.isEmpty()) {
        // for (AbonadoArticuloCCDTO ele : eliminar) {
        // list.remove(ele);
        // }
        // }
        // }
        // cancela los cambios.
        list = original;
        guardar(evt);
    }

    /**
     * recorre el listado de elementos seleccionados y le asocia el STockAtributos correspondiente a la referencia asociada.
     */
    private void actualizarDatosSeleccionados() {
        List<IVStocksAtributosCCDTO> equiposlibres = null;

        if (list != null && !list.isEmpty()) {
            for (AbonadoArticuloCCDTO item : list) {
                item.setRefArticulo(StringUtils.trim(item.getRefArticulo()));
                if (item.isStock() && cache.containsKey(item.getArticulo().getId())) {
                    equiposlibres = cache.get(item.getArticulo().getId());

                    if (equiposlibres != null && !equiposlibres.isEmpty()) {
                        for (IVStocksAtributosCCDTO ele : equiposlibres) {
                            if (StringUtils.equals(item.getRefArticulo(), ele.getTxtAtributo())) {
                                item.setEquipo(ele);
                                break;
                            }
                        }
                    }
                }
            }
        }
    }

    public void comprobarAviso(AjaxBehaviorEvent evt) {
        boolean encontrado = false;
        List<SelectItem> equiposlibres = null;
        String newValue = (String) ((AutoComplete) evt.getSource()).getValue();
        FacesContext context = FacesContext.getCurrentInstance();
        AbonadoArticuloCCDTO abonadoArticulo = (AbonadoArticuloCCDTO) UIComponent.getCurrentComponent(context).getAttributes().get("item");

        if (abonadoArticulo != null && abonadoArticulo.getArticulo() != null && abonadoArticulo.getArticulo().getNumAtributos() != null
                && abonadoArticulo.getArticulo().getNumAtributos() > 0) {
            equiposlibres = abonadoArticulo.getValuesRefs();

            if (newValue != null) {
                if (equiposlibres != null && !equiposlibres.isEmpty()) {
                    for (SelectItem stock : equiposlibres) {
                        if (StringUtils.equals((String) stock.getValue(), newValue)) {
                            encontrado = true;
                            break;
                        }
                    }
                }

                if (!encontrado) {
                    abonadoArticulo.setStock(false);
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_AVISO_VALIDAR)));
                } else {
                    abonadoArticulo.setStock(true);
                }
            }
        }
    }

    /**
     * @param dir
     */
    private void actualizarRefereciaPorArticulo(List<IVArticulosCCDTO> dir) {
        List<IVStocksAtributosCCDTO> equiposlibres = null;
        List<Long> procesados = new ArrayList<Long>();
        SelectItem sitem = null;

        if (elemento != null && dir != null && !dir.isEmpty()) {
            elemento.setArticulo(dir.get(0));
            elemento.setValuesRefs(new ArrayList<SelectItem>());
            elemento.setRefArticulo(null);
            boolean tieneStock = elemento.getArticulo().getNumAtributos() != null && elemento.getArticulo().getNumAtributos() > 0;
            if ((elemento.getArticulo().getIndGenCargoExtra() != null && elemento.getArticulo().getIndGenCargoExtra().intValue() == 1)
                    || !tieneStock) {
                elemento.setNumUnidades(1d);
            } else {
                elemento.setNumUnidades(null);
            }
            try {
                if (tieneStock) {
                    if (cache.containsKey(elemento.getArticulo().getId())) {
                        equiposlibres = cache.get(elemento.getArticulo().getId());
                    } else {
                        equiposlibres = ivStocksAtributosCCBusiness
                                .findByArticulo(new IVStocksAtributosCCDTO(null, null, elemento.getArticulo().getId(), null, null));
                        cache.put(elemento.getArticulo().getId(), equiposlibres);
                    }
                    if (equiposlibres != null && !equiposlibres.isEmpty()) {
                        for (IVStocksAtributosCCDTO stock : equiposlibres) {
                            if (!procesados.contains(stock.getStock().getAlmacen().getId())) {
                                sitem = new SelectItem("",
                                        ValidarArticuloAbonado.PREFIJO + stock.getStock().getAlmacen().getName() + ValidarArticuloAbonado.SUFIJO);
                                elemento.getValuesRefs().add(sitem);
                                procesados.add(stock.getStock().getAlmacen().getId());
                            }
                            elemento.getValuesRefs().add(new SelectItem(stock.getTxtAtributo(), stock.getTxtAtributo()));
                        }
                        // esto no se puede hacer por que fallaría si hay más de un almacen
                        // if (elemento.getValuesRefs() != null && !elemento.getValuesRefs().isEmpty()) {
                        // Collections.sort(elemento.getValuesRefs(), ComparatorSelectItems.instance);
                        // }
                    }
                } else {
                    elemento.setValuesRefs(new ArrayList<SelectItem>());
                    List<IVAlmacenCCDTO> almacenes = ivAlmacenCCBusiness
                            .obtenerAlmacenesPorAticulo(new IVAlmacenCCDTO().setCodArticuloObject(elemento.getArticulo().getId()));
                    if (almacenes != null && !almacenes.isEmpty()) {
                        IVStocksCCDTO stock = new IVStocksCCDTO();
                        stock.setArticulo(elemento.getArticulo());
                        Double total = null;
                        DecimalFormat df = new DecimalFormat(DecimalNumberConverter.DEF_FORMATO);
                        for (IVAlmacenCCDTO a : almacenes) {
                            stock.setAlmacen(a);
                            total = ivStocksCCBusiness.calcularTotal(stock);
                            if (total != null && total > 0) {
                                elemento.getValuesRefs().add(new SelectItem(a.getId(), a.getName(), a.getName() + " (" + df.format(total) + ")"));
                            }
                        }
                    }
                }

                if (genCargoExtra && elemento.getArticulo() != null && elemento.getArticulo().getImpVenta() != null
                        && elemento.getArticulo().getIndGenCargoExtra() != null && elemento.getArticulo().getIndGenCargoExtra().intValue() == 1) {
                    DecimalFormat df = new DecimalFormat(DecimalNumberConverter.DEF_FORMATO);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_AVISO_ARTICULO_CARGO_EXTRA,
                                            df.format(elemento.getNumUnidades() * elemento.getArticulo().getImpVenta()))));
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
            }
        }
    }

    public List<String> completeRefArticulo(String name) {
        List<String> result = new ArrayList<>();

        FacesContext context = FacesContext.getCurrentInstance();
        AbonadoArticuloCCDTO abonadoArticulo = (AbonadoArticuloCCDTO) UIComponent.getCurrentComponent(context).getAttributes().get("item");

        LinkedHashMap<String, List<String>> referenciasAlmancen = new LinkedHashMap<>();
        String ultimoAlmacen = "*";

        for (SelectItem iSelectItem : abonadoArticulo.getValuesRefs()) {
            if (iSelectItem.getLabel().startsWith(ValidarArticuloAbonado.PREFIJO) && iSelectItem.getLabel().endsWith(ValidarArticuloAbonado.SUFIJO)) {
                ultimoAlmacen = iSelectItem.getLabel();

                if (!referenciasAlmancen.containsKey(ultimoAlmacen)) {
                    referenciasAlmancen.put(ultimoAlmacen, new ArrayList<>());
                }
            } else if (iSelectItem.getLabel().toUpperCase().contains(name.toUpperCase())) {
                referenciasAlmancen.get(ultimoAlmacen).add(iSelectItem.getLabel());
            }
        }

        for (Map.Entry<String, List<String>> iEntry : referenciasAlmancen.entrySet()) {
            if (!iEntry.getValue().isEmpty()) {
                result.add(iEntry.getKey());

                for (String iReferencia : iEntry.getValue()) {
                    result.add(iReferencia);
                }
            }
        }
        return result;
    }

    /**
     * @return the list
     */
    public List<AbonadoArticuloCCDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<AbonadoArticuloCCDTO> list) {
        this.list = list;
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
     * @return the ivStocksAtributosCCBusiness
     */
    public IIVStocksAtributosCCBusiness getIvStocksAtributosCCBusiness() {
        return ivStocksAtributosCCBusiness;
    }

    /**
     * @param ivStocksAtributosCCBusiness
     *            the ivStocksAtributosCCBusiness to set
     */
    public void setIvStocksAtributosCCBusiness(IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness) {
        this.ivStocksAtributosCCBusiness = ivStocksAtributosCCBusiness;
    }

    /**
     * @return the cbAction
     */
    public CallBackAction getCbAction() {
        return cbAction;
    }

    /**
     * @param cbAction
     *            the cbAction to set
     */
    public void setCbAction(CallBackAction cbAction) {
        this.cbAction = cbAction;
    }

    /**
     * @return the showDeshacer
     */
    public boolean isShowDeshacer() {
        return showDeshacer;
    }

    /**
     * @param showDeshacer
     *            the showDeshacer to set
     */
    public void setShowDeshacer(boolean showDeshacer) {
        this.showDeshacer = showDeshacer;
    }

    /**
     * @return the editarArticulos
     */
    public boolean isEditarArticulos() {
        return editarArticulos;
    }

    /**
     * @param editarArticulos
     *            the editarArticulos to set
     */
    public void setEditarArticulos(boolean editarArticulos) {
        this.editarArticulos = editarArticulos;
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
     * @return the genCargoExtra
     */
    public boolean isGenCargoExtra() {
        return genCargoExtra;
    }

    /**
     * @param genCargoExtra
     *            the genCargoExtra to set
     */
    public void setGenCargoExtra(boolean genCargoExtra) {
        this.genCargoExtra = genCargoExtra;
    }

    /**
     * @return the cargosBIBusiness
     */
    public ICargosBIBusiness getCargosBIBusiness() {
        return cargosBIBusiness;
    }

    /**
     * @param cargosBIBusiness
     *            the cargosBIBusiness to set
     */
    public void setCargosBIBusiness(ICargosBIBusiness cargosBIBusiness) {
        this.cargosBIBusiness = cargosBIBusiness;
    }

    /**
     * @return the abonado
     */
    public final AbonadosCCDTO getAbonado() {
        return abonado;
    }

    /**
     * @param abonado
     *            the abonado to set
     */
    public final void setAbonado(AbonadosCCDTO abonado) {
        this.abonado = abonado;
    }

    /**
     * @return the ivAlmacenCCBusiness
     */
    public final IIVAlmacenCCBusiness getIvAlmacenCCBusiness() {
        return ivAlmacenCCBusiness;
    }

    /**
     * @param ivAlmacenCCBusiness
     *            the ivAlmacenCCBusiness to set
     */
    public final void setIvAlmacenCCBusiness(IIVAlmacenCCBusiness ivAlmacenCCBusiness) {
        this.ivAlmacenCCBusiness = ivAlmacenCCBusiness;
    }

    /**
     * @return the ivStocksCCBusiness
     */
    public final IIVStocksCCBusiness getIvStocksCCBusiness() {
        return ivStocksCCBusiness;
    }

    /**
     * @param ivStocksCCBusiness
     *            the ivStocksCCBusiness to set
     */
    public final void setIvStocksCCBusiness(IIVStocksCCBusiness ivStocksCCBusiness) {
        this.ivStocksCCBusiness = ivStocksCCBusiness;
    }

}
