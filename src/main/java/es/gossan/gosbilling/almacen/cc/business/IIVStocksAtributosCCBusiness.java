package es.gossan.gosbilling.almacen.cc.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksAtributosCCDTO;
import es.gossan.gosbilling.almacen.cc.mapper.IVStocksAtributosCCMapper;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IIVStocksAtributosCCBusiness extends IBasicBusiness<IVStocksAtributosCCDTO, IVStocksAtributosCCMapper> {

    void modifyAll(List<IVStocksAtributosCCDTO> entities) throws BusinessException, RuleException;

    List<IVStocksAtributosCCDTO> findByArticulo(IVStocksAtributosCCDTO dto) throws BusinessException, RuleException;

    void actualizarAlmacen2Almacen(IVStocksAtributosCCDTO dto) throws BusinessException, RuleException;

    List<IVStocksAtributosCCDTO> findWithAbonado(IVStocksAtributosCCDTO dto) throws BusinessException, RuleException;

    List<IVStocksAtributosCCDTO> obtenerTelefonos(IVStocksAtributosCCDTO dto) throws BusinessException;

    List<IVStocksAtributosCCDTO> findReferencia(IVStocksAtributosCCDTO dto) throws BusinessException;
}
