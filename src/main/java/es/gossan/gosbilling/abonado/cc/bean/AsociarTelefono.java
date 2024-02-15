package es.gossan.gosbilling.abonado.cc.bean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.almacen.cc.business.IIVArticulosCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVStocksAtributosCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksAtributosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksCCDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

public class AsociarTelefono extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -7129129624236172594L;
    private static final Logger log = Logger.getLogger(AsociarTelefono.class);

    private IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness;
    private IIVArticulosCCBusiness ivArticulosCCBusiness;
    private IParamGSBusiness paramGSBusiness;

    private AbonadosCCDTO abonado = null;
    private AbonadoArticuloCCDTO articulo = null;
    private List<IVStocksAtributosCCDTO> list; // listado de telefonos
    private IVStocksAtributosCCDTO selected;
    private IVStocksAtributosCCDTO selectedRed;// JSF esta enviando el seleted = null cuando no pintamos la tabla, nos obliga a separa en dos campos
    private boolean visible; // indica si está visible el popup
    private List<IVStocksAtributosCCDTO> filterValue;
    private CallBackAction cba;
    private List<IVArticulosCCDTO> articuloSeleccionables = null;
    private Long seleccionado = null;
    private boolean modoReducido = false;
    private String altoDialog = "465";

    @Override
    public void init() {
    }

    public void abrir(AbonadosCCDTO dto, AbonadoArticuloCCDTO articulo, CallBackAction cba) {
        visible = true;
        try {
            this.articulo = articulo;
            this.abonado = dto;
            this.cba = cba;
            selected = null;
            selectedRed = null;
            list = new ArrayList<IVStocksAtributosCCDTO>();

            articuloSeleccionables = ivArticulosCCBusiness.find(new IVArticulosCCDTO().setIdentificadorAbonadoObject(1));

            if (articuloSeleccionables != null && !articuloSeleccionables.isEmpty()) {
                seleccionado = articuloSeleccionables.get(0).getId();
                if (this.articulo != null) {
                    // Modificar obtener telefonos
                    List<IVStocksAtributosCCDTO> elist = ivStocksAtributosCCBusiness
                            .obtenerTelefonos(new IVStocksAtributosCCDTO(new IVStocksCCDTO(null, seleccionado)));
                    if (elist != null && !elist.isEmpty()) {
                        selected = null;
                        selectedRed = null;
                        for (IVStocksAtributosCCDTO item : elist) {
                            if (!StringUtils.equalsIgnoreCase(item.getTxtAtributo(), this.articulo.getRefArticulo())) {
                                list.add(item);
                                if (selected == null)
                                    selected = item;
                                if (selectedRed == null)
                                    selectedRed = item;
                            }
                        }
                    }
                    elist = null;
                }
            }
            ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ASOCIAR_ID_ABONADO_ARTICULO_MODO_REDUCIDO);
            if (p != null && !StringUtils.isBlank(p.getValor())) {
                modoReducido = true;
                altoDialog = "150";
            }
            p = null;
        } catch (BusinessException | RuleException e) {
            log.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void hanldeSelectedItem() {
        if (seleccionado != null) {
            try {
                list = new ArrayList<>();
                List<IVStocksAtributosCCDTO> elist = ivStocksAtributosCCBusiness
                        .obtenerTelefonos(new IVStocksAtributosCCDTO(new IVStocksCCDTO(null, seleccionado)));
                selected = null;
                selectedRed = null;
                if (elist != null && !elist.isEmpty()) {
                    for (IVStocksAtributosCCDTO item : elist) {
                        if (!StringUtils.equalsIgnoreCase(item.getTxtAtributo(), this.articulo.getRefArticulo())) {
                            list.add(item);
                            if (selected == null)
                                selected = item;
                            if (selectedRed == null)
                                selectedRed = item;
                        }
                    }
                }
                elist = null;
            } catch (BusinessException e) {
                log.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
    }

    public void seleccionar(ActionEvent evt) {
        if (selected == null)
            selected = selectedRed;

        if (selected != null && articulo != null) {
            // caso vacío
            articulo.setAbonado(abonado);
            articulo.setArticulo(selected.getStock().getArticulo());
            articulo.setEquipo(selected);
            articulo.setErasable(false);
            articulo.setBaja(false);
            articulo.setFecInst(new Date());
            articulo.setRefArticulo(selected.getTxtAtributo());
            abonado.setTxtTerminal(selected.getTxtAtributo());
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
            visible = false;
            if (cba != null) {
                cba.action();
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_ASOCIAR_TELEFONO_VALIDAR)));
        }

    }

    public void cerrar(ActionEvent evt) {
        visible = false;
    }

    public void cerrar() {
        visible = false;
    }

    /**
     * @return the list
     */
    public List<IVStocksAtributosCCDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<IVStocksAtributosCCDTO> list) {
        this.list = list;
    }

    /**
     * @return the visible
     */
    public boolean isVisible() {
        return visible;
    }

    /**
     * @param visible
     *            the visible to set
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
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
     * @return the selected
     */
    public IVStocksAtributosCCDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(IVStocksAtributosCCDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the filterValue
     */
    public List<IVStocksAtributosCCDTO> getFilterValue() {
        return filterValue;
    }

    /**
     * @param filterValue
     *            the filterValue to set
     */
    public void setFilterValue(List<IVStocksAtributosCCDTO> filterValue) {
        this.filterValue = filterValue;
    }

    public IIVArticulosCCBusiness getIvArticulosCCBusiness() {
        return ivArticulosCCBusiness;
    }

    public void setIvArticulosCCBusiness(IIVArticulosCCBusiness ivArticulosCCBusiness) {
        this.ivArticulosCCBusiness = ivArticulosCCBusiness;
    }

    public List<IVArticulosCCDTO> getArticuloSeleccionables() {
        return articuloSeleccionables;
    }

    public void setArticuloSeleccionables(List<IVArticulosCCDTO> articuloSeleccionables) {
        this.articuloSeleccionables = articuloSeleccionables;
    }

    public Long getSeleccionado() {
        return seleccionado;
    }

    public void setSeleccionado(Long seleccionado) {
        this.seleccionado = seleccionado;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public boolean isModoReducido() {
        return modoReducido;
    }

    public void setModoReducido(boolean modoReducido) {
        this.modoReducido = modoReducido;
    }

    public String getAltoDialog() {
        return altoDialog;
    }

    public void setAltoDialog(String altoDialog) {
        this.altoDialog = altoDialog;
    }

    public IVStocksAtributosCCDTO getSelectedRed() {
        return selectedRed;
    }

    public void setSelectedRed(IVStocksAtributosCCDTO selectedRed) {
        this.selectedRed = selectedRed;
    }

}
