package es.gossan.gosbilling.incidencias.sp.bean;

import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasAtributosSPBusiness;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasFirmasSPBusiness;
import es.gossan.gosbilling.incidencias.sp.business.IPDARertornoSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.sp.business.IAsignacionesSPBusiness;

public class ParteTrabajoBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -3033219452605812911L;

    private static Logger logger = Logger.getLogger(ParteTrabajoBean.class);

    // private static final String ENCODE = "UTF-8";
    // private static final String PARAM_INCIDENCIA = "INCIDENCIA";
    // private static final String PARAM_NOMAPE = "NOMAPE";
    // private static final String PARAM_DNI = "DNI";
    // private static final String PARAM_FECHA = "FECHA";
    // private static final String PARAM_POB = "POB";
    // private static final String PARAM_DIR = "DIR";
    // private static final String PARAM_DESC = "DESCRIPCIONRow1";
    // private static final String PARAM_FIRMA = "sFirma";
    // private static final String PARAM_CONCEPTO = "CONCEPTORow";
    // private static final String PARAM_IMPORTE = "IMPORTERow";
    // private static final String PARAM_IMPORTE_TOTAL = "IMPORTETOTAL";
    // private static final String PARAM_NOMAPE_REC = "NOMAPE_REC";
    // private static final String PARAM_DNI_REC = "DNI_REC";
    // private static final String PARAM_TECNICO = "TECNICO";

    private IClienteCCBusiness clienteCCBusiness;
    private IIncidenciasFirmasSPBusiness incidenciasFirmasSPBusiness;
    private IPDARertornoSPBusiness pdaRertornoSPBusiness;
    private IIncidenciasAtributosSPBusiness incidenciasAtributosSPBusiness;
    private IAsignacionesSPBusiness asignacionesSPBusiness;

    private IParamGSBusiness paramGSBusiness;

    @Override
    public void init() {
    }

    public byte[] obtener(IncidenciasPasosSPDTO dto) throws BusinessException {
        byte[] datos = null;
        ParamGSDTO param = null;
        StringBuilder sbURL = new StringBuilder();

        if (dto == null || dto.getIncidencia() == null || dto.getIncidencia().getId() == null || dto.getIncidencia().getCliente() == null
                || dto.getIncidencia().getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }
        try {
            if (dto.getTipo() != null && dto.getTipo().getId() != null) {
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.URL_INCIDENCIA_PARTE + String.valueOf(dto.getTipo().getId()));
            }

            if (param == null || StringUtils.isBlank(param.getValor())) {
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.URL_INCIDENCIA_PARTE_DEFAULT);
            }

            if (param != null && !StringUtils.isBlank(param.getValor())) {
                ParamGSDTO urlExternal = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_EXTERNOS);
                if (urlExternal != null && !StringUtils.isBlank(urlExternal.getValor())) {
                    sbURL.append(urlExternal.getValor()).append("&GetPDF=").append(param.getValor()).append("&Cod=")
                            .append(String.valueOf(dto.getIncidencia().getId())).append("&Sec=").append(String.valueOf(dto.getCodSeq()));
                    datos = obtenerInforme(sbURL);
                }
            }

        } catch (BusinessException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (UnsupportedEncodingException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (ClientProtocolException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (IOException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return datos;
    }

    /**
     * @param datos
     * @param surl
     * @return
     * @throws IOException
     * @throws ClientProtocolException
     */
    private byte[] obtenerInforme(StringBuilder sbuild) throws IOException, ClientProtocolException {
        byte[] datos = null;
        if (sbuild != null) {
            String sURL = sbuild.toString();

            if (!StringUtils.isBlank(sURL)) {
                try {
                    HttpClient httpclient = null;
                    if (StringUtils.startsWithIgnoreCase(sURL.toLowerCase().trim(), "https")) {
                        httpclient = UtilsEnum.instance.createHTTPSSLClient();
                    } else {
                        httpclient = new DefaultHttpClient();
                    }
                    // Prepare a request object
                    HttpGet httpget = new HttpGet(sURL.toString());

                    // Execute the request
                    HttpResponse response = httpclient.execute(httpget);

                    // Get hold of the response entity
                    HttpEntity entity = response.getEntity();

                    // If the response does not enclose an entity, there is no need
                    // to worry about connection release
                    if (entity != null) {
                        InputStream instream = entity.getContent();
                        if (instream != null) {
                            datos = IOUtils.toByteArray(instream);
                        }
                    }
                } catch (Exception ex) {
                    logger.error(new BusinessException(ex.getMessage(), ex));
                }
            }
        }
        return datos;
    }

    /**
     * @return the clienteCCBusiness
     */
    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    /**
     * @param clienteCCBusiness
     *            the clienteCCBusiness to set
     */
    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    /**
     * @return the incidenciasFirmasSPBusiness
     */
    public IIncidenciasFirmasSPBusiness getIncidenciasFirmasSPBusiness() {
        return incidenciasFirmasSPBusiness;
    }

    /**
     * @param incidenciasFirmasSPBusiness
     *            the incidenciasFirmasSPBusiness to set
     */
    public void setIncidenciasFirmasSPBusiness(IIncidenciasFirmasSPBusiness incidenciasFirmasSPBusiness) {
        this.incidenciasFirmasSPBusiness = incidenciasFirmasSPBusiness;
    }

    /**
     * @return the pdaRertornoSPBusiness
     */
    public IPDARertornoSPBusiness getPdaRertornoSPBusiness() {
        return pdaRertornoSPBusiness;
    }

    /**
     * @param pdaRertornoSPBusiness
     *            the pdaRertornoSPBusiness to set
     */
    public void setPdaRertornoSPBusiness(IPDARertornoSPBusiness pdaRertornoSPBusiness) {
        this.pdaRertornoSPBusiness = pdaRertornoSPBusiness;
    }

    /**
     * @return the incidenciasAtributosSPBusiness
     */
    public IIncidenciasAtributosSPBusiness getIncidenciasAtributosSPBusiness() {
        return incidenciasAtributosSPBusiness;
    }

    /**
     * @param incidenciasAtributosSPBusiness
     *            the incidenciasAtributosSPBusiness to set
     */
    public void setIncidenciasAtributosSPBusiness(IIncidenciasAtributosSPBusiness incidenciasAtributosSPBusiness) {
        this.incidenciasAtributosSPBusiness = incidenciasAtributosSPBusiness;
    }

    /**
     * @return the asignacionesSPBusiness
     */
    public IAsignacionesSPBusiness getAsignacionesSPBusiness() {
        return asignacionesSPBusiness;
    }

    /**
     * @param asignacionesSPBusiness
     *            the asignacionesSPBusiness to set
     */
    public void setAsignacionesSPBusiness(IAsignacionesSPBusiness asignacionesSPBusiness) {
        this.asignacionesSPBusiness = asignacionesSPBusiness;
    }

    /**
     * @return the paramGSBusiness
     */
    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }
}
