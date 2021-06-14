package es.gossan.core.utils.bean;

import java.util.Collection;

import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletRequest;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.dto.GosUser;
import es.gossan.core.mapper.SessionProfileEnum;

public abstract class ExternalContextBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 7010936068200471447L;
    private SessionProfileEnum sessionWorking;

    protected Object obtenerSpringObject(String name, SessionProfileEnum session) {
        // establecer la session de trabajo.
        falseLogin(session);
        // recuperar el dao
        return ContextLoader.getCurrentWebApplicationContext().getBean(name);
    }

    private void falseLogin(SessionProfileEnum session) {
        SecurityContextHolder.getContext().setAuthentication(createFakeAutentication(session));
    }

    private Authentication createFakeAutentication(SessionProfileEnum session) {
        sessionWorking = session;
        return new Authentication() {

            /**
             * serialuid
             */
            private static final long serialVersionUID = -2589278339584450775L;

            private Object o = new GosUser("system", "", true, false, true, false, ExternalContextBean.this.sessionWorking.name().toLowerCase(),
                    "system", AuthorityUtils.NO_AUTHORITIES);;

            @Override
            public String getName() {
                return "system";
            }

            @Override
            public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException {
            }

            @Override
            public boolean isAuthenticated() {
                return true;
            }

            @Override
            public Object getPrincipal() {
                return o;
            }

            @Override
            public Object getDetails() {
                return null;
            }

            @Override
            public Object getCredentials() {
                return AuthorityUtils.NO_AUTHORITIES;
            }

            @Override
            public Collection<? extends GrantedAuthority> getAuthorities() {
                return null;
            }
        };
    }

    /**
     * @return
     */
    protected String getIP() {
        HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest();
        String ip = request.getHeader("X-FORWARDED-FOR");
        if (ip == null) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
