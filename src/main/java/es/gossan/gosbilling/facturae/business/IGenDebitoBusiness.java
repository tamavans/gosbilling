package es.gossan.gosbilling.facturae.business;

import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;

public interface IGenDebitoBusiness {

    void send(List<CarteraCODTO> listCartera) throws BusinessException;
}
