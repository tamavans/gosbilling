package es.gossan.core.business;

import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.Method;
import org.apache.log4j.Logger;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.gosbilling.integration.be.connector.GossanBEConnector;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * @deprecated User {@link GossanBEConnector}
 */
@Deprecated
public enum ManageToken {

    instance;

    private Logger logger = Logger.getLogger(ManageToken.class);
    public static final long LIMIT_EXPIRATION = 10800l;
    public static final String SECURITY_KEY = "973ab2b2081ab044a709b2803c38e9c2a364973ab2b2081ab044a709b2803c38e9c2a364973ab2b2081ab044a709b2803c38e9c2a364";

    private ManageToken() {
    }

    public String getToken(String urlService, String user, String passwd) {
        String token = JSFUtils.instance.getToken();
        if (StringUtils.isBlank(token)) {
            token = loginToken(urlService, user, passwd);
        } else {
            try {
                Date exp = Jwts.parser().verifyWith(Keys.hmacShaKeyFor(SECURITY_KEY.getBytes())).build().parseSignedClaims(token).getPayload()
                        .getExpiration();

                Date now = new Date();
                if (now.after(exp)) {

                    return loginToken(urlService, user, passwd);
                } else {
                    GregorianCalendar gc = new GregorianCalendar();
                    gc.setTime(exp);
                    gc.add(GregorianCalendar.MINUTE, -2);
                    if (now.after(gc.getTime())) {
                        return refreshToken(urlService, token);
                    }
                }
            } catch (JwtException jwt) {
                token = loginToken(urlService, user, passwd);
            }
        }
        return token;
    }

    public String refreshToken(String urlService, String token) {
        String newToken = null;

        Map<String, String> header = new HashMap<>();
        header.put(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());
        header.put(HttpHeaders.AUTHORIZATION, token);
        try {
            ClassicHttpResponse response = HTTPUtils.client.send(Method.GET, header, urlService + "/refresh", StringUtils.EMPTY,
                    ContentType.APPLICATION_JSON);
            if (response != null && response.getCode() == HttpStatus.SC_OK) {
                Map<String, String> map = (new ObjectMapper()).readValue(response.getEntity().getContent(),
                        new TypeReference<HashMap<String, String>>() {
                        });
                if (map != null && map.containsKey("token")) {
                    newToken = map.get("token");
                    JSFUtils.instance.setSessionAttribute("token", newToken);
                }
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return newToken;
    }

    public String loginToken(String urlService, String user, String passwd) {
        String token = null;
        Map<String, String> header = new HashMap<>();
        header.put(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());
        try {
            ClassicHttpResponse response = HTTPUtils.client.send(Method.POST, header, urlService + "/login",
                    "{\"username\":\"" + user + "\", \"password\":\"" + passwd + "\"}", ContentType.APPLICATION_JSON);
            if (response != null && response.getCode() == HttpStatus.SC_OK) {
                Map<String, String> map = (new ObjectMapper()).readValue(response.getEntity().getContent(),
                        new TypeReference<HashMap<String, String>>() {
                        });
                if (map != null && map.containsKey("token")) {
                    token = map.get("token");
                    JSFUtils.instance.setToken(token);
                }
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return token;
    }

}
