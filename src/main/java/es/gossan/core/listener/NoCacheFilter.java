package es.gossan.core.listener;

import java.io.IOException;

import javax.faces.application.ResourceHandler;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.RedirectBusiness;

public class NoCacheFilter implements Filter {

    private static final Logger logger = Logger.getLogger(NoCacheFilter.class);

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        try {
            HttpServletRequest request = (HttpServletRequest) req;

            String url = request.getRequestURL().toString();
            String qs = request.getQueryString();

            RedirectBusiness.setUrl(url, qs, request);

            if (!request.getRequestURI().startsWith(request.getContextPath() + ResourceHandler.RESOURCE_IDENTIFIER)

                    && !StringUtils.contains(request.getRequestURI(), "/gosbilling/css/")
                    && !StringUtils.contains(request.getRequestURI(), "/gosbilling/img/")
                    && !StringUtils.contains(request.getRequestURI(), "/gosbilling/js/")) { // Skip JSF resources
                                                                                            // (CSS/JS/Images/etc)

                HttpServletResponse response = (HttpServletResponse) res;
                response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate"); // HTTP 1.1.
                response.setHeader("Pragma", "no-cache"); // HTTP 1.0.
                response.setDateHeader("Expires", 0); // Proxies.
            }

            chain.doFilter(req, res);
        } catch (Exception ex) {
            logger.error(ex);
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