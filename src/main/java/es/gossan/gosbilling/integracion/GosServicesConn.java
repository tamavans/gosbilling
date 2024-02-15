package es.gossan.gosbilling.integracion;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.Method;
import org.apache.log4j.Logger;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.GosConnectionException;
import es.gossan.core.utils.GosRuleConnectionException;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class GosServicesConn {

    public GosServicesConn() {
        // No hacemos nada
    }

    private static Logger logger = Logger.getLogger(GosServicesConn.class);

    private static final String HEADER_TOKEN_ID = "tokenId";

    private IParamGSBusiness paramGSBusiness;

    private String urlService = "";
    private String apiToken = "";
    private ObjectMapper omapper = null;

    public void init() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOSSERVICES_API);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                urlService = param.getValor();
            }
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOSSERVICES_TOKEN);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                apiToken = param.getValor();
            }
            omapper = new ObjectMapper();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    public void readResponseEmpty(ClassicHttpResponse response) throws BusinessException, RuleException {
        try {
            HTTPUtils.client.validateResponse(response);
        } catch (GosConnectionException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (GosRuleConnectionException e) {
            throw new RuleException(e.getMessage(), e);
        }
    }

    public <B> B readResponseOtherEntity(ClassicHttpResponse response, TypeReference<B> typeReference) throws BusinessException, RuleException {
        try {
            HTTPUtils.client.validateResponse(response);
            return HTTPUtils.client.readResponseOtherEntity(response, omapper, typeReference);
        } catch (GosConnectionException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (GosRuleConnectionException e) {
            throw new RuleException(e.getMessage(), e);
        }
    }

    public ClassicHttpResponse sendRequest(Method method, String url, Object dto) throws BusinessException {
        try {
            return HTTPUtils.client.send(method, headers(), urlService() + url, dto != null ? omapper.writeValueAsString(dto) : null,
                    ContentType.APPLICATION_JSON);
        } catch (GosConnectionException | JsonProcessingException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public Map<String, String> headers() {
        Map<String, String> header = new HashMap<>();
        header.put(HttpHeaders.ACCEPT, ContentType.APPLICATION_JSON.toString());
        header.put(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());
        header.put(HEADER_TOKEN_ID, apiToken);
        return header;
    }

    public ObjectMapper mapper() {
        return omapper;
    }

    public String urlService() {
        return urlService;
    }

    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }
}
