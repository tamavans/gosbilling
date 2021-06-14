package es.gossan.gosbilling.cobros.co.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.cobros.co.dto.CanceladoCODTO;
import es.gossan.gosbilling.cobros.co.mapper.CanceladoCOMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ICanceladoCOBusiness extends IBasicBusiness<CanceladoCODTO, CanceladoCOMapper> {

    /**
     * Devuelve la suma total de la deuda cancelada.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    Double totalDeudaCancelada(CanceladoCODTO dto) throws BusinessException;

    List<CanceladoCODTO> obtenerDeudaCancelada(CanceladoCODTO dto) throws BusinessException;

    void updateCambioFactura(CanceladoCODTO dto) throws BusinessException;

    Long obtenerNumEjecucion() throws BusinessException;
}