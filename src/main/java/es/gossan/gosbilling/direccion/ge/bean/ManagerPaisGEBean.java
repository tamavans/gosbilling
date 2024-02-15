package es.gossan.gosbilling.direccion.ge.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.event.ActionEvent;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.gosbilling.direccion.ge.business.IPaisGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerPaisGEBean extends CRUDBean<PaisGEDTO, IPaisGEBusiness> {

    public static final Logger log = Logger.getLogger(ManagerPaisGEBean.class);
    /**
     * serial uid.
     */
    private static final long serialVersionUID = 5759494370897734913L;

    private List<PaisGEDTO> filteredValue;

    @Override
    public void init() {
        setDto(new PaisGEDTO());
        getDto().setOrder(null);
        setCriteria(new PaisGEDTO());
        setList(new ArrayList<PaisGEDTO>());
        super.find();
    }

    public void saveOrUpdate() {
        if (getDto().getOrder() != null && getDto().getOrder().intValue() == 0) {
            getDto().setOrder(null);
        }
        super.saveOrUpdate();
    }

    public void clean(ActionEvent event) {
        FormReset.instance.cleanFields(event);
        setDto(new PaisGEDTO());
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
                setDto(new PaisGEDTO());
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
    public List<PaisGEDTO> getFilteredValue() {
        return filteredValue;
    }

    /**
     * @param filteredValue
     *            the filteredValue to set
     */
    public void setFilteredValue(List<PaisGEDTO> filteredValue) {
        this.filteredValue = filteredValue;
    }

}
