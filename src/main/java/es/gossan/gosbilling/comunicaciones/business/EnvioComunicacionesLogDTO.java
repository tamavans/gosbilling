package es.gossan.gosbilling.comunicaciones.business;

import java.io.Serializable;

public class EnvioComunicacionesLogDTO implements Serializable {

    private static final long serialVersionUID = -2728038259475337096L;

    private Long codAlarma;
    private Long codCliente;
    private String errorDetail;

    public EnvioComunicacionesLogDTO(Long codAlarma, Long codCliente, String errorDetail) {
        super();
        this.codAlarma = codAlarma;
        this.codCliente = codCliente;
        this.errorDetail = errorDetail;
    }

    public Long getCodAlarma() {
        return codAlarma;
    }

    public void setCodAlarma(Long codAlarma) {
        this.codAlarma = codAlarma;
    }

    public Long getCodCliente() {
        return codCliente;
    }

    public void setCodCliente(Long codCliente) {
        this.codCliente = codCliente;
    }

    public String getErrorDetail() {
        return errorDetail;
    }

    public void setErrorDetail(String errorDetail) {
        this.errorDetail = errorDetail;
    }
}
