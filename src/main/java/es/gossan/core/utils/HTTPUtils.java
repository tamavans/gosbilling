package es.gossan.core.utils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.Map.Entry;

import javax.net.ssl.SSLContext;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.classic.methods.HttpDelete;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPatch;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpPut;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.routing.RoutingSupport;
import org.apache.hc.client5.http.socket.ConnectionSocketFactory;
import org.apache.hc.client5.http.socket.PlainConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.core5.http.ClassicHttpRequest;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.HttpException;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.Method;
import org.apache.hc.core5.http.config.Registry;
import org.apache.hc.core5.http.config.RegistryBuilder;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.ssl.SSLContexts;
import org.apache.hc.core5.ssl.TrustStrategy;
import org.apache.hc.core5.util.Timeout;
import org.apache.log4j.Logger;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public enum HTTPUtils {
    client;

    private static final Logger logger = Logger.getLogger(HTTPUtils.class);

    private static final String HTTP_PROTOCOL = "http";
    private static final String HTTPS_PROTOCOL = "https";
    /**
     * En milisegundos.
     */
    private static final int TIMEOUT = 1000 * 60 * 1;

    public ClassicHttpResponse send(Method method, Map<String, String> header, String url, String data, ContentType dataType)
            throws GosConnectionException {
        return send(TIMEOUT, method, header, url, data, dataType);
    }

    /**
     * 
     * @param timeout
     *            En milisegundos.
     */
    public ClassicHttpResponse send(int timeout, Method method, Map<String, String> header, String url, String data, ContentType dataType)
            throws GosConnectionException {
        try {
            StringBuilder sbLog = new StringBuilder()//
                    .append("Request")//
                    .append(" >> Method >> ").append(method)//
                    .append(" >> URL >> ").append(url)//
                    .append(" >> Data >> ").append(data)//
                    .append(" >> Headers >> ").append(header)//
                    .append(" >> DataType >> ").append(dataType)//
                    .append(" >> Timeout >> ").append(timeout);

            logger.info(sbLog.toString());

            HttpClient httpclient = createClient(timeout);

            ClassicHttpRequest httpMethod = null;
            switch (method) {
                case POST:
                    httpMethod = new HttpPost(url);
                    if (!StringUtils.isBlank(data)) {
                        if (dataType != null)
                            httpMethod.setEntity(new StringEntity(data, dataType));
                        else
                            httpMethod.setEntity(new StringEntity(data));
                    }
                    break;
                case PUT:
                    httpMethod = new HttpPut(url);
                    if (!StringUtils.isBlank(data)) {
                        if (dataType != null)
                            httpMethod.setEntity(new StringEntity(data, dataType));
                        else
                            httpMethod.setEntity(new StringEntity(data));
                    }
                    break;
                case DELETE:
                    httpMethod = new HttpDelete(url);
                    if (!StringUtils.isBlank(data)) {
                        if (dataType != null)
                            httpMethod.setEntity(new StringEntity(data, dataType));
                        else
                            httpMethod.setEntity(new StringEntity(data));
                    }
                    break;
                case PATCH:
                    httpMethod = new HttpPatch(url);
                    if (!StringUtils.isBlank(data)) {
                        if (dataType != null)
                            httpMethod.setEntity(new StringEntity(data, dataType));
                        else
                            httpMethod.setEntity(new StringEntity(data));
                    }
                    break;

                default:
                    httpMethod = new HttpGet(url);
                    break;
            }

            if (header != null) {
                for (Entry<String, String> h : header.entrySet()) {
                    httpMethod.addHeader(h.getKey(), h.getValue());
                }
            }

            return httpclient.executeOpen(RoutingSupport.determineHost(httpMethod), httpMethod, null);
        } catch (IOException | HttpException ex) {
            throw new GosConnectionException(ex.getMessage(), ex);
        }
    }

    public byte[] readResponseByte(ClassicHttpResponse response) throws GosConnectionException {
        try {
            HttpEntity entity = response.getEntity();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            try (InputStream is = entity.getContent()) {
                byte[] buffer = new byte[2048];
                int length;
                while ((length = is.read(buffer)) != -1) {
                    baos.write(buffer, 0, length);
                }
            }
            return baos.toByteArray();
        } catch (IOException ex) {
            throw new GosConnectionException(ex.getMessage(), ex);
        }
    }

    /**
     * Lee la respuesta y considerando que el juego de caracteres es UTF-8
     */
    public String readResponse(ClassicHttpResponse response) throws GosConnectionException {
        return readResponse(response, StandardCharsets.UTF_8);
    }

    public String readResponse(ClassicHttpResponse response, Charset charset) throws GosConnectionException {
        try {
            HttpEntity entity = response.getEntity();
            StringBuilder sbuild = new StringBuilder();

            try (InputStream is = entity.getContent()) {
                byte[] buffer = new byte[2048];
                int length;
                while ((length = is.read(buffer)) != -1) {
                    sbuild.append(new String(buffer, 0, length, charset));
                }
            }
            return sbuild.toString();
        } catch (IOException ex) {
            throw new GosConnectionException(ex.getMessage(), ex);
        }
    }

    public <B> B readResponseOtherEntity(ClassicHttpResponse response, ObjectMapper objectMapper, TypeReference<B> typeReference)
            throws GosConnectionException {
        try {
            byte[] data = IOUtils.toByteArray(response.getEntity().getContent());

            if (data != null && data.length > 0) {
                return objectMapper.readValue(data, typeReference);
            } else {
                return null;
            }
        } catch (IllegalStateException | IOException ex) {
            throw new GosConnectionException(ex.getMessage(), ex);
        }
    }

    /**
     * Valida la respuesta generado un error en el caso de que proceda.
     * 
     * @throws GosConnectionException
     *             Si la respuesta nula o HttpStatus es diferente de {@link HttpStatus.SC_OK}, {@link HttpStatus.SC_CREATED},
     *             {@link HttpStatus.SC_ACCEPTED} y {@link HttpStatus.SC_UNPROCESSABLE_ENTITY}
     * @throws GosRuleConnectionException
     *             Si HttpStatus es {@link HttpStatus.SC_UNPROCESSABLE_ENTITY}
     */
    public void validateResponse(ClassicHttpResponse response) throws GosConnectionException, GosRuleConnectionException {
        if (response == null) {
            throw new GosConnectionException("Response null");
        }

        if (response.getCode() == HttpStatus.SC_OK //
                || response.getCode() == HttpStatus.SC_CREATED //
                || response.getCode() == HttpStatus.SC_ACCEPTED) {
            return;
        }

        if (response.getCode() == HttpStatus.SC_UNPROCESSABLE_ENTITY) {
            throw new GosRuleConnectionException(HTTPUtils.client.readResponse(response));
        } else {
            throw new GosConnectionException(String.format("Code %d: %s", response.getCode(), response.getReasonPhrase()));
        }
    }

    public HttpClient createClient() throws GosConnectionException {
        return createClient(TIMEOUT);
    }

    /**
     * 
     * @param timeout
     *            En milisegundos.
     */
    public HttpClient createClient(int timeout) throws GosConnectionException {
        try {
            // accept all....
            TrustStrategy trustStrategy = (cert, authType) -> true;

            SSLContext sslContext = SSLContexts.custom().loadTrustMaterial(trustStrategy).build();

            SSLConnectionSocketFactory sslSocketFactory = new SSLConnectionSocketFactory(sslContext, new NoopHostnameVerifier());

            Registry<ConnectionSocketFactory> socketFactoryRegistry = RegistryBuilder.<ConnectionSocketFactory> create()
                    .register(HTTPS_PROTOCOL, sslSocketFactory).register(HTTP_PROTOCOL, new PlainConnectionSocketFactory()).build();

            PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager(socketFactoryRegistry);

            connectionManager.setDefaultConnectionConfig(ConnectionConfig.custom().setConnectTimeout(Timeout.ofMilliseconds(timeout)).build());

            RequestConfig requestConfig = RequestConfig.custom().setConnectionRequestTimeout(Timeout.ofMilliseconds(timeout)).build();

            return HttpClients.custom().setConnectionManager(connectionManager).setDefaultRequestConfig(requestConfig).build();
        } catch (KeyManagementException | NoSuchAlgorithmException | KeyStoreException ex) {
            throw new GosConnectionException(ex.getMessage(), ex);
        }
    }
}
