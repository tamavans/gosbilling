package es.gossan.gosbilling.param.re.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.event.ActionEvent;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.gosbilling.param.re.business.ITipoInformeREBusiness;
import es.gossan.gosbilling.param.re.dto.TipoInformeREDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerTipoInformeREBean extends CRUDBean<TipoInformeREDTO, ITipoInformeREBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1377672390529648857L;

    public static final Logger log = Logger.getLogger(ManagerTipoInformeREBean.class);

    private List<TipoInformeREDTO> filterValue;

    @Override
    public void init() {
        clean(null);
        setCriteria(new TipoInformeREDTO());
        setList(new ArrayList<TipoInformeREDTO>());
        super.find();
    }

    public void clean(ActionEvent event) {
        if (event != null) {
            FormReset.instance.cleanFields(event);
        }
        setDto(new TipoInformeREDTO());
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
                clean(null);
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
    public List<TipoInformeREDTO> getFilterValue() {
        return filterValue;
    }

    /**
     * @param filterValue
     *            the filterValue to set
     */
    public void setFilterValue(List<TipoInformeREDTO> filterValue) {
        this.filterValue = filterValue;
    }

}
