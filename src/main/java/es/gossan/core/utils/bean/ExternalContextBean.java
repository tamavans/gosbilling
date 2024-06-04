package es.gossan.core.utils.bean;

import java.util.Collection;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.mapper.ConnectionProfileEnum;
import jakarta.faces.context.FacesContext;
import jakarta.servlet.http.HttpServletRequest;

public abstract class ExternalContextBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 7010936068200471447L;
    private ConnectionProfileEnum sessionWorking;

    protected Object obtenerSpringObject(String name, ConnectionProfileEnum session) {
        // establecer la session de trabajo.
        falseLogin(session);
        // recuperar el dao
        return ContextLoader.getCurrentWebApplicationContext().getBean(name);
    }

    private void falseLogin(ConnectionProfileEnum session) {
        SecurityContextHolder.getContext().setAuthentication(createFakeAutentication(session));
    }

    private Authentication createFakeAutentication(ConnectionProfileEnum session) {
        sessionWorking = session;

        return new Authentication() {

            /**
             * serialuid
             */
            private static final long serialVersionUID = -2589278339584450775L;

            private GosUserDTO gosUser = GosUserDTO.createFakeNoAuthorities(sessionWorking);

            @Override
            public String getName() {
                return gosUser.getUsername();
            }

            @Override
            public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException {
                // No hacemos nada
            }

            @Override
            public boolean isAuthenticated() {
                return true;
            }

            @Override
            public Object getPrincipal() {
                return gosUser;
            }

            @Override
            public Object getDetails() {
                return null;
            }

            @Override
            public Object getCredentials() {
                return gosUser.getAuthorities();
            }

            @Override
            public Collection<? extends GrantedAuthority> getAuthorities() {
                return gosUser.getAuthorities();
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
