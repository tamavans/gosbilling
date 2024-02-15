package es.gossan.gosbilling.param.sp.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.event.ActionEvent;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.gosbilling.param.sp.business.ITiposSPBusiness;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerTiposSPBean extends CRUDBean<TiposSPDTO, ITiposSPBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1377672390529648857L;

    public static final Logger log = Logger.getLogger(ManagerTiposSPBean.class);

    private List<TiposSPDTO> filterValue;

    @Override
    public void init() {
        setDto(new TiposSPDTO());
        setCriteria(new TiposSPDTO());
        setList(new ArrayList<TiposSPDTO>());
        super.find();
    }

    public void clean(ActionEvent event) {
        FormReset.instance.cleanFields(event);
        setDto(new TiposSPDTO());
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
                setDto(new TiposSPDTO());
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
    public List<TiposSPDTO> getFilterValue() {
        return filterValue;
    }

    /**
     * @param filterValue
     *            the filterValue to set
     */
    public void setFilterValue(List<TiposSPDTO> filterValue) {
        this.filterValue = filterValue;
    }

}
