package es.gossan.gosbilling.integration.mq.dto.message;

import java.io.Serializable;

import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.cobros.co.dto.CollectionsCODTO;
import es.gossan.gosbilling.cobros.co.dto.IntroCarteraCODTO;

public class MessagePagoManualDTO implements Serializable {

    private static final long serialVersionUID = 6788885700789137080L;

    /**
     * Contador para controlar el número de ejecuciones en caso de fallo.
     */
    private int codEjecucion;
    /**
     * Datos del pago.
     */
    private CollectionsCODTO collections;
    /**
     * Cartera original sobre la que se va a realizar el pago.
     */
    private CarteraCODTO cartera;
    /**
     * Nuevo registro creado en introCartera durante el pago.
     */
    private IntroCarteraCODTO introCarteraCreado;

    public MessagePagoManualDTO() {
        // No hacemos nada
    }

    public int getCodEjecucion() {
        return codEjecucion;
    }

    public void setCodEjecucion(int codEjecucion) {
        this.codEjecucion = codEjecucion;
    }

    /**
     * @deprecated Use introCarteraCreado.
     */
    @Deprecated(since = "06/05/2024", forRemoval = true)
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

    public IntroCarteraCODTO getIntroCarteraCreado() {
        return introCarteraCreado;
    }

    public void setIntroCarteraCreado(IntroCarteraCODTO introCarteraCreado) {
        this.introCarteraCreado = introCarteraCreado;
    }
}