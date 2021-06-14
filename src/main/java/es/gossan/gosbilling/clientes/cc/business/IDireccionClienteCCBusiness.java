package es.gossan.gosbilling.clientes.cc.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.mapper.DireccionClienteCCMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IDireccionClienteCCBusiness extends IBasicBusiness<DireccionClienteCCDTO, DireccionClienteCCMapper> {

    List<Long> existeDireccion(DireccionClienteCCDTO dto) throws BusinessException, RuleException;
}