/**
 * 
 */
package es.gossan.gosbilling.param.sp.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.param.sp.business.IAsignacionesSPBusiness;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerAsignacionesSPBean extends CRUDBean<AsignacionesSPDTO, IAsignacionesSPBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1113923026597116920L;
    private static final Logger log = Logger.getLogger(ManagerAsignacionesSPBean.class);

    private List<SelectItem> spManagers;
    private List<AsignacionesSPDTO> filterValue;

    @Override
    public void init() {
        clean(null);
        setCriteria(new AsignacionesSPDTO());
        getCriteria().setIndVisible(-1);
        setList(new ArrayList<AsignacionesSPDTO>());
        initCombos();
        super.find();
    }

    public void clean(ActionEvent event) {
        if (event != null) {
            FormReset.instance.cleanFields(event);
        }
        setDto(new AsignacionesSPDTO());
        getDto().setVisible(Boolean.TRUE);
        getDto().setManager(new AsignacionesSPDTO());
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
                initCombos();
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
     * prepara el formulario de actualización
     */
    public void prepareModify() {
        super.prepareModify();
        initCombos();
    }

    public String gotracking() {
        if (getSelected() != null) {
            return StaticRed.SEGUIMIENTO + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                    + String.valueOf(getSelected().getId());
        }
        return null;
    }

    /**
     * inicializa el combo de responsables.
     */
    private void initCombos() {
        try {
            spManagers = UtilsEnum.instance.parser2SelectItem(getBusiness().getComboManager(getDto()));
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    @Override
    public Logger getLogger() {
        return log;
    }

    /**
     * @return the spManagers
     */
    public List<SelectItem> getSpManagers() {
        return spManagers;
    }

    /**
     * @param spManagers
     *            the spManagers to set
     */
    public void setSpManagers(List<SelectItem> spManagers) {
        this.spManagers = spManagers;
    }

    /**
     * @return the filterValue
     */
    public List<AsignacionesSPDTO> getFilterValue() {
        return filterValue;
    }

    /**
     * @param filterValue
     *            the filterValue to set
     */
    public void setFilterValue(List<AsignacionesSPDTO> filterValue) {
        this.filterValue = filterValue;
    }

}
