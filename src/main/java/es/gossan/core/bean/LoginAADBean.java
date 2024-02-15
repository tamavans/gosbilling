package es.gossan.core.bean;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.security.core.AuthenticationException;

import es.gossan.core.business.LoginBusiness;
import es.gossan.core.business.RedirectBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.cc.business.Constantes;

public class LoginAADBean extends BasicBean {

    private static final long serialVersionUID = 6836231477992474794L;

    private static final Logger logger = Logger.getLogger(LoginAADBean.class);

    @Override
    public void init() {
        // No hacemos nada
    }

    public String loginAction() {

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> idTokenClaims = (Map<String, Object>) JSFUtils.instance
                    .getSessionAttribute(Constantes.SessionAttribute.AZURE_ACTIVE_DIRECTORY_ID_TOKEN_CLAIMS);

            if (idTokenClaims == null) {
                return redirectError(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.LOGIN_FAIL_AZURE_ACTIVE_DIRECTORY));
            }

            if (LoginBusiness.isUserLogged()) {
                return redirectError(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.LOGIN_FAIL_ANOTHER_SESSION_OPEN));
            }

            LoginBusiness.login((String) idTokenClaims.get(Constantes.AzureActiveDirectory.PayloadClaims.PREFERRED_USERNAME),
                    Constantes.AzureActiveDirectory.PASS_FAKE);

            return RedirectBusiness.getUrl();
        } catch (AuthenticationException | BusinessException ex) {
            logger.error(ex);
            return redirectError(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.LOGIN_FAIL_AZURE_ACTIVE_DIRECTORY_USER));
        }
    }

    private String redirectError(String message) {
        try {
            return String.format("%s%s&%s=%s", StaticRed.INDEX, StaticRed.JSF_STATIC_REDIRECT, Constantes.RequestQueryParam.AUTH_ERROR_DETAILS,
                    URLEncoder.encode(message, StandardCharsets.UTF_8.name()));
        } catch (UnsupportedEncodingException e) {
            return String.format("%s%s", StaticRed.INDEX, StaticRed.JSF_STATIC_REDIRECT);
        }
    }
}
