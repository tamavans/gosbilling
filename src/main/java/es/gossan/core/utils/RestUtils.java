package es.gossan.core.utils;

import java.util.HashMap;
import java.util.Map;

import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.Method;

/**
 * @deprecated Los métodos de esta clase tendrán que ser migrados a {@link HTTPUtils}
 */
@Deprecated
public enum RestUtils {
    instance;

    public String doRequest(Method method, String url, String token, String data) throws GosConnectionException, GosRuleConnectionException {
        return doRequest(method, HttpHeaders.AUTHORIZATION, url, token, data);
    }

    public String doRequest(Method method, String authorizationheader, String url, String token, String data)
            throws GosConnectionException, GosRuleConnectionException {
        return doRequest(method, authorizationheader, url, token, data, ContentType.APPLICATION_JSON, ContentType.APPLICATION_JSON, null);
    }

    public String doRequest(Method method, String authorizationheader, String url, String token, String data, ContentType contentType,
            ContentType accept) throws GosConnectionException, GosRuleConnectionException {
        return doRequest(method, authorizationheader, url, token, data, contentType, accept, null);
    }

    public String doRequest(Method method, String authorizationheader, String url, String token, String data, ContentType contentType,
            ContentType accept, ContentType dataType) throws GosConnectionException, GosRuleConnectionException {

        Map<String, String> header = new HashMap<>();

        if (token != null)
            header.put(authorizationheader, token);

        header.put(HttpHeaders.ACCEPT, accept.toString());
        header.put(HttpHeaders.CONTENT_TYPE, contentType.toString());

        ClassicHttpResponse responseHTTP = HTTPUtils.client.send(method, header, url, data, dataType);

        HTTPUtils.client.validateResponse(responseHTTP);

        return HTTPUtils.client.readResponse(responseHTTP);
    }
}
