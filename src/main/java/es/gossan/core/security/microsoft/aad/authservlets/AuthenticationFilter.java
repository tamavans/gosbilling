// Copyright (c) Microsoft Corporation. All rights reserved.
// Licensed under the MIT License.

package es.gossan.core.security.microsoft.aad.authservlets;

import java.io.IOException;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.security.microsoft.aad.helpers.IdentityContextAdapterServlet;
import es.gossan.core.security.microsoft.aad.helpers.IdentityContextData;
import es.gossan.gosbilling.param.cc.business.Constantes;

/**
 * This class implements filter All incoming requests go through this. This sample uses this filter to redirect unauthorized clients away from
 * protected routes
 */
@WebFilter(filterName = "AuthenticationFilter", urlPatterns = "/*")
public class AuthenticationFilter implements Filter {

    private static Logger logger = Logger.getLogger(AuthenticationFilter.class.getName());

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws ServletException, IOException {
        try {
            HttpServletRequest request = (HttpServletRequest) req;
            HttpServletResponse response = (HttpServletResponse) res;

            // Si existe el atributo en sesión nos hemos autenticado con AAD
            if (request.getSession().getAttribute(Constantes.SessionAttribute.AZURE_ACTIVE_DIRECTORY_ID_TOKEN_CLAIMS) != null) {

                String url = request.getRequestURL().toString();

                IdentityContextData context = new IdentityContextAdapterServlet(request, response).getContext();

                // Cerramos sessión en Spring si no estamos autorizado y no es una de las página no protegidas
                if (!context.getAuthenticated() //
                        && StringUtils.contains(url, "xhtml") //
                        && !StringUtils.containsAny(url, "index.xhtml", "login.xhtml", "error.xhtml", "session.error.xhtml", "403.xhtml",
                                "500.xhtml")) {

                    response.sendRedirect(
                            response.encodeRedirectURL(String.format("%s%s", request.getContextPath(), StaticRed.J_SPRING_SECURITY_LOGOUT)));
                } else {
                    // not a protected route? continue!
                    chain.doFilter(request, response);
                }
            } else {
                // not a protected route? continue!
                chain.doFilter(request, response);
            }
        } catch (Exception ex) {
            logger.log(Level.WARNING, ex.getMessage());
            logger.log(Level.FINEST, Arrays.toString(ex.getStackTrace()));
        }
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // No hacemos nada
    }

    @Override
    public void destroy() {
        // No hacemos nada
    }
}
