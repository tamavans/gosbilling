package es.gossan.gosbilling.almacen.cc.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOAbonadoCCDTO;
import es.gossan.gosbilling.almacen.cc.mapper.IVCTOAbonadoCCMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IIVCTOAbonadoCCBusiness extends IBasicBusiness<IVCTOAbonadoCCDTO, IVCTOAbonadoCCMapper> {

    void baja(IVCTOAbonadoCCDTO dto) throws BusinessException;

    void saveAll(List<IVCTOAbonadoCCDTO> list) throws RuleException, BusinessException;
}