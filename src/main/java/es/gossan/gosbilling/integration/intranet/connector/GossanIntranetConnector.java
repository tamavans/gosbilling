package es.gossan.gosbilling.integration.intranet.connector;

import java.util.HashMap;
import java.util.Map;

import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpHeaders;

public class GossanIntranetConnector {

    private static final String HEADER_TOKEN_ID = "token_id";

    private final String url;
    private final String token;
    private final String datasource;

    public GossanIntranetConnector(String url, String token, String datasource) {
        this.url = url;
        this.token = token;
        this.datasource = datasource;
    }

    public Map<String, String> header() {
        Map<String, String> header = new HashMap<>();
        header.put(HttpHeaders.ACCEPT, ContentType.APPLICATION_JSON.toString());
        header.put(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());
        header.put(HEADER_TOKEN_ID, this.token);
        return header;
    }

    public String urlService() {
        return this.url;
    }

    public String datasourceService() {
        return this.datasource;
    }
}
