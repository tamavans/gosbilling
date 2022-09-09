package es.gossan.core.bean;

import java.io.Serializable;
import java.util.Map.Entry;
import java.util.UUID;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.ContextLoader;
import org.springframework.web.context.WebApplicationContext;

import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.DigestUtilsEnum;
import es.gossan.core.utils.DigestUtilsEnum.AlgorithmDigest;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

/**
 * valida el login del usuario contra el sistema
 * 
 * @author jmsanchezmartagon
 * 
 */
public class LoginBean implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -2072659719578796015L;
    public static final String USER_LOGGED = "user_logged";
    private static final Logger LOGGER = Logger.getLogger(LoginBean.class);

    private String username;
    private String pass;
    private String localeSelected;

    public String loginAction() {
        FacesContext fc = FacesContext.getCurrentInstance();
        WebApplicationContext springWebContext = ContextLoader.getCurrentWebApplicationContext();
        loadFromRequest(fc);

        if (JSFUtils.instance.getSessionAttribute(USER_LOGGED) == null) {
            boolean authOk = authenticate(springWebContext);
            if (authOk) {

                loadEnviroment(springWebContext);
                JSFUtils.instance.setSessionAttribute(USER_LOGGED, "1");

                fixSession(fc);

                JSFUtils.instance.addResponseParam("redirect", true);

                fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.LOGIN_SUCCESS), username));

                return redirectTo(fc);
            } else {
                fc.addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.LOGIN_FAIL_TITLE),
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.LOGIN_FAIL_MESSAGE)));
            }
        } else {
            fc.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.LOGIN_FAIL_TITLE),
                            "Ya tiene abierta una sesión, cierrela antes de abrir otra."));
        }
        return null;
    }

    private void loadFromRequest(FacesContext fc) {
        for (Entry<String, String> param : fc.getExternalContext().getRequestParameterMap().entrySet()) {
            if (StringUtils.endsWithIgnoreCase(param.getKey(), "username")) {
                username = param.getValue();
            } else if (StringUtils.endsWithIgnoreCase(param.getKey(), "password")) {
                pass = param.getValue();
            } else if (StringUtils.endsWithIgnoreCase(param.getKey(), "language_input")) {
                localeSelected = param.getValue();
            }
        }
    }

    private boolean authenticate(WebApplicationContext springWebContext) {
        boolean success = false;
        Authentication request = null;
        Authentication response = null;
        AuthenticationManager authenticationManager = (AuthenticationManager) springWebContext.getBean("authenticationManager");

        if (!StringUtils.isBlank(username) && !StringUtils.isBlank(pass)) {
            try {
                request = new UsernamePasswordAuthenticationToken(username, pass);
                response = authenticationManager.authenticate(request);
                SecurityContextHolder.getContext().setAuthentication(response);
                JSFUtils.instance.setSessionAttribute(USER_LOGGED, "1");
                LOGGER.info("Inicio de session: " + username + " - IP [" + JSFUtils.instance.getRequestIP() + "]");
                success = true;
            } catch (AuthenticationException e) {
                LOGGER.debug(e.getMessage(), e);
                LOGGER.warn(StringUtils.isBlank(username) ? "Error al validar login usuario sin username" : "Error login usuario - " + username);
                success = false;
            }
        }
        return success;
    }

    private void loadEnviroment(WebApplicationContext springWebContext) {

        LocaleManagerBean localeManager = (LocaleManagerBean) springWebContext.getBean(Constantes.ContextObjectName.LOCALE);
        localeManager.setLocale(localeSelected != null ? Integer.parseInt(localeSelected)
                : Integer.parseInt(GosSystemEnum.instance.value(GosSystemEnum.LANGUAGE_DEF)));
        LOGGER.info("Locale ACTUAL: [" + String.valueOf(localeManager.getLocale()) + "]");
        localeManager.loadLocale(null);
        LOGGER.info("Cargando el locale [" + String.valueOf(localeManager.getLocale()) + "]");

        GosUser gosUser = JSFUtils.instance.getUser();
        if (gosUser != null) {
            gosUser.setDigestPasswd(DigestUtilsEnum.instance.getStringMessageDigest(pass, AlgorithmDigest.SHA1));
            JSFUtils.instance.setSessionAttribute(AttributeEnum.USER_NAME.name().toLowerCase(), gosUser.getPersonalName());
            String logo = GosSystemEnum.instance.value(GosSystemEnum.LOGO_ + gosUser.getSessionProfile().name().toLowerCase());
            if (StringUtils.isBlank(logo)) {
                logo = GosSystemEnum.instance.value(GosSystemEnum.LOGO_DEFAULT);
            }

            JSFUtils.instance.setSessionAttribute(AttributeEnum.USER_LOGO.name().toLowerCase(), logo);
            JSFUtils.instance.setSessionAttribute(AttributeEnum.NOMBRE_PERFIL.name().toLowerCase(), obtenerNombreEmpresa(springWebContext));
            JSFUtils.instance.setSessionAttribute(AttributeEnum.HEADER_EXTERNAL_SCRIPT.name().toLowerCase(), obtenerHeaderExternalScript());
        }

    }

    private void fixSession(FacesContext fc) {
        String sessionId = UUID.randomUUID().toString();

        HttpServletResponse response = (HttpServletResponse) fc.getExternalContext().getResponse();
        Cookie c = new Cookie(Constantes.Cookie.TRACKING_ID, sessionId);
        response.addCookie(c);

        fc.getExternalContext().getSessionMap().put(Constantes.Cookie.TRACKING_ID, sessionId);
    }

    private String obtenerNombreEmpresa(WebApplicationContext springWebContext) {
        String nombreEmpresa = "Gossan";
        try {
            IParamGSBusiness paramGSBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);
            ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_PERFIL);
            if (p != null && !StringUtils.isBlank(p.getValor())) {
                nombreEmpresa = p.getValor();
            }
        } catch (Exception ex) {
            LOGGER.error(ex.getMessage(), ex);
        }
        return StringUtils.isBlank(nombreEmpresa) ? "Gossan" : nombreEmpresa;
    }

    public String redirectTo(FacesContext fc) {
        String urlRedirect = (String) fc.getExternalContext().getSessionMap().get("urlredirect");
        if (StringUtils.isNotBlank(urlRedirect) && !StringUtils.contains(urlRedirect, "login.xhtml")
                && !StringUtils.contains(urlRedirect, "index.xhtml") && !StringUtils.contains(urlRedirect, "home.xhtml")
                && !StringUtils.contains(urlRedirect, "descarga-incidencia.xhtml") && !StringUtils.contains(urlRedirect, "descarga-factura.xhtml")
                && !StringUtils.contains(urlRedirect, "500.xhtml") && !StringUtils.contains(urlRedirect, "403.xhtml")) {
            return urlRedirect;
        }
        return StaticRed.HOME + StaticRed.JSF_STATIC_REDIRECT;
    }

    private String obtenerHeaderExternalScript() {
        String headerExternalScript = null;
        try {
            IParamGSBusiness paramGSBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);
            ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.HEADER_EXTERNAL_SCRIPT);
            if (p != null && !StringUtils.isBlank(p.getValor())) {
                headerExternalScript = p.getValor();
            }
        } catch (Exception ex) {
            LOGGER.error(ex.getMessage(), ex);
        }
        return headerExternalScript;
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

    public String getLocaleSelected() {
        return localeSelected;
    }

    public void setLocaleSelected(String localeSelected) {
        this.localeSelected = localeSelected;
    }

}
