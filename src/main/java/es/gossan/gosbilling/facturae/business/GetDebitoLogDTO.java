package es.gossan.gosbilling.facturae.business;

import java.io.Serializable;

public class GetDebitoLogDTO implements Serializable {

    private static final long serialVersionUID = -826426603755045552L;

    private String numFactura;
    private String message;

    public GetDebitoLogDTO(String numFactura, String message) {
        this.numFactura = numFactura;
        this.message = message;
    }

    public String getNumFactura() {
        return numFactura;
    }

    public void setNumFactura(String numFactura) {
        this.numFactura = numFactura;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}