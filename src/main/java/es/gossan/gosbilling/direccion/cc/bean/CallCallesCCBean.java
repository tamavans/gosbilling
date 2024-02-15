package es.gossan.gosbilling.direccion.cc.bean;

import java.util.List;

import jakarta.faces.event.ActionEvent;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.gosbilling.direccion.cc.business.ICallCallesCCBusiness;
import es.gossan.gosbilling.direccion.cc.dto.CallCallesCCDTO;

public class CallCallesCCBean extends CRUDBean<CallCallesCCDTO, ICallCallesCCBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 7882320265300215715L;
    public static final Logger logger = Logger.getLogger(CallCallesCCBean.class);

    private List<CallCallesCCDTO> filteredValue;

    @Override
    public void init() {
        setDto(new CallCallesCCDTO());
        setCriteria(null);
        typeSearch = MODE_FIND.ALL;
        super.find();
    }

    @Override
    public void success(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
        switch (ope) {
            case SAVE:
            case UPDATE:
            case DELETE:
                setDto(new CallCallesCCDTO());
                find();
                break;

            default:
                break;
        }
    }

    @Override
    public void fail(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {

    }

    public void clean(ActionEvent evt) {
        if (evt != null) {
            FormReset.instance.cleanFields(evt);
        }
        setDto(new CallCallesCCDTO());
    }

    @Override
    public Logger getLogger() {
        return logger;
    }

    /**
     * @return the filteredValue
     */
    public List<CallCallesCCDTO> getFilteredValue() {
        return filteredValue;
    }

    /**
     * @param filteredValue
     *            the filteredValue to set
     */
    public void setFilteredValue(List<CallCallesCCDTO> filteredValue) {
        this.filteredValue = filteredValue;
    }

}
