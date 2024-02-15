package es.gossan.core.business;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.gosbilling.param.cc.business.Constantes;
import jakarta.faces.application.ResourceHandler;
import jakarta.servlet.http.HttpServletRequest;

public class RedirectBusiness {

    private static Logger logger = Logger.getLogger(RedirectBusiness.class);

    private RedirectBusiness() {

    }

    public static String getUrl() {
        String urlRedirect = (String) JSFUtils.instance.getSessionAttribute(Constantes.SessionAttribute.URL_REDIRECT);

        if (StringUtils.isNotBlank(urlRedirect)) {
            return urlRedirect;
        }

        return StaticRed.HOME + StaticRed.JSF_STATIC_REDIRECT;
    }

    public static void setUrl(String url, String queryString, HttpServletRequest httpServletRequest) {
        if (!StringUtils.contains(url, ResourceHandler.RESOURCE_IDENTIFIER) //
                && StringUtils.contains(url, "xhtml") //
                && !StringUtils.containsAny(url, "login.xhtml", "index.xhtml", "home.xhtml", "descarga-incidencia.xhtml", "descarga-factura.xhtml",
                        "500.xhtml", "403.xhtml", "login-aad.xhtml")) {

            httpServletRequest.getSession().setAttribute(Constantes.SessionAttribute.URL_REDIRECT,
                    StringUtils.join(StringUtils.substringBetween(url, "/gosbilling", ".xhtml"), StaticRed.JSF_STATIC_REDIRECT, queryString));
        }
    }

    public static void removeUrl() {
        try {
            JSFUtils.instance.removeSessionAttribute(Constantes.SessionAttribute.URL_REDIRECT);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }
}
