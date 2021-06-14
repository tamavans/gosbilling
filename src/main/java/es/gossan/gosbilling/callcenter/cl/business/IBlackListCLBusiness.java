package es.gossan.gosbilling.callcenter.cl.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.callcenter.cl.dto.BlackListCLDTO;
import es.gossan.gosbilling.callcenter.cl.mapper.BlackListCLMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IBlackListCLBusiness extends IBasicBusiness<BlackListCLDTO, BlackListCLMapper> {

    List<BlackListCLDTO> findOR(BlackListCLDTO dto) throws BusinessException;
}