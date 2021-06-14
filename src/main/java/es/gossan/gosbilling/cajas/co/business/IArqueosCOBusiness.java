package es.gossan.gosbilling.cajas.co.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.cajas.co.dto.ArqueosCODTO;
import es.gossan.gosbilling.cajas.co.mapper.ArqueosCOMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IArqueosCOBusiness extends IBasicBusiness<ArqueosCODTO, ArqueosCOMapper> {

    List<ArqueosCODTO> obtenerMonedasArqueo() throws BusinessException;
}