package es.gossan.gosbilling.cobros.co.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.cobros.co.dto.DatosGeneralesCODTO;
import es.gossan.gosbilling.cobros.co.mapper.DatosGeneralesCOMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IDatosGeneralesCOBusiness extends IBasicBusiness<DatosGeneralesCODTO, DatosGeneralesCOMapper> {

    DatosGeneralesCODTO obtenerDatos() throws BusinessException;
}