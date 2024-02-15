/**
 * 
 */
package es.gossan.gosbilling.query.ge.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.event.ActionEvent;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.gosbilling.query.ge.business.ITipoQueryGEBusiness;
import es.gossan.gosbilling.query.ge.dto.TipoQueryGEDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerTipoQueryBean extends CRUDBean<TipoQueryGEDTO, ITipoQueryGEBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2920956548560117845L;

    public static final Logger log = Logger.getLogger(ManagerTipoQueryBean.class);

    private List<TipoQueryGEDTO> filteredValue;

    @Override
    public void init() {
        setDto(new TipoQueryGEDTO());
        setCriteria(new TipoQueryGEDTO());
        setList(new ArrayList<TipoQueryGEDTO>());
        super.find();
    }

    public void clean(ActionEvent event) {
        FormReset.instance.cleanFields(event);
        setDto(new TipoQueryGEDTO());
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
                setDto(new TipoQueryGEDTO());
                find();
                break;

            default:
                break;
        }
    }

    @Override
    public void find() {
        super.find();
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
    public List<TipoQueryGEDTO> getFilteredValue() {
        return filteredValue;
    }

    /**
     * @param filteredValue
     *            the filteredValue to set
     */
    public void setFilteredValue(List<TipoQueryGEDTO> filteredValue) {
        this.filteredValue = filteredValue;
    }

}
