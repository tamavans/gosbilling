package es.gossan.gosbilling.incidencias.sp.bean;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.Method;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.utils.GosConnectionException;
import es.gossan.core.utils.GosRuleConnectionException;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class ParteTrabajoBean extends BasicBean {

    private static final long serialVersionUID = -3033219452605812911L;

    private static Logger logger = Logger.getLogger(ParteTrabajoBean.class);

    private IParamGSBusiness paramGSBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    public byte[] obtener(IncidenciasPasosSPDTO dto) throws BusinessException {
        byte[] datos = null;
        ParamGSDTO param = null;
        StringBuilder sbURL = new StringBuilder();

        if (dto == null || dto.getIncidencia() == null || dto.getIncidencia().getId() == null || dto.getIncidencia().getCliente() == null
                || dto.getIncidencia().getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan Parametros");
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
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return datos;
    }

    private byte[] obtenerInforme(StringBuilder sbuild) {
        byte[] datos = null;
        if (sbuild != null) {
            String sURL = sbuild.toString();

            if (!StringUtils.isBlank(sURL)) {
                try {
                    ClassicHttpResponse response = HTTPUtils.client.send(Method.GET, null, sURL, null, null);

                    HTTPUtils.client.validateResponse(response);

                    datos = HTTPUtils.client.readResponseByte(response);
                } catch (GosConnectionException | GosRuleConnectionException ex) {
                    logger.error(ex.getMessage(), ex);
                }
            }
        }
        return datos;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }
}
