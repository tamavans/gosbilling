package es.gossan.gosbilling.param.sp.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.event.ActionEvent;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.gosbilling.param.sp.business.IMensajesSPBusiness;
import es.gossan.gosbilling.param.sp.dto.MensajesSPDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerMensajesSPBean extends CRUDBean<MensajesSPDTO, IMensajesSPBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1377672390529648857L;

    public static final Logger logger = Logger.getLogger(ManagerMensajesSPBean.class);

    private List<MensajesSPDTO> filterValue;

    @Override
    public void init() {
        clean(null);
        setCriteria(new MensajesSPDTO());
        setList(new ArrayList<MensajesSPDTO>());
        super.find();
    }

    public void clean(ActionEvent event) {
        if (event != null) {
            FormReset.instance.cleanFields(event);
        }
        setDto(new MensajesSPDTO());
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
        return logger;
    }

    /**
     * @return the filterValue
     */
    public List<MensajesSPDTO> getFilterValue() {
        return filterValue;
    }

    /**
     * @param filterValue
     *            the filterValue to set
     */
    public void setFilterValue(List<MensajesSPDTO> filterValue) {
        this.filterValue = filterValue;
    }

}
