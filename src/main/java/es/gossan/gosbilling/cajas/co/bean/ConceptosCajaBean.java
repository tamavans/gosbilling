package es.gossan.gosbilling.cajas.co.bean;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.JSFOutCome;
import es.gossan.gosbilling.cajas.co.business.IConceptosCajaCOBusiness;
import es.gossan.gosbilling.cajas.co.dto.ConceptosCajaCODTO;
import jakarta.faces.event.ActionEvent;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ConceptosCajaBean extends CRUDBean<ConceptosCajaCODTO, IConceptosCajaCOBusiness> {

    /**
     * serail uid
     */
    private static final long serialVersionUID = 5965602921560261117L;
    private static final Logger logger = Logger.getLogger(ConceptosCajaBean.class);

    private boolean visible = false; // indica si es visible el popup de edicion.

    @Override
    public void init() {
        setDto(new ConceptosCajaCODTO());
        setCriteria(new ConceptosCajaCODTO());
        super.typeSearch = MODE_FIND.SEARCH;
    }

    public void saveOrUpdate(ActionEvent evt) {
        super.saveOrUpdate();
    }

    @Override
    public void find() {
        if (this.getCriteria() != null) {
            if (StringUtils.isBlank(this.getCriteria().getName())) {
                this.getCriteria().setName("%");
            } else {
                this.getCriteria().setName("%" + this.getCriteria().getName().trim() + "%");
            }
            super.find();
        }
    }

    public void abrirPopupEdicion(ActionEvent evt) {
        String token = (String) evt.getComponent().getAttributes().get("token");
        if (!StringUtils.isBlank(token) && "save".equalsIgnoreCase(token)) {
            setDto(new ConceptosCajaCODTO());
        } else {
            super.prepareModify();
        }
        visible = true;
    }

    public void cerrar() {
        visible = false;
    }

    @Override
    public void success(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
        switch (ope) {
            case SAVE:
                setDto(new ConceptosCajaCODTO());
                visible = false;
                find();
                setOutcome(JSFOutCome.SUCCESS.name());
                break;
            case UPDATE:
                setDto(new ConceptosCajaCODTO());
                visible = false;
                find();
                break;
            case DELETE:
                setSelected(null);
                find();
                break;

            default:
                break;
        }
    }

    @Override
    public void fail(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
    }

    @Override
    public Logger getLogger() {
        return logger;
    }

    /**
     * @return the visible
     */
    public boolean isVisible() {
        return visible;
    }

    /**
     * @param visible
     *            the visible to set
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

}
