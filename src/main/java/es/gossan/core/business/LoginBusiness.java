package es.gossan.core.business;

import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.context.ContextLoader;
import org.springframework.web.context.WebApplicationContext;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import jakarta.faces.context.FacesContext;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class LoginBusiness {

    private static final Logger logger = Logger.getLogger(LoginBusiness.class);

    private LoginBusiness() {

    }

    public static void login(String username, String pass) throws AuthenticationException, BusinessException {

        authenticate(username, pass);

        loadEnviroment();

        fixSession();
    }

    private static void authenticate(String username, String pass) throws AuthenticationException, BusinessException {

        Authentication request = null;
        Authentication response = null;
        WebApplicationContext webApplicationContext = getCurrentWebApplicationContext();
        AuthenticationManager authenticationManager = (AuthenticationManager) webApplicationContext.getBean("authenticationManager");
        SecurityContextRepository securityContextRepository = (SecurityContextRepository) webApplicationContext.getBean("securityContextRepository");

        if (!StringUtils.isBlank(username) && !StringUtils.isBlank(pass)) {
            try {
                request = new UsernamePasswordAuthenticationToken(username, pass);
                response = authenticationManager.authenticate(request);
                SecurityContextHolder.getContext().setAuthentication(response);

                // A partir de la versión 6 de Spring hay que guardar el contexto de forma explícita cuando sufra un cambio
                securityContextRepository.saveContext(SecurityContextHolder.getContext(),
                        (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest(),
                        (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse());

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
            IParamGSBusiness paramGSBusiness = (IParamGSBusiness) getCurrentWebApplicationContext()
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
            IParamGSBusiness paramGSBusiness = (IParamGSBusiness) getCurrentWebApplicationContext()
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

    private static WebApplicationContext getCurrentWebApplicationContext() throws BusinessException {
        WebApplicationContext webApplicationContext = ContextLoader.getCurrentWebApplicationContext();

        if (webApplicationContext == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se ha podido obtener currentWebApplicationContext.");

        return webApplicationContext;
    }
}
