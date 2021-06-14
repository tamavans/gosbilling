package es.gossan.gosbilling.integration.be.connector;

import java.io.Serializable;

class AuthenticationResponse implements Serializable {
    private static final long serialVersionUID = -411053449012323070L;

    private String token;

    public AuthenticationResponse() {
    }

    public String getToken() {
        return this.token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
