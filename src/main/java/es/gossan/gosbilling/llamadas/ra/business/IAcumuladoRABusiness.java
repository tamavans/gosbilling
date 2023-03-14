package es.gossan.gosbilling.llamadas.ra.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.llamadas.ra.dto.AcumuladoRADTO;
import es.gossan.gosbilling.llamadas.ra.mapper.AcumuladoRAMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAcumuladoRABusiness extends IBasicBusiness<AcumuladoRADTO, AcumuladoRAMapper> {

    /**
     * Acualiza los datos del abonado en el cambio de cliente no llamar directamente, llamar desde AbonadoCCBusieness
     * 
     * @param dto
     * @throws BusinessException
     */
    void cambiarAbonadoCliente(AcumuladoRADTO dto) throws BusinessException;
}