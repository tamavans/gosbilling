package es.gossan.core.bean;

import es.gossan.gosbilling.param.cc.business.Constantes;
import jakarta.faces.context.FacesContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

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
