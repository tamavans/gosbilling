package es.gossan.gosbilling.ge.bean;

import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.ge.business.IMotivosOperGEBusiness;
import es.gossan.gosbilling.ge.dto.MotivosOperEnum;
import es.gossan.gosbilling.ge.dto.MotivosOperGEDTO;

public class ManagerMotivoOperacionBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -3270861747575365771L;

    private static final Logger logger = Logger.getLogger(ManagerMotivoOperacionBean.class);

    private IMotivosOperGEBusiness motivosOperGEBusiness;

    private MotivosOperEnum operacion;
    private String title;
    private MotivosOperGEDTO motivoOperacion;
    private List<MotivosOperGEDTO> listMotivoOperacion = null;
    private MotivosOperGEDTO motivoOperacionSelected = null;

    @Override
    public void init() {
        try {
            String codOperacion = JSFUtils.instance.getParameter(AttributeEnum.COD_OPERACION.name().toLowerCase());

            if (!StringUtils.isBlank(codOperacion)) {

                operacion = MotivosOperEnum.fromValue(Long.parseLong(codOperacion));

                if (operacion != null) {
                    title = UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_GE_MOTIVOS_OPERACION_MANAGER_TITLE + operacion.getValue());

                    clean();
                    cargarListMotivoOperacion();
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void guardar() {
        try {
            if (motivoOperacion.getId() == null) {
                motivosOperGEBusiness.create(motivoOperacion);
            } else {
                motivosOperGEBusiness.modify(motivoOperacion);
            }

            clean();
            cargarListMotivoOperacion();

            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void eliminar() {
        try {
            if (motivoOperacionSelected != null) {
                motivosOperGEBusiness.delete(motivoOperacionSelected);
                motivoOperacionSelected = null;

                cargarListMotivoOperacion();
            }

            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void clean() {
        motivoOperacion = new MotivosOperGEDTO();
        motivoOperacion.setOperacion(operacion);
        motivoOperacion.setVisible(true);
    }

    private void cargarListMotivoOperacion() throws BusinessException, RuleException {
        MotivosOperGEDTO motivoOperacionFind = new MotivosOperGEDTO();

        motivoOperacionFind.setOperacion(operacion);

        listMotivoOperacion = motivosOperGEBusiness.find(motivoOperacionFind);
    }

    public void prepareModify() {
        if (motivoOperacionSelected != null) {
            motivoOperacion = UtilsEnum.instance.clone(motivoOperacionSelected);
            motivoOperacionSelected = null;
        }
    }

    public IMotivosOperGEBusiness getMotivosOperGEBusiness() {
        return motivosOperGEBusiness;
    }

    public void setMotivosOperGEBusiness(IMotivosOperGEBusiness motivosOperGEBusiness) {
        this.motivosOperGEBusiness = motivosOperGEBusiness;
    }

    public MotivosOperGEDTO getMotivoOperacion() {
        return motivoOperacion;
    }

    public void setMotivoOperacion(MotivosOperGEDTO motivoOperacion) {
        this.motivoOperacion = motivoOperacion;
    }

    public List<MotivosOperGEDTO> getListMotivoOperacion() {
        return listMotivoOperacion;
    }

    public void setListMotivoOperacion(List<MotivosOperGEDTO> listMotivoOperacion) {
        this.listMotivoOperacion = listMotivoOperacion;
    }

    public MotivosOperGEDTO getMotivoOperacionSelected() {
        return motivoOperacionSelected;
    }

    public void setMotivoOperacionSelected(MotivosOperGEDTO motivoOperacionSelected) {
        this.motivoOperacionSelected = motivoOperacionSelected;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
