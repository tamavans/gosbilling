package es.gossan.gosbilling.almacen.cc.bean;

import java.util.ArrayList;
import java.util.List;

import javax.faces.event.ActionEvent;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.gosbilling.almacen.cc.business.IIVAlmacenCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVAlmacenCCDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerIVAlmacenCCBean extends CRUDBean<IVAlmacenCCDTO, IIVAlmacenCCBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 8304815618093494135L;
    /**
     * log4classs
     */
    public static final Logger log = Logger.getLogger(ManagerIVAlmacenCCBean.class);

    private List<IVAlmacenCCDTO> filterValue;

    @Override
    public void init() {
        setDto(new IVAlmacenCCDTO());
        setCriteria(new IVAlmacenCCDTO());
        setList(new ArrayList<IVAlmacenCCDTO>());
        super.find();
    }

    public void clean(ActionEvent event) {
        FormReset.instance.cleanFields(event);
        setDto(new IVAlmacenCCDTO());
        setCriteria(new IVAlmacenCCDTO());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void success(OPERATIONS ope) {
        switch (ope) {
            case SAVE:
            case UPDATE:
            case DELETE:
                setDto(new IVAlmacenCCDTO());
                find();
                break;

            default:
                break;
        }
    }

    public String prepareCeateOrden() {
        if (getSelected() != null) {
            return StaticRed.CREAR_ORDEN
                    + StaticRed.JSF_STATIC_REDIRECT
                    + AttributeEnum.ALM_ELEMENT.name().toLowerCase()
                    + "="
                    + String.valueOf(getSelected().getId() + StaticRed.AND + AttributeEnum.TIPO_ORDEN_ALMACEN.name().toLowerCase() + "="
                            + String.valueOf(TipoOrdenesEnum.ALMACEN_ALMACEN.getValue()));
        }
        return null;
    }

    public String prepareSearchOrden() {
        if (getSelected() != null) {
            return StaticRed.BUSCAR_ORDEN + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ALM_ELEMENT.name().toLowerCase() + "="
                    + String.valueOf(getSelected().getId());
        }
        return null;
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
        return log;
    }

    /**
     * @return the filterValue
     */
    public List<IVAlmacenCCDTO> getFilterValue() {
        return filterValue;
    }

    /**
     * @param filterValue
     *            the filterValue to set
     */
    public void setFilterValue(List<IVAlmacenCCDTO> filterValue) {
        this.filterValue = filterValue;
    }

}
