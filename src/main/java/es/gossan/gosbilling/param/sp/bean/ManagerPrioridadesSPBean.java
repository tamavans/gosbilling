package es.gossan.gosbilling.param.sp.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.event.ActionEvent;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.gosbilling.param.sp.business.IPrioridadesSPBusiness;
import es.gossan.gosbilling.param.sp.dto.PrioridadesSPDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerPrioridadesSPBean extends CRUDBean<PrioridadesSPDTO, IPrioridadesSPBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1377672390529648857L;

    public static final Logger log = Logger.getLogger(ManagerPrioridadesSPBean.class);

    private List<PrioridadesSPDTO> filterValue;

    @Override
    public void init() {
        setDto(new PrioridadesSPDTO());
        getDto().setOrder(null);
        setCriteria(new PrioridadesSPDTO());
        setList(new ArrayList<PrioridadesSPDTO>());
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
        setDto(new PrioridadesSPDTO());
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
                setDto(new PrioridadesSPDTO());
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
     * @return the filterValue
     */
    public List<PrioridadesSPDTO> getFilterValue() {
        return filterValue;
    }

    /**
     * @param filterValue
     *            the filterValue to set
     */
    public void setFilterValue(List<PrioridadesSPDTO> filterValue) {
        this.filterValue = filterValue;
    }

}
