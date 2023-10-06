package es.gossan.gosbilling.facturae.business;

import java.io.Serializable;
import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;

public interface IGenDebitoBusiness extends Serializable {

    /**
     * Envío asíncrono de un listado de deudas.
     */
    void send(List<CarteraCODTO> listCartera) throws BusinessException, RuleException;

    /**
     * @return Verdadero si está en ejecución el proceso de envío.
     */
    boolean isSending();

    /**
     * Detiene el proceso de envío.
     */
    void stopShipping();

    /**
     * @return Porcentaje de envío del proceso.
     */
    float getPercentageSent();

    /**
     * @return Lista de incidencias producidad durante el proceso de envío.
     */
    List<GetDebitoLogDTO> getListGetDebitoLog();

    /**
     * @return Verdadero si está activa la funcionalidad de envío, en caso contrario Falso.
     */
    boolean isActive();
}
