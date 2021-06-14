package es.gossan.gosbilling.integration.mq.dto.message;

import java.io.Serializable;

public class MessagePasoACobrosDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -8423955091579472120L;
    /**
     * Contador para controlar el número de ejecuciones en caso de fallo
     */
    private int codEjecucion;
    private long numFactInterno;

    public MessagePasoACobrosDTO() {

    }

    public int getCodEjecucion() {
        return codEjecucion;
    }

    public void setCodEjecucion(int codEjecucion) {
        this.codEjecucion = codEjecucion;
    }

    public long getNumFactInterno() {
        return numFactInterno;
    }

    public void setNumFactInterno(long numFactInterno) {
        this.numFactInterno = numFactInterno;
    }
}