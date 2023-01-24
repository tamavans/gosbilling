package es.gossan.gosbilling.integracion;

import java.io.IOException;
import java.net.URLEncoder;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.protocol.BasicHttpContext;
import org.apache.http.protocol.HttpContext;
import org.apache.log4j.Logger;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;

public class GosResourcesConn {

    private static final Logger logger = Logger.getLogger(GosResourcesConn.class);
    private String url;
    private IParamGSBusiness paramGSBusiness;

    public void init() {
        ParamGSDTO param = null;

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_EXTERNOS);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }

        if (param != null) {
            url = param.getValor();
            if (StringUtils.isBlank(url)) {
                url = GosSystemEnum.instance.value(GosSystemEnum.SERVICIOS_EXTERNOS);
            }
        }
    }

    public HttpResponse pasoAContabilidad(String mail, Long codCliente, Long codClienteDesde, Long codClienteHasta, Long periodo, String nameFichero,
            Long numFactInterno, boolean esFacturacion) throws Exception {
        if (url == null) {
            logger.error("Parametro nulo!!");
            return null;
        }

        if (esFacturacion) {
            url += "&GetAccounting=true";
        } else {
            url += "&GetCOAccounting=true";
        }

        if (!StringUtils.isBlank(mail)) {
            url += "&MAIL=" + URLEncoder.encode(mail, "UTF-8");
        }

        if (codCliente != null) {
            url += "&CODCLIENTE=" + String.valueOf(codCliente);
        }
        if (codClienteDesde != null) {
            url += "&CODCLIENTEDESDE=" + String.valueOf(codClienteDesde);
        }
        if (codClienteHasta != null) {
            url += "&CODCLIENTEHASTA=" + String.valueOf(codClienteHasta);
        }
        if (periodo != null) {
            url += "&PERIODO=" + String.valueOf(periodo);
        }
        if (nameFichero != null) {
            url += "&NAMEFICHERO=" + URLEncoder.encode(nameFichero, "UTF-8");
        }
        if (numFactInterno != null) {
            url += "&NUMFACTINTERNO=" + numFactInterno;
        }

        if (GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_CONTABILIDAD_FACT_SIM)
                && !GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_CONTABILIDAD_FACT)) {
            url += "&SIMULACION=1";
        }

        HttpPost method = new HttpPost(url);
        HttpContext context = new BasicHttpContext();
        HttpClient client = null;

        if (StringUtils.startsWithIgnoreCase(url.trim(), "https")) {
            client = UtilsEnum.instance.createHTTPSSLClient();
        } else {
            client = new DefaultHttpClient();
        }

        return client.execute(method, context);

    }

    /**
     * Metodo para generar los mensajes de error obtenidos con pasoAContabilidad.<br>
     * Su uso es opcional porque se puede tratar o no la respuesta segun el contexto en el que se invoca.<br>
     * <br>
     * (Considerar pasar a un Utils si se van a incorporar nuevas operaciones.))
     * 
     * @param response
     * @throws UnsupportedOperationException
     * @throws IOException
     */
    public static void showContabilidadMessages(HttpResponse response) throws UnsupportedOperationException, IOException {
        if (response != null) {

            logger.info(response.getEntity().getContent());

            if (response.getStatusLine() == null || response.getStatusLine().getStatusCode() != 200) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_PROC_CONTABLE)));
            }
        } else {
            logger.error("Parametro nulo!!");
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));

        }
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
