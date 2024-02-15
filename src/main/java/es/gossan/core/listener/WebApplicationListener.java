package es.gossan.core.listener;

import java.security.cert.X509Certificate;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.apache.commons.beanutils.ConvertUtils;
import org.apache.commons.beanutils.converters.BooleanConverter;
import org.apache.commons.beanutils.converters.DateConverter;
import org.apache.commons.beanutils.converters.DoubleConverter;
import org.apache.commons.beanutils.converters.FloatConverter;
import org.apache.commons.beanutils.converters.IntegerConverter;
import org.apache.commons.beanutils.converters.LongConverter;
import org.apache.commons.beanutils.converters.StringConverter;
import org.apache.log4j.Logger;

import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.utils.GosSystemEnum;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

public class WebApplicationListener implements ServletContextListener {

    private static final Logger logger = Logger.getLogger(WebApplicationListener.class);

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
    }

    @Override
    public void contextInitialized(ServletContextEvent servletContext) {
        try {
            TrustManager[] trustAllCerts = new TrustManager[] { new X509TrustManager() {
                public X509Certificate[] getAcceptedIssuers() {
                    return null;
                }

                public void checkClientTrusted(X509Certificate[] certs, String authType) {
                    // Trust always
                }

                public void checkServerTrusted(X509Certificate[] certs, String authType) {
                    // Trust always
                }
            } };

            // Install the all-trusting trust manager
            SSLContext sc;

            sc = SSLContext.getInstance("SSL");

            // Create empty HostnameVerifier
            HostnameVerifier hv = new HostnameVerifier() {
                public boolean verify(String arg0, SSLSession arg1) {
                    return true;
                }
            };

            sc.init(null, trustAllCerts, new java.security.SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
            HttpsURLConnection.setDefaultHostnameVerifier(hv);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        // configuración beanutils .copy
        ConvertUtils.register(new DateConverter(null), java.util.Date.class);
        ConvertUtils.register(new LongConverter(null), java.lang.Long.class);
        ConvertUtils.register(new IntegerConverter(null), java.lang.Integer.class);
        ConvertUtils.register(new DoubleConverter(null), java.lang.Double.class);
        ConvertUtils.register(new FloatConverter(null), java.lang.Float.class);
        ConvertUtils.register(new StringConverter(null), java.lang.String.class);
        ConvertUtils.register(new BooleanConverter(null), java.lang.Boolean.class);

        // Almacenamos en el contexto de la aplicación la etiqueta del lenguage para los campos personalizados.
        servletContext.getServletContext().setAttribute(AttributeEnum.GRP_IMPRESION_TAG.name(),
                GosSystemEnum.instance.value(GosSystemEnum.FIELD_CUSTOMER_GRP_IMPRESION));
        servletContext.getServletContext().setAttribute(AttributeEnum.NUM_DIAS_VENC_TAG.name(),
                GosSystemEnum.instance.value(GosSystemEnum.FIELD_CUSTOMER_NUM_DIAS_VENC));
    }

}
