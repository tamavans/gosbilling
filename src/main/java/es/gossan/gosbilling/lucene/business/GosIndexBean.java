package es.gossan.gosbilling.lucene.business;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.utils.UtilsMessagesEnum;

public class GosIndexBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = 8566263369261621456L;

    private static final Logger logger = Logger.getLogger(GosIndexBean.class);

    private IGosLuceneBusiness gosLuceneBusiness;

    @Override
    public void init() {
    }

    public void actionListener(ActionEvent evt) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        try {
            gosLuceneBusiness.indexar();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, "Indexación Finalizada!"));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } finally {
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
    }

    /**
     * @return the gosLuceneBusiness
     */
    public IGosLuceneBusiness getGosLuceneBusiness() {
        return gosLuceneBusiness;
    }

    /**
     * @param gosLuceneBusiness
     *            the gosLuceneBusiness to set
     */
    public void setGosLuceneBusiness(IGosLuceneBusiness gosLuceneBusiness) {
        this.gosLuceneBusiness = gosLuceneBusiness;
    }

}
