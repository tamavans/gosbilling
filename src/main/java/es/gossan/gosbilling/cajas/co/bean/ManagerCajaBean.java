package es.gossan.gosbilling.cajas.co.bean;

import java.util.List;

import javax.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.JSFOutCome;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cajas.co.business.ICajasCOBusiness;
import es.gossan.gosbilling.cajas.co.business.ICajasUsuariosCOBusiness;
import es.gossan.gosbilling.cajas.co.dto.CajasCODTO;
import es.gossan.gosbilling.cajas.co.dto.CajasUsuariosCODTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerCajaBean extends CRUDBean<CajasCODTO, ICajasCOBusiness> {

    /**
     * serail uid
     */
    private static final long serialVersionUID = 5965602921560261117L;
    private static final Logger logger = Logger.getLogger(ManagerCajaBean.class);

    private boolean visible = false; // indica si es visible el popup de edicion.

    private ICajasUsuariosCOBusiness cajasUsuariosCOBusiness;
    private String message = "";

    @Override
    public void init() {
        setDto(new CajasCODTO());
        setCriteria(new CajasCODTO());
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
            setDto(new CajasCODTO());
        } else {
            super.prepareModify();
        }
        visible = true;
    }

    public void cerrar() {
        visible = false;
    }

    public void comprobarUsuarios(ActionEvent evt) {
        CajasUsuariosCODTO filtro = new CajasUsuariosCODTO();
        List<CajasUsuariosCODTO> list = null;
        message = "";
        try {
            if (getSelected() != null && getSelected().getId() != null) {
                filtro.setCodCaja(getSelected().getId());

                list = cajasUsuariosCOBusiness.find(filtro);
                if (list != null && !list.isEmpty()) {
                    for (CajasUsuariosCODTO usr : list) {
                        message += usr.getTxtUsuario() + ", ";
                    }
                    message = message.substring(0, message.length() - 2);
                    message = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSCAR_CAJA_AVISO_USUARIO_ELIMINAR, getSelected()
                            .getName(), message);
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
        }
    }

    @Override
    public void success(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
        switch (ope) {
            case SAVE:
                setDto(new CajasCODTO());
                visible = false;
                find();
                setOutcome(JSFOutCome.SUCCESS.name());
                break;
            case UPDATE:
                setDto(new CajasCODTO());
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

    /**
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * @param message
     *            the message to set
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * @return the cajasUsuariosCOBusiness
     */
    public ICajasUsuariosCOBusiness getCajasUsuariosCOBusiness() {
        return cajasUsuariosCOBusiness;
    }

    /**
     * @param cajasUsuariosCOBusiness
     *            the cajasUsuariosCOBusiness to set
     */
    public void setCajasUsuariosCOBusiness(ICajasUsuariosCOBusiness cajasUsuariosCOBusiness) {
        this.cajasUsuariosCOBusiness = cajasUsuariosCOBusiness;
    }

}
