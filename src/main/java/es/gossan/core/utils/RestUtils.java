package es.gossan.core.utils;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;

@Deprecated
public enum RestUtils {
    instance;

    public enum HTTP_METHOD {
        GET, PUT, DELETE, POST
    }

    public enum AUTH_HEADER {
        tokenId, Authorization
    }

    public String doRequest(HTTP_METHOD method, String url, String token, String data) throws Exception {
        return doRequest(method, AUTH_HEADER.Authorization, url, token, data);
    }

    public String doRequest(HTTP_METHOD method, AUTH_HEADER aheader, String url, String token, String data) throws Exception {
        return doRequest(method, aheader, url, token, data, "application/json; charset=utf-8", "application/json; charset=utf-8", null);
    }

    public String doRequest(HTTP_METHOD method, AUTH_HEADER aheader, String url, String token, String data, String contentType, String accept)
            throws Exception {
        return doRequest(method, aheader, url, token, data, contentType, accept, null);
    }

    public String doRequest(HTTP_METHOD method, AUTH_HEADER aheader, String url, String token, String data, String contentType, String accept,
            ContentType dataType) throws Exception {

        String response = null;

        HttpClient httpclient = null;
        if (StringUtils.startsWithIgnoreCase(url, "https")) {
            int p = new URL(url).getPort();
            httpclient = UtilsEnum.instance.createHTTPSSLClient(p > 0 ? p : 443);
        } else {
            httpclient = new DefaultHttpClient();
        }

        HttpRequestBase httpMethod = null;
        switch (method) {
            case POST:
                HttpPost post = new HttpPost(url);
                if (!StringUtils.isBlank(data)) {
                    if (dataType == null) {
                        post.setEntity(new StringEntity(data));
                    } else {
                        post.setEntity(new StringEntity(data, dataType));
                    }
                }
                httpMethod = post;
                break;
            case PUT:
                HttpPut p = new HttpPut(url);
                if (!StringUtils.isBlank(data)) {
                    if (dataType == null) {
                        p.setEntity(new StringEntity(data));
                    } else {
                        p.setEntity(new StringEntity(data, dataType));
                    }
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
        if (token != null)
            httpMethod.addHeader(aheader.name(), token);
        httpMethod.addHeader("Accept", accept);
        httpMethod.addHeader("Content-Type", contentType);

        // Execute the request
        HttpResponse responseHTTP = httpclient.execute(httpMethod);

        if (responseHTTP.getStatusLine().getStatusCode() >= 300) {
            throw new Exception(responseHTTP.getStatusLine().getReasonPhrase());
        }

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

        return response;
    }
}
