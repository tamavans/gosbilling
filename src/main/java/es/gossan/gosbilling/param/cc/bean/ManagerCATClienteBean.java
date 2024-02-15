package es.gossan.gosbilling.param.cc.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.event.ActionEvent;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.gosbilling.param.cc.business.ICATClienteBusiness;
import es.gossan.gosbilling.param.cc.dto.CATClienteDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerCATClienteBean extends CRUDBean<CATClienteDTO, ICATClienteBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 4159539056200431441L;
    /**
     * log4class
     */
    public static final Logger log = Logger.getLogger(ManagerCATClienteBean.class);

    private List<CATClienteDTO> filteredValue;

    @Override
    public void init() {
        setDto(new CATClienteDTO());
        getDto().setOrder(null);
        setCriteria(new CATClienteDTO());
        setList(new ArrayList<CATClienteDTO>());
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
        setDto(new CATClienteDTO());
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
                setDto(new CATClienteDTO());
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
    public List<CATClienteDTO> getFilteredValue() {
        return filteredValue;
    }

    /**
     * @param filteredValue
     *            the filteredValue to set
     */
    public void setFilteredValue(List<CATClienteDTO> filteredValue) {
        this.filteredValue = filteredValue;
    }

}
