package es.gossan.gosbilling.error.bean;

import javax.faces.context.FacesContext;
import javax.faces.event.ComponentSystemEvent;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import com.sun.faces.context.FacesFileNotFoundException;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mail.business.IMailBusiness;
import es.gossan.core.utils.GosSystemEnum;

public class ErrorInesperado extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 5091576300045101530L;

    private static Logger logger = Logger.getLogger(ErrorInesperado.class);

    private IMailBusiness mailBusiness;

    @Override
    public void init() {
    }

    public void onload(ComponentSystemEvent event) {
        Exception ex = (Exception) JSFUtils.instance.getRequestAttribute("javax.servlet.error.exception");
        if (ex != null) {
            logger.error("############### ERROR NO CONTROLADO ###############");
            FacesContext fc = FacesContext.getCurrentInstance();
            if (fc != null && fc.getViewRoot() != null) {
                logger.error("########################################################################");
                logger.error("########################################################################");
                logger.error("# CLIENTE ID " + String.valueOf(fc.getViewRoot().getClientId()));
                logger.error("# ID " + String.valueOf(fc.getViewRoot().getId()));
                logger.error("# VIEW ID " + String.valueOf(fc.getViewRoot().getViewId()));
                logger.error("# VIEW MAP " + String.valueOf(fc.getViewRoot().getViewMap()));
                logger.error("# VIEW ROOT " + String.valueOf(fc.getViewRoot()));
                logger.error("########################################################################");
                logger.error("########################################################################");
            } else {
                logger.error("FC NULL!!!");
            }
            try {
                logger.error("##");
                logger.error(" sesion valida: "
                        + ((HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest()).isRequestedSessionIdValid());
                logger.error(" path: " + FacesContext.getCurrentInstance().getExternalContext().getRequestServletPath());
                logger.error("##");
            } catch (Exception exc) {
                logger.error(exc.getMessage(), exc);
            }

            try {
                GosUser user = JSFUtils.instance.getUser();
                if (user != null) {
                    logger.error("USUARIO: " + user.getUsername());
                }
            } catch (Throwable e) {
                logger.error("# Error al obtener el usuario.", e);
            }
            logger.error(ex.getMessage(), ex);
            if (!StringUtils.isBlank(GosSystemEnum.instance.value(GosSystemEnum.MAIL_FROM))) {
                if (!(ex instanceof FacesFileNotFoundException)
                        && !(ex instanceof ServletException && ex.getCause() instanceof NullPointerException)) {
                    try {
                        mailBusiness.sendMailError(ex);
                    } catch (MailBusinessException e) {
                        logger.error(ex.getMessage(), ex);
                    }
                }
            }
            try {
                JSFUtils.instance.removeSessionAttribute("urlredirect");
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    /**
     * @return the mailBusiness
     */
    public IMailBusiness getMailBusiness() {
        return mailBusiness;
    }

    /**
     * @param mailBusiness
     *            the mailBusiness to set
     */
    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }

}
