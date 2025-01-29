package es.gossan.core.jsf.utils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.PrimeFaces;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.UtilsMessagesEnum;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.application.FacesMessage.Severity;
import jakarta.faces.context.FacesContext;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Clase que facilita el acceso al los atributos y prametros de los ambios request y session
 * 
 * @author jmsanchezmartagon
 * 
 */
public enum JSFUtils {
    instance;

    private static final Logger logger = Logger.getLogger(JSFUtils.class);

    private String contextPATH = "";

    private static final String TOKEN_SESSION = "token.session";

    public String getContextPATH() {
        if (StringUtils.isBlank(contextPATH)) {
            contextPATH = FacesContext.getCurrentInstance().getExternalContext().getRequestContextPath();
        }
        return contextPATH;
    }

    /**
     * Recupera un parametro, si es nulo devuelve cadena vacia.
     * 
     * @param key
     *            clave para recuperar el parÃ¡metro
     * @return valor del parametro.
     */
    public String getParameter(String key) {
        String value = null;

        value = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get(key);
        return (value != null) ? value : "";
    }

    /**
     * AÃ±ade un atributo a la request.
     * 
     * @param key
     *            clave
     * @param o
     *            valor
     */
    public void setRequestAttribute(String key, Object o) {
        FacesContext.getCurrentInstance().getExternalContext().getRequestMap().put(key, o);
    }

    /**
     * Obtiene el valor de un atributo de la request.
     * 
     * @param key
     *            clave del valor a recuperar
     * @return atributo de la request.
     */
    public Object getRequestAttribute(String key) {
        return FacesContext.getCurrentInstance().getExternalContext().getRequestMap().get(key);
    }

    /**
     * Eliminar un atributo de la request.
     * 
     * @param key
     *            clave del valor a eliminar.
     */
    public void removeRequestAttribute(String key) {
        FacesContext.getCurrentInstance().getExternalContext().getRequestMap().remove(key);
    }

    /**
     * Obtiene el valor de un atributo de la request y lo borra.
     * 
     * @param key
     *            clave del valor a recuperar
     * @return atributo de la request.
     */
    public Object getRequestAttributeFree(String key) {
        Object o = getRequestAttribute(key);
        removeRequestAttribute(key);
        return o;
    }

    /**
     * AÃ±ade un atributo a la sesion.
     * 
     * @param key
     *            clave para recuperar el atributo.
     * @param o
     *            valor del atributo
     */
    public void setSessionAttribute(String key, Object o) {
        FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put(key, o);
    }

    /**
     * Obtiene un atributo de la session.
     * 
     * @param key
     *            clave para recuperar el valor
     * @return Devuelve el objeto de la sesion.
     */
    public Object getSessionAttribute(String key) {
        if (FacesContext.getCurrentInstance() != null) {
            return FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get(key);
        } else {
            return null;
        }
    }

    /**
     * Eliminar un atributo de la session.
     * 
     * @param key
     *            clave para recuperar el valor.
     */
    public void removeSessionAttribute(String key) {
        FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove(key);
    }

    /**
     * Obtiene un atributo de la session y lo borra.
     * 
     * @param key
     *            clave para recuperar el valor
     * @return Devuelve el objeto de la sesion.
     */
    public Object getSessionAttributeFree(String key) {
        Object o = null;

        o = FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get(key);
        FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove(key);

        return o;
    }

    public void sessionInvalidate() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
    }

    public String getCookie(String key) {
        try {
            if (StringUtils.isBlank(key)) {
                return null;
            }
            Map<String, Object> cookieMap = FacesContext.getCurrentInstance().getExternalContext().getRequestCookieMap();
            Object o = cookieMap.get(URLEncoder.encode(JSFUtils.instance.getUser().getUsername(), StandardCharsets.UTF_8.toString()) + "#" + key);
            return (o instanceof Cookie) ? ((Cookie) o).getValue() : null;
        } catch (UnsupportedEncodingException e) {
            logger.error(e);
            return null;
        }
    }

    public void setCookie(String key, String value) {
        try {
            if (!StringUtils.isBlank(key)) {
                HttpServletResponse response = (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();
                Cookie c = new Cookie(URLEncoder.encode(JSFUtils.instance.getUser().getUsername(), StandardCharsets.UTF_8.toString()) + "#" + key,
                        value);
                c.setMaxAge(315360000); // algo menos de 10 años
                response.addCookie(c);
            }
        } catch (UnsupportedEncodingException e) {
            logger.error(e);
        }
    }

    /**
     * Devuelve la ip del usuario, si el protocolo no es http no devuelve nada.
     * 
     * @return devuelve la ip del cliente.
     */
    public String getRequestIP() {
        Object o = FacesContext.getCurrentInstance().getExternalContext().getRequest();
        String ip = StringUtils.EMPTY;

        if (o instanceof HttpServletRequest) {
            ip = ((HttpServletRequest) o).getRemoteAddr();
        }
        return ip;
    }

    /**
     * @return Devuelve el usuario autenticado. Si no existe devuelve null.
     * @deprecated Use ContextApp.getUser
     */
    @Deprecated(forRemoval = true, since = "04/06/2024")
    public GosUserDTO getUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof GosUserDTO) {
            return (GosUserDTO) authentication.getPrincipal();
        }
        return null;
    }

    /**
     * @deprecated Use ContextApp.getDomain
     */
    @Deprecated(forRemoval = true, since = "04/06/2024")
    public Optional<DomainDTO> getDomain() {
        GosUserDTO user = getUser();
        if (user != null && user.getDominios() != null && !user.getDominios().isEmpty()) {
            DomainDTO domain = null;
            for (DomainDTO item : user.getDominios()) {
                if (domain == null || item.getDf() != null) {
                    domain = item;
                }
            }
            return Optional.of(domain);
        }
        return Optional.empty();
    }

    /**
     * Devuelve el objeto derivado del proceso de autenticación. Contiene todos los permisos del usuario.
     * 
     * @return objeto perfil de permisos del usuario.
     * @deprecated Use ContextApp.getUserAuthenticated
     */
    @Deprecated(forRemoval = true, since = "04/06/2024")
    public Authentication getUserAuthenticated() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * Busca el locale en la vista actual
     * 
     * @return devuelve el locale de la aplicación.
     */
    public Locale getLocale() {
        if (FacesContext.getCurrentInstance() != null) {
            Locale locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();
            return (locale != null) ? locale : FacesContext.getCurrentInstance().getExternalContext().getRequestLocale();
        } else {
            return null;
        }
    }

    /**
     * Añade un parametro a la respuesta del servidor
     * 
     * @param key
     *            clave del parámetro.
     * @param value
     *            valor.
     */
    public void addResponseParam(String key, Object value) {
        PrimeFaces.current().ajax().addCallbackParam(key, value);
    }

    public void putViewMap(String key, Object obj) {
        FacesContext.getCurrentInstance().getViewRoot().getViewMap().put(key, obj);
    }

    public Object getViewMap(String key) {
        return FacesContext.getCurrentInstance().getViewRoot().getViewMap().get(key);
    }

    public void addMessage(Severity sev, String finalKey) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(sev, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(finalKey)));
    }

    public String getToken() {
        return (String) getSessionAttribute(TOKEN_SESSION);
    }

    public void setToken(String token) {
        setSessionAttribute(TOKEN_SESSION, token);
    }
}
