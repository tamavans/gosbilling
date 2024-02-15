package es.gossan.gosbilling.seafile.business;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.Method;
import org.apache.log4j.Logger;
import org.codehaus.jackson.map.DeserializationConfig;
import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jackson.map.annotate.JsonSerialize.Inclusion;
import org.codehaus.jackson.type.TypeReference;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.validator.EmailValidator;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.GosConnectionException;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.seafile.dto.RequestSeafileDTO;
import es.gossan.gosbilling.seafile.dto.SeafileDTO;

public class SeafileBusiness implements ISeafileBusiness {

    private static final Logger logger = Logger.getLogger(SeafileBusiness.class);

    public void init() {
        // No hacemos nada
    }

    /**
     * Validar que llegan los parametros minimos
     */
    private void validar(RequestSeafileDTO req) throws BusinessException {
        if (req == null || req.getTokenId() == null || req.getUrlBase() == null || req.getTokenId().trim().length() <= 0
                || req.getUrlBase().trim().length() <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");
        }
    }

    private String doRequest(Method method, String url, String token, String data) throws GosConnectionException {
        String response = null;

        /*
         * https://manual.seafile.com/develop/web_api_v2.1.html#status-codes
         * 
         * 200: OK 201: CREATED 202: ACCEPTED
         */

        Map<String, String> header = new HashMap<>();
        header.put(HttpHeaders.AUTHORIZATION, token);
        header.put(HttpHeaders.ACCEPT, ContentType.APPLICATION_JSON.toString());
        header.put(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());

        ClassicHttpResponse responseHTTP = HTTPUtils.client.send(method, header, url, data, ContentType.APPLICATION_JSON);

        if (responseHTTP == null) {
            throw new GosConnectionException("Response null");
        }

        int status = responseHTTP.getCode();

        if (status != HttpStatus.SC_OK && status != HttpStatus.SC_CREATED && status != HttpStatus.SC_ACCEPTED && status != HttpStatus.SC_NOT_FOUND) {
            throw new GosConnectionException(responseHTTP.getReasonPhrase());
        }

        if (status == HttpStatus.SC_NOT_FOUND) {
            response = "";
        } else {
            response = HTTPUtils.client.readResponse(responseHTTP);
        }

        return response;
    }

    public List<SeafileDTO> listUser(RequestSeafileDTO dto) throws BusinessException {
        validar(dto);
        List<SeafileDTO> list = null;
        String response = null;
        try {
            response = doRequest(Method.GET, dto.getUrlBase(), dto.getTokenId(), null);
            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(DeserializationConfig.Feature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            list = mapper.readValue(response.getBytes(), new TypeReference<List<SeafileDTO>>() {
            });
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return list;
    }

    public SeafileDTO infoUser(RequestSeafileDTO dto) throws BusinessException {
        validar(dto);
        SeafileDTO info = null;
        String response = null;
        try {
            response = doRequest(Method.GET, dto.getUrlBase() + "/" + dto.getDto().getEmail() + "/", dto.getTokenId(), null);
            if (!StringUtils.isBlank(response)) {
                ObjectMapper mapper = new ObjectMapper();
                mapper.configure(DeserializationConfig.Feature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                info = mapper.readValue(response.getBytes(), new TypeReference<SeafileDTO>() {
                });
            } else {
                info = new SeafileDTO();
            }
        } catch (Exception e) {
            logger.error(response);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return info;
    }

    public void createUser(RequestSeafileDTO dto) throws BusinessException, RuleException {
        validar(dto);
        String response = null;

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.SEAFILE)) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan permisos");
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
            response = doRequest(Method.PUT, dto.getUrlBase() + "/" + dto.getDto().getEmail() + "/", dto.getTokenId(),
                    mapper.writeValueAsString(dto.getDto()));

            logger.info(response);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public void modifyUser(RequestSeafileDTO dto) throws BusinessException, RuleException {
        validar(dto);
        String response = null;

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.SEAFILE)) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan permisos");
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

            seafile.setStorage(dto.getDto().getStorage());

            response = doRequest(Method.PUT, dto.getUrlBase() + "/" + dto.getDto().getEmail() + "/", dto.getTokenId(),
                    mapper.writeValueAsString(seafile));

            logger.info(response);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public void deleteUser(RequestSeafileDTO dto) throws BusinessException {
        validar(dto);
        String response = null;

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.SEAFILE)) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan permisos");
        }

        try {
            response = doRequest(Method.DELETE, dto.getUrlBase() + "/" + dto.getDto().getEmail() + "/", dto.getTokenId(), null);
            logger.info(response);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

}
