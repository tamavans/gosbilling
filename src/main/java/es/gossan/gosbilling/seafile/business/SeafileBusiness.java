package es.gossan.gosbilling.seafile.business;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.log4j.Logger;
import org.codehaus.jackson.map.DeserializationConfig;
import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jackson.map.annotate.JsonSerialize.Inclusion;
import org.codehaus.jackson.type.TypeReference;

import es.gossan.alea.felix.rest.exception.RESTAleaException;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.validator.EmailValidator;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.seafile.dto.RequestSeafileDTO;
import es.gossan.gosbilling.seafile.dto.SeafileDTO;

public class SeafileBusiness implements ISeafileBusiness {

    private static final Logger logger = Logger.getLogger(SeafileBusiness.class);

    private enum HTTP_METHOD {
        GET, PUT, DELETE
    }

    public void init() {

    }

    /**
     * Validar que llegan los parametros minimos
     * 
     * @param req
     * @throws RESTAleaException
     */
    private void validar(RequestSeafileDTO req) throws BusinessException {
        if (req == null || req.getTokenId() == null || req.getUrlBase() == null || req.getTokenId().trim().length() <= 0
                || req.getUrlBase().trim().length() <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
    }

    private String doRequest(HTTP_METHOD method, String url, String token, String data) throws Exception {
        String response = null;

        HttpClient httpclient = null;
        if (StringUtils.startsWithIgnoreCase(url, "https")) {
            httpclient = UtilsEnum.instance.createHTTPSSLClient();
        } else {
            httpclient = new DefaultHttpClient();
        }

        HttpRequestBase httpMethod = null;
        switch (method) {
            case PUT:
                HttpPut p = new HttpPut(url);
                if (!StringUtils.isBlank(data)) {
                    p.setEntity(new StringEntity(data));
                }
                httpMethod = p;
                break;
            case DELETE:
                httpMethod = new HttpDelete(url);
                break;

            default:
                httpMethod = new HttpGet(url);
                break;
        }
        // headers
        httpMethod.addHeader("Authorization", token);
        httpMethod.addHeader("Accept", "application/json; charset=utf-8");
        httpMethod.addHeader("Content-Type", "application/json");

        // Execute the request
        /*
         * https://manual.seafile.com/develop/web_api_v2.1.html#status-codes
         * 
         * 200: OK 201: CREATED 202: ACCEPTED
         */
        HttpResponse responseHTTP = httpclient.execute(httpMethod);
        int status = responseHTTP.getStatusLine().getStatusCode();
        if (status != 200 && status != 201 && status != 202 && status != 404) {
            throw new Exception(responseHTTP.getStatusLine().getReasonPhrase());
        }

        if (status == 404) {
            response = "";
        } else {
            // Get hold of the response entity
            HttpEntity entity = responseHTTP.getEntity();

            StringBuilder sbuild = new StringBuilder();
            try (InputStream is = entity.getContent()) {
                byte[] buffer = new byte[2048];
                int length;
                while ((length = is.read(buffer)) != -1) {
                    sbuild.append(new String(buffer, 0, length));
                }
            } catch (IOException e) {
                throw e;
            }
            response = sbuild.toString();
            logger.error(response);
        }
        return response;
    }

    public List<SeafileDTO> listUser(RequestSeafileDTO dto) throws BusinessException {
        validar(dto);
        List<SeafileDTO> list = null;
        String response = null;
        try {
            response = doRequest(HTTP_METHOD.GET, dto.getUrlBase(), dto.getTokenId(), null);
            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(DeserializationConfig.Feature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            list = mapper.readValue(response.toString().getBytes(), new TypeReference<List<SeafileDTO>>() {
            });
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return list;
    }

    public SeafileDTO infoUser(RequestSeafileDTO dto) throws BusinessException {
        validar(dto);
        SeafileDTO info = null;
        String response = null;
        try {
            response = doRequest(HTTP_METHOD.GET, dto.getUrlBase() + "/" + dto.getDto().getEmail() + "/", dto.getTokenId(), null);
            if (!StringUtils.isBlank(response)) {
                ObjectMapper mapper = new ObjectMapper();
                mapper.configure(DeserializationConfig.Feature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                info = mapper.readValue(response.toString().getBytes(), new TypeReference<SeafileDTO>() {
                });
            } else {
                info = new SeafileDTO();
            }
        } catch (Exception e) {
            logger.error(response.toString());
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return info;
    }

    public void createUser(RequestSeafileDTO dto) throws BusinessException, RuleException {
        validar(dto);
        String response = null;

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.SEAFILE)) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan permisos");
        }

        if (!EmailValidator.getInstance().validarMail(dto.getDto().getEmail())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SEAFILE_BUSINESS_EMAIL_REQUIRED));
        }
        dto.getDto().setPassword(StringUtils.trim(dto.getDto().getPassword()));
        if (StringUtils.length(dto.getDto().getPassword()) != 8) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SEAFILE_BUSINESS_PASS_REQUIRED));
        }

        try {
            dto.getDto().setIs_active(Boolean.TRUE);

            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            response = doRequest(HTTP_METHOD.PUT, dto.getUrlBase() + "/" + dto.getDto().getEmail() + "/", dto.getTokenId(),
                    mapper.writeValueAsString(dto.getDto()));
            // response = doRequest(HTTP_METHOD.PUT, dto.getUrlBase() + "/" + dto.getDto().getEmail() + "/", dto.getTokenId(),
            // "{\"password\":\"" + dto.getDto().getPassword() + "\"}");
            // if (response.toString().indexOf("success") < 0) {
            // throw new RuleException(response);
            // }
            logger.info(response);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    public void modifyUser(RequestSeafileDTO dto) throws BusinessException, RuleException {
        validar(dto);
        String response = null;

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.SEAFILE)) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan permisos");
        }

        if (!EmailValidator.getInstance().validarMail(dto.getDto().getEmail())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SEAFILE_BUSINESS_EMAIL_REQUIRED));
        }

        if (!StringUtils.isBlank(dto.getDto().getPassword()) && StringUtils.length(dto.getDto().getPassword()) != 8) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SEAFILE_BUSINESS_PASS_REQUIRED));
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            SeafileDTO seafile = new SeafileDTO();
            if (!StringUtils.isBlank(dto.getDto().getPassword())) {
                seafile.setPassword(dto.getDto().getPassword());
            }
            // seafile.setIs_active(dto.getDto().getIs_active());
            seafile.setStorage(dto.getDto().getStorage());

            response = doRequest(HTTP_METHOD.PUT, dto.getUrlBase() + "/" + dto.getDto().getEmail() + "/", dto.getTokenId(),
                    mapper.writeValueAsString(seafile));
            // if (response.toString().indexOf("success") < 0) {
            // throw new RuleException(response);
            // }
            logger.info(response);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    public void deleteUser(RequestSeafileDTO dto) throws BusinessException {
        validar(dto);
        String response = null;
        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.SEAFILE)) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan permisos");
        }
        try {
            response = doRequest(HTTP_METHOD.DELETE, dto.getUrlBase() + "/" + dto.getDto().getEmail() + "/", dto.getTokenId(), null);
            // if (response.toString().indexOf("success") < 0) {
            // throw new RuleException(response);
            // }
            logger.info(response);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

}
