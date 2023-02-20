package es.gossan.gosbilling.integracion;

import java.net.URLEncoder;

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
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.UtilsEnum;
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

    public boolean pasoAContabilidad(String mail, Long codCliente, Long codClienteDesde, Long codClienteHasta, Long periodo, String nameFichero,
            Long numFactInterno, boolean esFacturacion, boolean esSimulacion) throws BusinessException {
        try {
            if (url == null) {
                logger.error("Falta parametro " + FinalParamGSEnum.SERVICIOS_EXTERNOS.getKey());
                return false;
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
                url += "&CODCLIENTE=" + codCliente;
            }
            if (codClienteDesde != null) {
                url += "&CODCLIENTEDESDE=" + codClienteDesde;
            }
            if (codClienteHasta != null) {
                url += "&CODCLIENTEHASTA=" + codClienteHasta;
            }
            if (periodo != null) {
                url += "&PERIODO=" + periodo;
            }
            if (nameFichero != null) {
                url += "&NAMEFICHERO=" + URLEncoder.encode(nameFichero, "UTF-8");
            }
            if (numFactInterno != null) {
                url += "&NUMFACTINTERNO=" + numFactInterno;
            }

            String simulacionValue = (esSimulacion ? "1" : "0");

            // Si el operador no tiene permiso para hacer paso contable real y si el simulado, se fuerza el modo simulacion
            if (GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_CONTABILIDAD_FACT_SIM)
                    && !GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_CONTABILIDAD_FACT)) {
                simulacionValue = "1";
            }

            url += "&SIMULACION=".concat(simulacionValue);

            HttpPost method = new HttpPost(url);
            HttpContext context = new BasicHttpContext();
            HttpClient client = null;

            if (StringUtils.startsWithIgnoreCase(url.trim(), "https")) {
                client = UtilsEnum.instance.createHTTPSSLClient();
            } else {
                client = new DefaultHttpClient();
            }

            HttpResponse response = client.execute(method, context);

            logger.info(response.getEntity().getContent());

            return !(response.getStatusLine() == null || response.getStatusLine().getStatusCode() != 200);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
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
