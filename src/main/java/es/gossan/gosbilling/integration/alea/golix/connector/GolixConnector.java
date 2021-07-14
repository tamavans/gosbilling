package es.gossan.gosbilling.integration.alea.golix.connector;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import es.gossan.it.golix.client.ApiClient;
import es.gossan.it.golix.client.api.ControllerRestLoginApi;
import es.gossan.it.golix.client.model.AuthenticationRequest;
import es.gossan.it.golix.client.model.AuthenticationResponse;

public class GolixConnector {

    private static final Logger LOGGER = LogManager.getLogger(GolixConnector.class);

    private String url;

    private String user;

    private String passwd;

    private String token;

    private String perfil;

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
        // Al no tener información de la duración del token inicialmente se genera en cada petición
        loginToken();

        return token;
    }

    private void loginToken() {
        ControllerRestLoginApi controllerRestLoginApi;
        ApiClient apiClient;
        AuthenticationRequest authenticationRequest;
        AuthenticationResponse response;

        try {
            apiClient = new ApiClient();
            apiClient.setBasePath(this.url);
            apiClient.setVerifyingSsl(false);

            controllerRestLoginApi = new ControllerRestLoginApi(apiClient);

            authenticationRequest = new AuthenticationRequest();
            authenticationRequest.setUsername(this.user);
            authenticationRequest.setPassword(this.passwd);

            response = controllerRestLoginApi.createAuthenticationTokenUsingPOST(authenticationRequest);
            token = response.getToken();
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }
}
