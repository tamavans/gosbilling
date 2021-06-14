package es.gossan.gosbilling.almacen.cc.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOCCDTO;
import es.gossan.gosbilling.almacen.cc.mapper.IVCTOCCMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IIVCTOCCBusiness extends IBasicBusiness<IVCTOCCDTO, IVCTOCCMapper> {

    Integer equiposDisponibles() throws BusinessException;

    List<IVCTOCCDTO> findAvailable(IVCTOCCDTO filter) throws BusinessException;

}