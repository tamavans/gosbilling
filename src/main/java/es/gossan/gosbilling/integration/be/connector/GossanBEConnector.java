package es.gossan.gosbilling.integration.be.connector;

import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.Method;
import org.apache.log4j.Logger;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.utils.HTTPUtils;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

public class GossanBEConnector {

    public static final long LIMIT_EXPIRATION = 10800l;
    public static final String SECURITY_KEY = "973ab2b2081ab044a709b2803c38e9c2a364973ab2b2081ab044a709b2803c38e9c2a364973ab2b2081ab044a709b2803c38e9c2a364";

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
        header.put(HttpHeaders.AUTHORIZATION, getToken());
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
            Date exp = Jwts.parser().verifyWith(Keys.hmacShaKeyFor(SECURITY_KEY.getBytes())).build().parseSignedClaims(token).getPayload()
                    .getExpiration();
            Date now = new Date();

            GregorianCalendar gc = new GregorianCalendar();
            gc.setTime(exp);
            gc.add(GregorianCalendar.MINUTE, -2);
            if (now.before(gc.getTime())) {
                return false;
            }
        } catch (ExpiredJwtException e) {
            // No hacemos nada
        } catch (JwtException jwt) {
            logger.warn(jwt.getCause(), jwt);
        }
        return true;
    }

    private void login() {
        try {
            token = null;
            ClassicHttpResponse response = null;

            response = HTTPUtils.client.send(Method.POST, headers(), urlLogin,
                    objectMapper.writeValueAsString(new AuthenticationRequest(this.user, this.passwd)), ContentType.APPLICATION_JSON);

            HTTPUtils.client.validateResponse(response);

            AuthenticationResponse authResponse = HTTPUtils.client.readResponseOtherEntity(response, objectMapper,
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
        header.put(HttpHeaders.ACCEPT, ContentType.APPLICATION_JSON.toString());
        header.put(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());
        return header;
    }

}
