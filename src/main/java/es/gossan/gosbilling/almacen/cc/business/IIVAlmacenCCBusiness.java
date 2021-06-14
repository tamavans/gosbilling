package es.gossan.gosbilling.almacen.cc.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.almacen.cc.dto.IVAlmacenCCDTO;
import es.gossan.gosbilling.almacen.cc.mapper.IVAlmacenCCMapper;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio IVAlmacen.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IIVAlmacenCCBusiness extends IBasicBusiness<IVAlmacenCCDTO, IVAlmacenCCMapper> {
    List<IVAlmacenCCDTO> obtenerAlmacenesPorAticulo(IVAlmacenCCDTO criteria) throws BusinessException;
}
