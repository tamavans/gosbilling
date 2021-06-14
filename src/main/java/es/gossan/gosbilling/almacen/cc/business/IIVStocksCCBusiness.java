package es.gossan.gosbilling.almacen.cc.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksCCDTO;
import es.gossan.gosbilling.almacen.cc.mapper.IVStocksCCMapper;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IIVStocksCCBusiness extends IBasicBusiness<IVStocksCCDTO, IVStocksCCMapper> {

    public Double calcularTotal(IVStocksCCDTO dto) throws BusinessException;

    /**
     * Devuelve el número total de equipos asignados.
     * 
     * @param dto
     * @return
     */
    public Double calcularAsignados(IVStocksCCDTO dto) throws BusinessException;

    /**
     * Devuelve el número total de equipos libres.
     * 
     * @param dto
     * @return
     */
    public Integer calcularLibres(IVStocksCCDTO dto) throws BusinessException;

    /**
     * Devuelve el número total de equipos sin referencia.
     * 
     * @param dto
     * @return
     */
    public Integer calcularSinReferencia(IVStocksCCDTO dto) throws BusinessException;
}
