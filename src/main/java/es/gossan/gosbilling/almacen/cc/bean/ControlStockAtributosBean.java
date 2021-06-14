package es.gossan.gosbilling.almacen.cc.bean;

import java.util.Arrays;
import java.util.List;

import javax.faces.event.ActionEvent;

import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.almacen.cc.business.IIVStocksAtributosCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVAlmacenCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVOrdenListaCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksAtributosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksCCDTO;

public class ControlStockAtributosBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2953105182857111464L;

    private Logger logger = Logger.getLogger(ControlStockAtributosBean.class);

    private IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness;
    private List<IVStocksAtributosCCDTO> list;
    private IVStocksAtributosCCDTO[] selected;
    private IVOrdenListaCCDTO dto;
    private Boolean mostrar;
    private List<IVStocksAtributosCCDTO> filterValue;

    @Override
    public void init() {
    }

    public void mostrarPopup(IVOrdenListaCCDTO dto) {
        mostrar = true;
        this.dto = dto;
        selected = null;
        filterValue = null;
        try {
            IVStocksAtributosCCDTO filtro = new IVStocksAtributosCCDTO();
            filtro.setCodAtributo(1l);
            filtro.setStock(new IVStocksCCDTO());
            filtro.getStock().setAlmacen(new IVAlmacenCCDTO());
            filtro.getStock().getAlmacen().setId(dto.getOrden().getCodOrigen());
            filtro.getStock().setArticulo(new IVArticulosCCDTO(dto.getArticulo().getId(), null));
            filtro.setLibres(Boolean.TRUE);
            list = ivStocksAtributosCCBusiness.find(filtro);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
        }

        if (dto.getAtributosSeleccionados() != null && !dto.getAtributosSeleccionados().isEmpty()) {
            selected = dto.getAtributosSeleccionados().toArray(new IVStocksAtributosCCDTO[] {});
        }
    }

    public void guardarSeleccion(ActionEvent evt) {
        mostrar = false;
        if (selected != null) {
            dto.setNumUnidades((double) selected.length);
            dto.setAtributosSeleccionados(Arrays.asList(selected));
        } else {
            dto.setNumUnidades(0d);
            dto.setAtributosSeleccionados(null);
        }
    }

    public void cerrar(ActionEvent evt) {
        mostrar = false;
    }

    // getter y setter

    /**
     * @return the selected
     */
    public IVStocksAtributosCCDTO[] getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(IVStocksAtributosCCDTO[] selected) {
        this.selected = selected;
    }

    /**
     * @return the dto
     */
    public IVOrdenListaCCDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(IVOrdenListaCCDTO dto) {
        this.dto = dto;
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
     * @return the mostrar
     */
    public Boolean getMostrar() {
        return mostrar;
    }

    /**
     * @param mostrar
     *            the mostrar to set
     */
    public void setMostrar(Boolean mostrar) {
        this.mostrar = mostrar;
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
     * @return the filterValue
     */
    public final List<IVStocksAtributosCCDTO> getFilterValue() {
        return filterValue;
    }

    /**
     * @param filterValue
     *            the filterValue to set
     */
    public final void setFilterValue(List<IVStocksAtributosCCDTO> filterValue) {
        this.filterValue = filterValue;
    }

}
