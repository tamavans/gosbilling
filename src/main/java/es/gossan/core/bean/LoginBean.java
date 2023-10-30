package es.gossan.core.bean;

import java.util.Map.Entry;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.AuthenticationException;

import es.gossan.core.business.LoginBusiness;
import es.gossan.core.business.RedirectBusiness;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.cc.business.Constantes;

public class LoginBean extends BasicBean {

    private static final long serialVersionUID = -6448231868985593953L;

    private boolean authenticationClassicActive;
    private boolean authenticationAADActive;

    private String username;
    private String pass;

    @Override
    public void init() {
        authenticationClassicActive = Boolean.valueOf(GosSystemEnum.instance.value(GosSystemEnum.AUTHENTICATION_CLASSIC_ACTIVE));
        authenticationAADActive = Boolean.valueOf(GosSystemEnum.instance.value(GosSystemEnum.AUTHENTICATION_ADD_ACTIVE));

        if (!StringUtils.isBlank(JSFUtils.instance.getParameter(Constantes.RequestQueryParam.AUTH_ERROR_DETAILS))) {
            setInitFacesMessage(
                    new FacesMessage(FacesMessage.SEVERITY_WARN, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.LOGIN_FAIL_TITLE),
                            JSFUtils.instance.getParameter(Constantes.RequestQueryParam.AUTH_ERROR_DETAILS)));
        }
    }

    public String loginAction() {
        FacesContext fc = FacesContext.getCurrentInstance();

        try {
            loadFromRequest(fc);

            if (LoginBusiness.isUserLogged()) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.LOGIN_FAIL_TITLE),
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.LOGIN_FAIL_ANOTHER_SESSION_OPEN)));
                return null;
            }

            LoginBusiness.login(username, pass);

            JSFUtils.instance.addResponseParam(Constantes.ResponseParam.REDIRECT, true);

            return RedirectBusiness.getUrl();
        } catch (AuthenticationException ex) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.LOGIN_FAIL_TITLE),
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.LOGIN_FAIL_MESSAGE)));
        }

        return null;
    }

    private void loadFromRequest(FacesContext fc) {
        for (Entry<String, String> param : fc.getExternalContext().getRequestParameterMap().entrySet()) {
            if (StringUtils.endsWithIgnoreCase(param.getKey(), "username")) {
                username = param.getValue();
            } else if (StringUtils.endsWithIgnoreCase(param.getKey(), "password")) {
                pass = param.getValue();
            }
        }
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPass() {
        return pass;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

    public boolean isAuthenticationAADActive() {
        return authenticationAADActive;
    }

    public boolean isAuthenticationClassicActive() {
        return authenticationClassicActive;
    }

}
