package es.gossan.gosbilling.llamadas.ra.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.llamadas.ra.dto.BolsasMinutosRADTO;
import es.gossan.gosbilling.llamadas.ra.mapper.BolsasMinutosRAMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IBolsasMinutosRABusiness extends IBasicBusiness<BolsasMinutosRADTO, BolsasMinutosRAMapper> {

    void cambiarAbonadoCliente(BolsasMinutosRADTO bolsa) throws BusinessException;
}