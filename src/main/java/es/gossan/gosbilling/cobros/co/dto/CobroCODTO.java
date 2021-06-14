package es.gossan.gosbilling.cobros.co.dto;

import java.io.Serializable;

public class CobroCODTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -8035546327548031879L;

    private Long codFormaPago;
    private String emailNotificacion;

    public CobroCODTO() {
    }

    public Long getCodFormaPago() {
        return codFormaPago;
    }

    public void setCodFormaPago(Long codFormaPago) {
        this.codFormaPago = codFormaPago;
    }

    public String getEmailNotificacion() {
        return emailNotificacion;
    }

    public void setEmailNotificacion(String emailNotificacion) {
        this.emailNotificacion = emailNotificacion;
    }

}
