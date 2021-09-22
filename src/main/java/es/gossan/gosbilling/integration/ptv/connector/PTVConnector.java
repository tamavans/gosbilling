package es.gossan.gosbilling.integration.ptv.connector;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import es.gossan.it.telecom.ptv.PTVCredentialService;
import es.gossan.it.telecom.ptv.PTVCredentialServiceImpl;
import es.gossan.it.telecom.ptv.model.security.PTVAuth;
import es.gossan.it.telecom.ptv.model.security.PTVCredential;

public class PTVConnector {

    private static final Logger LOGGER = LogManager.getLogger(PTVConnector.class);

    private String url;
    private String httpUsername;
    private String httpPassword;
    private PTVAuth auth;
    private PTVCredential credential;
    private String contrato;

    public PTVConnector(String url, String httpUsername, String httpPassword, String user, String passwd, String token, String contrato) {
        this.url = url;
        this.httpUsername = httpUsername;
        this.httpPassword = httpPassword;
        auth = new PTVAuth(user, passwd, token);
        this.contrato = contrato;
    }

    public PTVCredential getCredential() {
        if (credential == null) {
            loginToken();
        }
        return credential;
    }

    private void loginToken() {
        try {
            PTVCredentialService pTVCredentialServiceImpl = new PTVCredentialServiceImpl(url, httpUsername, httpPassword, auth);

            credential = pTVCredentialServiceImpl.getCredential();

            if (StringUtils.isNotBlank(contrato))
                credential.setContract(contrato);

        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    public String getUrl() {
        return url;
    }

    public PTVAuth getAuth() {
        return auth;
    }

    public String getHttpUsername() {
        return httpUsername;
    }

    public String getHttpPassword() {
        return httpPassword;
    }
}
