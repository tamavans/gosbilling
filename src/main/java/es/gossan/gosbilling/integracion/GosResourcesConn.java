package es.gossan.gosbilling.integracion;

import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;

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
import es.gossan.gosbilling.facturas.bi.bean.TipoDocumentoEnum;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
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

            String params = "";

            if (esFacturacion) {
                params += "&GetAccounting=true";
            } else {
                params += "&GetCOAccounting=true";
            }

            if (!StringUtils.isBlank(mail)) {
                params += "&MAIL=" + URLEncoder.encode(mail, "UTF-8");
            }

            if (codCliente != null) {
                params += "&CODCLIENTE=" + codCliente;
            }
            if (codClienteDesde != null) {
                params += "&CODCLIENTEDESDE=" + codClienteDesde;
            }
            if (codClienteHasta != null) {
                params += "&CODCLIENTEHASTA=" + codClienteHasta;
            }
            if (periodo != null) {
                params += "&PERIODO=" + periodo;
            }
            if (nameFichero != null) {
                params += "&NAMEFICHERO=" + URLEncoder.encode(nameFichero, "UTF-8");
            }
            if (numFactInterno != null) {
                params += "&NUMFACTINTERNO=" + numFactInterno;
            }

            // Si el operador no tiene permiso para hacer paso contable real y si el simulado, se fuerza el modo simulacion
            if (GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_CONTABILIDAD_FACT_SIM)
                    && !GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_CONTABILIDAD_FACT)) {
                esSimulacion = true;
            }

            if (esSimulacion) {
                params += "&SIMULACION=1";
            }

            HttpPost method = new HttpPost(url + params);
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

    /**
     * Hace una llamada a gosresources para realizar el paso contable de la factura.
     * 
     * @param factura
     *            Factura a pasar a contabilidad.<br>
     *            Si es nula no se realiza el paso contable.<br>
     *            Propiedades utilizadas:
     *            <ul>
     *            <li>tipDocum</li>
     *            <li>numFactura</li>
     *            <li>id</li>
     *            </ul>
     * @return Verdadero si se ejecuta con éxito, Falso en caso contrario.
     */
    public boolean pasoAContabilidad(FacturaBIDTO factura) {
        try {
            if (factura != null //
                    && (factura.getTipDocum() == TipoDocumentoEnum.ABONO.getId() //
                            || factura.getTipDocum() == TipoDocumentoEnum.INSTANTANEA.getId() //
                            || factura.getTipDocum() == TipoDocumentoEnum.CICLICA.getId())) {

                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BI_DIR_CONTABLE_ACCOUNTING);
                if (param != null && !StringUtils.isBlank(param.getValor()) && !StringUtils.isBlank(factura.getNumFactura())) {
                    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
                    Date date = new Date(System.currentTimeMillis());

                    return pasoAContabilidad(null, null, null, null, null, factura.getNumFactura() + "_" + formatter.format(date), factura.getId(),
                            true, false);
                }
            }

            return true;
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return false;
        }
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
