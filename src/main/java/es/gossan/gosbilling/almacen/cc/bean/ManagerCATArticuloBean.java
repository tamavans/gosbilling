package es.gossan.gosbilling.almacen.cc.bean;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.gosbilling.almacen.cc.business.IIVCATArticulosCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVCATArticulosCCDTO;
import jakarta.faces.event.ActionEvent;

public class ManagerCATArticuloBean extends CRUDBean<IVCATArticulosCCDTO, IIVCATArticulosCCBusiness> {

    /**
     * serial uid.
     */
    private static final long serialVersionUID = 6244545739660690219L;

    public static final Logger log = Logger.getLogger(ManagerCATArticuloBean.class);

    private List<IVCATArticulosCCDTO> filteredValue;

    @Override
    public void init() {
        setDto(new IVCATArticulosCCDTO());
        getDto().setIndOrden(null);
        setCriteria(new IVCATArticulosCCDTO());
        setList(new ArrayList<IVCATArticulosCCDTO>());
        super.find();
    }

    public void saveOrUpdate() {
        if (getDto().getIndOrden() != null && getDto().getIndOrden().intValue() == 0) {
            getDto().setIndOrden(null);
        }
        super.saveOrUpdate();
    }

    public void clean(ActionEvent event) {
        FormReset.instance.cleanFields(event);
        setDto(new IVCATArticulosCCDTO());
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
                setDto(new IVCATArticulosCCDTO());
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
        return log;
    }

    /**
     * @return the filteredValue
     */
    public List<IVCATArticulosCCDTO> getFilteredValue() {
        return filteredValue;
    }

    /**
     * @param filteredValue
     *            the filteredValue to set
     */
    public void setFilteredValue(List<IVCATArticulosCCDTO> filteredValue) {
        this.filteredValue = filteredValue;
    }

}
