package es.gossan.gosbilling.integration.mq.dto.message;

import java.io.Serializable;

import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;

public class MessageDevolucionDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 3783150595504483620L;

    /**
     * Contador para controlar el número de ejecuciones en caso de fallo
     */
    private int codEjecucion;
    private DevolucionDTO devolucion;

    public MessageDevolucionDTO() {

    }

    public int getCodEjecucion() {
        return codEjecucion;
    }

    public void setCodEjecucion(int codEjecucion) {
        this.codEjecucion = codEjecucion;
    }

    public DevolucionDTO getDevolucion() {
        return devolucion;
    }

    public void setDevolucion(DevolucionDTO devolucion) {
        this.devolucion = devolucion;
    }
}