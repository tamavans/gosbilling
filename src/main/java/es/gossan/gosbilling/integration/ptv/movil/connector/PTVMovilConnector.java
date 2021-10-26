package es.gossan.gosbilling.integration.ptv.movil.connector;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import es.gossan.it.telecom.ptv.rest.movil.client.ApiException;
import es.gossan.it.telecom.ptv.rest.movil.client.api.ClienteApi;
import es.gossan.it.telecom.ptv.rest.movil.client.model.ClienteGetClienteResponse;
import es.gossan.it.telecom.ptv.rest.movil.client.model.ClienteGetclienteBody;

public class PTVMovilConnector {

    private static final Logger LOGGER = LogManager.getLogger(PTVMovilConnector.class);

    private String url;
    private String user;
    private String passwd;
    private String token;
    private String contratoProvisional;
    private String contratoOficial;
    private ClienteGetClienteResponse cliente;

    private ClienteApi clienteApi;

    public PTVMovilConnector(String url, String user, String passwd, String token, String contratoProvisional, String contratoOficial) {
        this.url = url;
        this.user = user;
        this.passwd = passwd;
        this.token = token;
        this.contratoProvisional = contratoProvisional;
        this.contratoOficial = contratoOficial;

        clienteApi = new ClienteApi();
        clienteApi.getApiClient().setBasePath(url).setDebugging(true).setVerifyingSsl(false);
    }

    public ClienteGetClienteResponse getCredential() {
        if (cliente == null) {
            requestApiLogin();
        }
        return cliente;
    }

    private void requestApiLogin() {
        try {
            ClienteGetclienteBody clienteGetClienteBody = new ClienteGetclienteBody();
            clienteGetClienteBody.setNif(user);

            cliente = clienteApi.getCliente(clienteGetClienteBody, passwd, user, token);
        } catch (ApiException e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }

    public String getPasswd() {
        return passwd;
    }

    public String getToken() {
        return token;
    }

    public String getContratoProvisional() {
        return contratoProvisional;
    }

    public String getContratoOficial() {
        return contratoOficial;
    }

}
