package es.gossan.gosbilling.comunicaciones.business;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.comunicaciones.dto.ComunicacionesDTO;

public interface IComunicacionesBusiness {

    long generarComunicacionesDevoluciones() throws BusinessException, RuleException;

    long avanzarIncidenciasEnBloque(ComunicacionesDTO dto) throws BusinessException;

    void notificarPago(CarteraCODTO cartera);
}
