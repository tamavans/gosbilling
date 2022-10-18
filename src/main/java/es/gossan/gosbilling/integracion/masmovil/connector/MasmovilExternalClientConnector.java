package es.gossan.gosbilling.integracion.masmovil.connector;

import java.io.Serializable;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.it.masmovil.externalclient.client.ApiException;
import es.gossan.it.masmovil.externalclient.client.api.AccessApi;
import es.gossan.it.masmovil.externalclient.client.model.LoginRequest;
import es.gossan.it.masmovil.externalclient.client.model.LoginResponse;
import es.gossan.it.masmovil.externalclient.client.model.Request;

public class MasmovilExternalClientConnector implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 5829084254245145192L;

    private String url;
    private String usr;
    private String pwd;
    private String brandId;

    private LoginResponse loginResponse = null;

    public MasmovilExternalClientConnector(String url, String usr, String pwd, String brandId) throws BusinessException {
        this.url = url;
        this.usr = usr;
        this.pwd = pwd;
        this.brandId = brandId;
    }

    public LoginResponse login() throws BusinessException {
        if (isExpired())
            doLogin();

        return loginResponse;
    }

    public void logout() throws BusinessException {
        try {
            if (loginResponse != null) {
                AccessApi accessApi = new AccessApi(url);
                Request request = new Request();
                request.setWsSessionId(loginResponse.getWsSessionId());
                accessApi.logout(request);
            }
        } catch (ApiException apiEx) {
            throw new BusinessException(apiEx.getMessage(), apiEx);
        }
    }

    private boolean isExpired() {
        // La fecha de expiración será un minuto antes
        return loginResponse == null || loginResponse.getExpirationDate().getTime() - (60 * 1000) < System.currentTimeMillis();
    }

    private void doLogin() throws BusinessException {
        try {
            AccessApi accessApi = new AccessApi(url);

            LoginRequest loginRequest = new LoginRequest();

            loginRequest.setUserName(usr);
            loginRequest.setPass(pwd);
            loginRequest.setBrandID(brandId);

            loginResponse = accessApi.login(loginRequest);
        } catch (ApiException apiEx) {
            throw new BusinessException(apiEx.getMessage(), apiEx);
        }
    }

    public String getUrl() {
        return url;
    }
}
