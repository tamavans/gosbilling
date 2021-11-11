package es.gossan.gosbilling.integration.mq.dto.message;

import java.io.Serializable;

public class MessageAbonadoDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 2989545112160795646L;

    private Long codAbonado;
    private Long domain;
    private Boolean hayCambioPaquete;
    private Boolean hayCambioServicios;

    public Long getCodAbonado() {
        return codAbonado;
    }

    public void setCodAbonado(Long codAbonado) {
        this.codAbonado = codAbonado;
    }

    public Long getDomain() {
        return domain;
    }

    public void setDomain(Long domain) {
        this.domain = domain;
    }

    public Boolean getHayCambioPaquete() {
        return hayCambioPaquete;
    }

    public void setHayCambioPaquete(Boolean hayCambioPaquete) {
        this.hayCambioPaquete = hayCambioPaquete;
    }

    public Boolean getHayCambioServicios() {
        return hayCambioServicios;
    }

    public void setHayCambioServicios(Boolean hayCambioServicios) {
        this.hayCambioServicios = hayCambioServicios;
    }

    public static long getSerialversionuid() {
        return serialVersionUID;
    }

}