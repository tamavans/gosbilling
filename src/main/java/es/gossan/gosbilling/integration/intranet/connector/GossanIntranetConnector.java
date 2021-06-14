package es.gossan.gosbilling.integration.intranet.connector;

import java.util.HashMap;
import java.util.Map;

import org.apache.http.entity.ContentType;

import es.gossan.core.utils.HTTPUtils;

public class GossanIntranetConnector {

    // private Logger logger = Logger.getLogger(GossanIntranetConnector.class);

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
        header.put("Accept", ContentType.APPLICATION_JSON.toString());
        header.put("Content-Type", ContentType.APPLICATION_JSON.toString());
        header.put(HTTPUtils.AUTH_HEADER.token_id.name(), this.token);
        return header;
    }

    public String urlService() {
        return this.url;
    }

    public String datasourceService() {
        return this.datasource;
    }
}
