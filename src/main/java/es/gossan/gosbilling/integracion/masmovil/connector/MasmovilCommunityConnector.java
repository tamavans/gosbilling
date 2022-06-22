package es.gossan.gosbilling.integracion.masmovil.connector;

import java.io.Serializable;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.it.masmovil.client.ApiClient;
import es.gossan.it.masmovil.client.api.AuthenticationApi;
import es.gossan.it.masmovil.client.model.AuthenSIdResponse;
import es.gossan.it.masmovil.client.model.LoginRequest;

public class MasmovilCommunityConnector implements Serializable {

    private static final long serialVersionUID = -8261894315344481173L;

    private static final Logger LOGGER = LogManager.getLogger(MasmovilCommunityConnector.class);
    private static final int CONNECTION_TIMEOUT = 60_000 * 15;

    private String url;

    private String user;

    private String passwd;

    private String domain;

    private AuthenSIdResponse authentication = null;

    public MasmovilCommunityConnector(String url, String user, String passwd, String domain) {
        this.url = url;
        this.user = user;
        this.passwd = passwd;
        this.domain = domain;
    }

    public String urlContextService() {
        return url;
    }

    public String getToken() throws BusinessException {
        if (authentication == null)
            loginToken();

        if (authentication == null)
            return null;
        else
            return "Bearer " + authentication.getSessionId();
    }

    private void loginToken() throws BusinessException {
        try {
            authentication = null;

            AuthenticationApi authenticationApi = new AuthenticationApi((new ApiClient()).setBasePath(this.url).setDebugging(true)
                    .setConnectTimeout(CONNECTION_TIMEOUT).setReadTimeout(CONNECTION_TIMEOUT));

            authentication = authenticationApi.loginAPI((new LoginRequest()).username(this.user).password(this.passwd), this.domain);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }
}
