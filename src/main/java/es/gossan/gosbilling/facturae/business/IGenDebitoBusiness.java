package es.gossan.gosbilling.facturae.business;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;

public interface IGenDebitoBusiness {

    void send(CarteraCODTO cartera) throws BusinessException;
}
