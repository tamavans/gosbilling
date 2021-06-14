package es.gossan.gosbilling.clientes.cc.bean;

public class IntegrationCustomerInfo {

    private boolean zapi;

    public IntegrationCustomerInfo() {
        zapi = false;
    }

    public boolean isZapi() {
        return zapi;
    }

    public void setZapi(boolean zapi) {
        this.zapi = zapi;
    }

}
