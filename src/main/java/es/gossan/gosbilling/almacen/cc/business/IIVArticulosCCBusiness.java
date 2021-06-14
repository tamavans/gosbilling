package es.gossan.gosbilling.almacen.cc.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.mapper.IVArticulosCCMapper;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio IVAlmacen.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IIVArticulosCCBusiness extends IBasicBusiness<IVArticulosCCDTO, IVArticulosCCMapper> {
    /**
     * 
     * @return devuelve un listado de articulos con id y nombre.
     * @throws RuleException
     * @throws BusinessException
     */
    List<IVArticulosCCDTO> getComboArticulosCC() throws RuleException, BusinessException;

    IVArticulosCCDTO buscarPorConcepto(IVArticulosCCDTO dto) throws BusinessException;

    List<IVArticulosCCDTO> findArticuloMarcaModelo(IVArticulosCCDTO dto) throws BusinessException;

    IVArticulosCCDTO findByIdMin(IVArticulosCCDTO dto) throws BusinessException;
}
