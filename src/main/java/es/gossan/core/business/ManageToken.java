package es.gossan.core.business;

import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.entity.ContentType;
import org.apache.log4j.Logger;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.core.utils.HTTPUtils.METHOD;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

@Deprecated
public enum ManageToken {

    instance;

    private Logger logger = Logger.getLogger(ManageToken.class);
    public static final long LIMIT_EXPIRATION = 10800l;
    public static final String SECURITY_KEY = "973ab2b2-81ab-44a7-9b28-3c38e9c2a364";

    private ManageToken() {
    }

    public String getToken(String urlService, String user, String passwd) {
        String token = JSFUtils.instance.getToken();
        if (StringUtils.isBlank(token)) {
            token = loginToken(urlService, user, passwd);
        } else {
            try {
                Date exp = Jwts.parser().setSigningKey(SECURITY_KEY).parseClaimsJws(token).getBody().getExpiration();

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
        header.put(HTTPUtils.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());
        header.put(HTTPUtils.AUTH_HEADER.Authorization.name(), token);
        try {
            HttpResponse response = HTTPUtils.client.send(METHOD.GET, header, urlService + "/refresh", StringUtils.EMPTY,
                    ContentType.APPLICATION_JSON);
            if (response != null && response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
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
        header.put(HTTPUtils.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());
        try {
            HttpResponse response = HTTPUtils.client.send(METHOD.POST, header, urlService + "/login",
                    "{\"username\":\"" + user + "\", \"password\":\"" + passwd + "\"}", ContentType.APPLICATION_JSON);
            if (response != null && response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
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
