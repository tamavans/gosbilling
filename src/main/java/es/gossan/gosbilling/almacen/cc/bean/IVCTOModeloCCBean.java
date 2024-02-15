package es.gossan.gosbilling.almacen.cc.bean;

import java.util.ArrayList;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.gosbilling.almacen.cc.business.IIVCTOModeloCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOModeloCCDTO;
import jakarta.faces.event.ActionEvent;

/**
 * @author jmsanchezmartagon
 * 
 */
public class IVCTOModeloCCBean extends CRUDBean<IVCTOModeloCCDTO, IIVCTOModeloCCBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 775219444016572166L;
    /**
     * log4classs
     */
    public static final Logger log = Logger.getLogger(IVCTOModeloCCBean.class);
    private boolean mode = true;

    @Override
    public void init() {
        setList(new ArrayList<IVCTOModeloCCDTO>());
        clean(null);
        super.find();
    }

    public void clean(ActionEvent event) {
        if (event != null) {
            FormReset.instance.cleanFields(event);
        }
        setDto(new IVCTOModeloCCDTO());
        setCriteria(new IVCTOModeloCCDTO());
        mode = true;
    }

    @Override
    public void prepareModify() {
        super.prepareModify();
        mode = false;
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
                setDto(new IVCTOModeloCCDTO());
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

    public boolean isMode() {
        return mode;
    }

    public void setMode(boolean mode) {
        this.mode = mode;
    }

}
