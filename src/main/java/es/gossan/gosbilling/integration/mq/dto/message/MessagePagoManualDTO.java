package es.gossan.gosbilling.integration.mq.dto.message;

import java.io.Serializable;

import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.cobros.co.dto.CollectionsCODTO;

public class MessagePagoManualDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 6788885700789137080L;

    /**
     * Contador para controlar el número de ejecuciones en caso de fallo
     */
    private int codEjecucion;
    private CollectionsCODTO collections;
    private CarteraCODTO cartera;

    public MessagePagoManualDTO() {

    }

    public int getCodEjecucion() {
        return codEjecucion;
    }

    public void setCodEjecucion(int codEjecucion) {
        this.codEjecucion = codEjecucion;
    }

    public CollectionsCODTO getCollections() {
        return collections;
    }

    public void setCollections(CollectionsCODTO collections) {
        this.collections = collections;
    }

    public CarteraCODTO getCartera() {
        return cartera;
    }

    public void setCartera(CarteraCODTO cartera) {
        this.cartera = cartera;
    }
}