package es.gossan.gosbilling.ge.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.ge.business.IProductoGEBusiness;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;

public class ManagerProductBean extends CRUDBean<ProductoGEDTO, IProductoGEBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 7485296254442321601L;

    private static Logger logger = Logger.getLogger(ManagerProductBean.class);

    private List<ProductoGEDTO> filteredValue;

    @Override
    public void init() {
        setDto(new ProductoGEDTO());
        setCriteria(new ProductoGEDTO());
        setList(new ArrayList<ProductoGEDTO>());
        super.find();
    }

    public void saveOrUpdate() {
        if (!StringUtils.isBlank(getDto().getName())) {
            super.saveOrUpdate();
        } else {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_MANAGER_PRODUCT_EMPTY_NAME)));
        }
    }

    public void clean(ActionEvent event) {
        FormReset.instance.cleanFields(event);
        setDto(new ProductoGEDTO());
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
                setDto(new ProductoGEDTO());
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
     * @return the filteredValue
     */
    public List<ProductoGEDTO> getFilteredValue() {
        return filteredValue;
    }

    /**
     * @param filteredValue
     *            the filteredValue to set
     */
    public void setFilteredValue(List<ProductoGEDTO> filteredValue) {
        this.filteredValue = filteredValue;
    }

}
