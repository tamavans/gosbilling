package es.gossan.gosbilling.integration.be.connector;

import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.entity.ContentType;
import org.apache.log4j.Logger;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.core.utils.HTTPUtils.METHOD;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

public class GossanBEConnector {

    public static final long LIMIT_EXPIRATION = 10800l;
    public static final String SECURITY_KEY = "973ab2b2-81ab-44a7-9b28-3c38e9c2a364";

    private Logger logger = Logger.getLogger(GossanBEConnector.class);

    private ObjectMapper objectMapper = null;
    private final String url;
    private String urlLogin;
    private String user;
    private String passwd;

    private String token;

    public GossanBEConnector(String url, String user, String passwd) {
        this.url = url;
        this.urlLogin = url + "/login";
        this.user = user;
        this.passwd = passwd;
        token = null;
        objectMapper = new ObjectMapper();
    }

    public String urlService() {
        return this.url;
    }

    public Map<String, String> headerWithToken() {
        Map<String, String> header = new HashMap<>();
        header.put(HTTPUtils.AUTH_HEADER.Authorization.name(), getToken());
        return header;
    }

    public String getToken() {
        if (StringUtils.isBlank(token) || isExpired()) {
            login();
        }
        return token;
    }

    private boolean isExpired() {
        try {
            Date exp = Jwts.parser().setSigningKey(SECURITY_KEY).parseClaimsJws(token).getBody().getExpiration();
            Date now = new Date();

            GregorianCalendar gc = new GregorianCalendar();
            gc.setTime(exp);
            gc.add(GregorianCalendar.MINUTE, -2);
            if (now.before(gc.getTime())) {
                return false;
            }
        } catch (JwtException jwt) {
            logger.warn(jwt.getCause(), jwt);
        }
        return true;
    }

    private void login() {
        try {
            token = null;
            HttpResponse response = null;
            try {
                response = HTTPUtils.client.send(METHOD.POST, headers(), urlLogin,
                        objectMapper.writeValueAsString(new AuthenticationRequest(this.user, this.passwd)), ContentType.APPLICATION_JSON);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
            AuthenticationResponse authResponse = HTTPUtils.client.readJsonResponse(response, objectMapper,
                    new TypeReference<AuthenticationResponse>() {
                    });
            if (authResponse != null && !StringUtils.isBlank(authResponse.getToken()))
                token = authResponse.getToken();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }

    }

    private Map<String, String> headers() {
        Map<String, String> header = new HashMap<>();
        header.put("Accept", ContentType.APPLICATION_JSON.toString());
        header.put("Content-Type", ContentType.APPLICATION_JSON.toString());
        // header.put(Constantes.Header.AUTH, token);
        return header;
    }

}
