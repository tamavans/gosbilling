package es.gossan.gosbilling.ge.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;
import es.gossan.gosbilling.ge.mapper.ProductoGEMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. *
 * 
 * @author jmsanchezmartagon
 */
public interface IProductoGEBusiness extends IBasicBusiness<ProductoGEDTO, ProductoGEMapper> {

    Long existenProductosServicios(ProductoGEDTO dto) throws BusinessException;

    Long existenProductosPaquetes(ProductoGEDTO dto) throws BusinessException;

    Long existenProductosPlanTarif(ProductoGEDTO dto) throws BusinessException;

    Long existenProductosConcepto(ProductoGEDTO dto) throws BusinessException;

    Long existenProductosNombre(ProductoGEDTO dto) throws BusinessException;
}