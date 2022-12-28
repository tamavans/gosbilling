package es.gossan.gosbilling.integration.mq.dto.message;

import java.io.Serializable;

import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;

public class MessageDevolucionDTO implements Serializable {

    private static final long serialVersionUID = 3783150595504483620L;

    private DevolucionDTO devolucion;

    public MessageDevolucionDTO() {
        // No es necesario hacer nada
    }

    public DevolucionDTO getDevolucion() {
        return devolucion;
    }

    public void setDevolucion(DevolucionDTO devolucion) {
        this.devolucion = devolucion;
    }
}