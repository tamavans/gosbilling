package es.gossan.gosbilling.param.sp.bean;

import java.util.ArrayList;

import jakarta.faces.event.ActionEvent;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.gosbilling.param.sp.business.IEstadosSPBusiness;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerEstadosSPBean extends CRUDBean<EstadosSPDTO, IEstadosSPBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1377672390529648857L;

    public static final Logger log = Logger.getLogger(ManagerEstadosSPBean.class);

    @Override
    public void init() {
        setDto(new EstadosSPDTO());
        getDto().setOrder(null);
        setCriteria(new EstadosSPDTO());
        setList(new ArrayList<EstadosSPDTO>());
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
        setDto(new EstadosSPDTO());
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
                setDto(new EstadosSPDTO());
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

}
