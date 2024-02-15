// Copyright (c) Microsoft Corporation. All rights reserved.
// Licensed under the MIT License.

package es.gossan.core.security.microsoft.aad.authservlets;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.security.microsoft.aad.helpers.AuthException;
import es.gossan.core.security.microsoft.aad.helpers.AuthHelper;
import es.gossan.core.security.microsoft.aad.helpers.IdentityContextAdapterServlet;
import es.gossan.gosbilling.param.cc.business.Constantes;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * This class defines the endpoint for processing the redirect from AAD MSAL Java apps using this sample's paradigm will require this.
 */
@WebServlet(name = "AADRedirectServlet", urlPatterns = "/microsoft/aad/auth/redirect")
public class AADRedirectServlet extends HttpServlet {

    private static final long serialVersionUID = -2681463943343925611L;

    private static Logger logger = Logger.getLogger(AADRedirectServlet.class.getName());

    @Override
    protected void doGet(final HttpServletRequest req, final HttpServletResponse resp) throws ServletException, IOException {
        try {
            logger.log(Level.FINE, "Request has come with params {0}", req.getQueryString());
            IdentityContextAdapterServlet identityContextAdapterServlet = new IdentityContextAdapterServlet(req, resp);

            // Procesamos la respuesta de AAD
            AuthHelper.processAADCallback(identityContextAdapterServlet);

            // Almacenamos en sesión los detalles asociados al token de AAD
            req.getSession().setAttribute(Constantes.SessionAttribute.AZURE_ACTIVE_DIRECTORY_ID_TOKEN_CLAIMS,
                    identityContextAdapterServlet.getContext().getIdTokenClaims());

            // Redireccionamos para realizar la autenficación en Gossan
            resp.sendRedirect(
                    resp.encodeRedirectURL(String.format("%s%s%s", req.getContextPath(), StaticRed.LOGIN_ADD, StaticRed.HTTP_STATIC_REDIRECT)));
        } catch (AuthException ex) {
            logger.log(Level.WARNING, ex.getMessage());
            logger.log(Level.WARNING, Arrays.toString(ex.getStackTrace()));
            logger.log(Level.INFO, "redirecting to error page to display auth error to user.");

            // Establecemos al null en sesión los detalles asociados al token de AAD
            req.getSession().setAttribute(Constantes.SessionAttribute.AZURE_ACTIVE_DIRECTORY_ID_TOKEN_CLAIMS, null);

            // Redireccionamos al index y informámos del error
            redirectError(req, resp, ex);
        } catch (Exception ex) {
            logger.log(Level.WARNING, ex.getMessage());
            logger.log(Level.FINEST, Arrays.toString(ex.getStackTrace()));
            logger.log(Level.INFO, "Detenemos la ejecución.");
        }
    }

    private void redirectError(HttpServletRequest req, HttpServletResponse resp, AuthException ex) {
        try {
            resp.sendRedirect(
                    resp.encodeRedirectURL(String.format("%s%s%s%s=%s", req.getContextPath(), StaticRed.INDEX, StaticRed.HTTP_STATIC_REDIRECT,
                            Constantes.RequestQueryParam.AUTH_ERROR_DETAILS, URLEncoder.encode(ex.getMessage(), StandardCharsets.UTF_8.name()))));
        } catch (Exception e) {
            logger.log(Level.WARNING, ex.getMessage());
            logger.log(Level.FINEST, Arrays.toString(e.getStackTrace()));
            logger.log(Level.INFO, "Detenemos la ejecución.");
        }
    }
}
