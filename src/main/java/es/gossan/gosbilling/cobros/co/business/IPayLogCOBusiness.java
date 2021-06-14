package es.gossan.gosbilling.cobros.co.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.cobros.co.dto.PayLogCODTO;
import es.gossan.gosbilling.cobros.co.mapper.PayLogCOMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IPayLogCOBusiness extends IBasicBusiness<PayLogCODTO, PayLogCOMapper> {

    Long estado(PayLogCODTO dto) throws BusinessException;
}