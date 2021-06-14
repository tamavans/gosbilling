package es.gossan.gosbilling.callcenter.cl.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.callcenter.cl.dto.AsistenteCLDTO;
import es.gossan.gosbilling.callcenter.cl.mapper.AsistenteCLMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAsistenteCLBusiness extends IBasicBusiness<AsistenteCLDTO, AsistenteCLMapper> {

    void actualizarPantallaInicio(AsistenteCLDTO dto) throws BusinessException;
}