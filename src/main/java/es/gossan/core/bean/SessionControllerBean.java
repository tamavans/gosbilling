package es.gossan.core.bean;

import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

public class SessionControllerBean {

    public String redirect() {
        FacesContext fc = FacesContext.getCurrentInstance();
        HttpServletRequest request = (HttpServletRequest) fc.getExternalContext().getRequest();
        if (request.isRequestedSessionIdValid()) {
            HttpSession session = (HttpSession) request.getSession(false);
            if (session.getAttribute("user_logged") != null)
                return "/user/home.xhtml";
        }
        return null;
    }
}
