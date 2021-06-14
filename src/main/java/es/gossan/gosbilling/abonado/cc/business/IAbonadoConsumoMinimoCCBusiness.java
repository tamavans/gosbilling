package es.gossan.gosbilling.abonado.cc.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoConsumoMinimoCCDTO;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadoConsumoMinimoCCMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAbonadoConsumoMinimoCCBusiness extends IBasicBusiness<AbonadoConsumoMinimoCCDTO, AbonadoConsumoMinimoCCMapper> {

    List<AbonadoConsumoMinimoCCDTO> obtenerVigente(AbonadoConsumoMinimoCCDTO dto) throws BusinessException;

    void cambiarAbonadoCliente(AbonadoConsumoMinimoCCDTO dto) throws BusinessException;

}