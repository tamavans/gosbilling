package es.gossan.core.business;

import java.util.UUID;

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

import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class LoginBusiness {

    private static final Logger logger = Logger.getLogger(LoginBusiness.class);

    private LoginBusiness() {

    }

    public static void login(String username, String pass) throws AuthenticationException {

        authenticate(username, pass);

        loadEnviroment();

        fixSession();
    }

    private static void authenticate(String username, String pass) throws AuthenticationException {

        Authentication request = null;
        Authentication response = null;
        AuthenticationManager authenticationManager = (AuthenticationManager) ContextLoader.getCurrentWebApplicationContext()
                .getBean("authenticationManager");

        if (!StringUtils.isBlank(username) && !StringUtils.isBlank(pass)) {
            try {
                request = new UsernamePasswordAuthenticationToken(username, pass);
                response = authenticationManager.authenticate(request);
                SecurityContextHolder.getContext().setAuthentication(response);
                JSFUtils.instance.setSessionAttribute(Constantes.SessionAttribute.USER_LOGGED, Constantes.ACTIVE);
                logger.info("Inicio de session: " + username + " - IP [" + JSFUtils.instance.getRequestIP() + "]");
            } catch (AuthenticationException e) {
                logger.debug(e.getMessage(), e);
                logger.warn(StringUtils.isBlank(username) ? "Error al validar login usuario sin username" : "Error login usuario - " + username);

                throw e;
            }
        }
    }

    private static void loadEnviroment() {

        GosUser gosUser = JSFUtils.instance.getUser();

        if (gosUser != null) {

            JSFUtils.instance.setSessionAttribute(Constantes.SessionAttribute.USER_NAME, gosUser.getPersonalName());

            String logo = GosSystemEnum.instance.value(GosSystemEnum.LOGO_ + gosUser.getSessionProfile().name().toLowerCase());
            if (StringUtils.isBlank(logo)) {
                logo = GosSystemEnum.instance.value(GosSystemEnum.LOGO_DEFAULT);
            }

            JSFUtils.instance.setSessionAttribute(Constantes.SessionAttribute.USER_LOGO, logo);
            JSFUtils.instance.setSessionAttribute(Constantes.SessionAttribute.NOMBRE_PERFIL, obtenerNombreEmpresa());
            JSFUtils.instance.setSessionAttribute(Constantes.SessionAttribute.HEADER_EXTERNAL_SCRIPT, obtenerHeaderExternalScript());
        }
    }

    private static String obtenerNombreEmpresa() {
        String nombreEmpresa = null;

        try {
            IParamGSBusiness paramGSBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);

            ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_PERFIL);

            if (p != null && !StringUtils.isBlank(p.getValor())) {
                nombreEmpresa = p.getValor();
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }

        return StringUtils.isBlank(nombreEmpresa) ? Constantes.GOSSAN : nombreEmpresa;
    }

    private static String obtenerHeaderExternalScript() {
        String headerExternalScript = null;

        try {
            IParamGSBusiness paramGSBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);

            ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.HEADER_EXTERNAL_SCRIPT);

            if (p != null && !StringUtils.isBlank(p.getValor())) {
                headerExternalScript = p.getValor();
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }

        return headerExternalScript;
    }

    private static void fixSession() {
        String sessionId = UUID.randomUUID().toString();

        HttpServletResponse response = (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();

        response.addCookie(new Cookie(Constantes.SessionAttribute.TRACKING_ID, sessionId));

        JSFUtils.instance.setSessionAttribute(Constantes.SessionAttribute.TRACKING_ID, sessionId);
    }

    public static boolean isUserLogged() {
        return JSFUtils.instance.getSessionAttribute(Constantes.SessionAttribute.USER_LOGGED) != null;
    }
}
