package es.gossan.gosbilling.direccion.ge.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;
import es.gossan.gosbilling.direccion.ge.mapper.PaisGEMapper;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IPaisGEBusiness extends IBasicBusiness<PaisGEDTO, PaisGEMapper> {

    List<PaisGEDTO> obtenerPaisDefault() throws BusinessException;

}
