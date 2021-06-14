package es.gossan.gosbilling.direccion.ge.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.direccion.ge.mapper.LocalidadGEMapper;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface ILocalidadGEBusiness extends IBasicBusiness<LocalidadGEDTO, LocalidadGEMapper> {

    List<LocalidadGEDTO> obtenerCombo(LocalidadGEDTO dto) throws BusinessException;

}
