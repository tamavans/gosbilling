package es.gossan.gosbilling.integration.alea.golix.connector;

import java.util.Date;
import java.util.GregorianCalendar;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import es.gossan.it.golix.client.Configuration;
import es.gossan.it.golix.client.api.ControllerRestLoginApi;
import es.gossan.it.golix.client.model.AuthenticationRequest;
import es.gossan.it.golix.client.model.AuthenticationResponse;
import es.gossan.it.rest.client.ApiClient;

public class GolixConnector {

    private static final Logger LOGGER = LogManager.getLogger(GolixConnector.class);

    private static final long LIMIT_EXPIRATION = 10800l; // Segundos. Información tomada del proyecto de Golix

    private String url;
    private String user;
    private String passwd;
    private String token;
    private String perfil;
    private Date expiration;

    public GolixConnector(String url, String user, String passwd, String perfil) {
        this.url = url;
        this.user = user;
        this.passwd = passwd;
        this.perfil = perfil;
    }

    public String getUrl() {
        return url;
    }

    public String getPerfil() {
        return perfil;
    }

    public String getToken() {
        if (expiration == null) {
            loginToken();
        } else {
            Date now = new Date();
            GregorianCalendar gc = new GregorianCalendar();
            gc.setTime(expiration);
            gc.add(GregorianCalendar.MINUTE, -5);

            if (now.after(gc.getTime())) {
                loginToken();
            }
        }
        return token;
    }

    private void loginToken() {
        ControllerRestLoginApi controllerRestLoginApi;
        ApiClient apiClient;
        AuthenticationRequest authenticationRequest;
        AuthenticationResponse response;

        try {
            apiClient = Configuration.getDefaultApiClient();
            apiClient.setBasePath(this.url);
            apiClient.setVerifyingSsl(false);

            controllerRestLoginApi = new ControllerRestLoginApi(apiClient);

            authenticationRequest = new AuthenticationRequest();
            authenticationRequest.setUsername(this.user);
            authenticationRequest.setPassword(this.passwd);

            response = controllerRestLoginApi.createAuthenticationTokenUsingPOST(authenticationRequest);
            token = response.getToken();
            expiration = new Date((new Date()).getTime() + LIMIT_EXPIRATION * 1000);
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }
}
