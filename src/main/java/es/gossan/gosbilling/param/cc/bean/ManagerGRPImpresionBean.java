package es.gossan.gosbilling.param.cc.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.event.ActionEvent;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.gosbilling.param.cc.business.IGRPImpresionBusiness;
import es.gossan.gosbilling.param.cc.dto.GRPImpresionDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerGRPImpresionBean extends CRUDBean<GRPImpresionDTO, IGRPImpresionBusiness> {

    /**
     * 
     */
    private static final long serialVersionUID = 8962884173260233880L;

    public static final Logger log = Logger.getLogger(ManagerGRPImpresionBean.class);

    private List<GRPImpresionDTO> filterValue;

    @Override
    public void init() {
        setDto(new GRPImpresionDTO());
        getDto().setOrder(null);
        setCriteria(new GRPImpresionDTO());
        setList(new ArrayList<GRPImpresionDTO>());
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
        setDto(new GRPImpresionDTO());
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
                setDto(new GRPImpresionDTO());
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
    public List<GRPImpresionDTO> getFilterValue() {
        return filterValue;
    }

    /**
     * @param filterValue
     *            the filterValue to set
     */
    public void setFilterValue(List<GRPImpresionDTO> filterValue) {
        this.filterValue = filterValue;
    }

}
