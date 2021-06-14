package es.gossan.gosbilling.provision.pr.bean;

import javax.net.SocketFactory;

import es.gossan.core.mail.utils.DummySSLSocketFactory;
import me.legrange.mikrotik.ApiConnection;
import me.legrange.mikrotik.MikrotikApiException;

public abstract class MikrotikAPIConnection {

    public static ApiConnection connect(String host, int port, boolean ssl) throws MikrotikApiException {
        if (ssl) {
            return ApiConnection.connect(DummySSLSocketFactory.getDefault(), host, port, ApiConnection.DEFAULT_CONNECTION_TIMEOUT);
        } else {
            return ApiConnection.connect(SocketFactory.getDefault(), host, port, ApiConnection.DEFAULT_CONNECTION_TIMEOUT);
        }
    }

}
