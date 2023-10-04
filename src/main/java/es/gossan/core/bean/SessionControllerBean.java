package es.gossan.core.bean;

import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import es.gossan.gosbilling.param.cc.business.Constantes;

public class SessionControllerBean {

    public String redirect() {
        FacesContext fc = FacesContext.getCurrentInstance();
        HttpServletRequest request = (HttpServletRequest) fc.getExternalContext().getRequest();
        if (request.isRequestedSessionIdValid()) {
            HttpSession session = request.getSession(false);
            if (session.getAttribute(Constantes.SessionAttribute.USER_LOGGED) != null)
                return "/user/home.xhtml";
        }
        return null;
    }
}
