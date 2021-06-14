package es.gossan.gosbilling.comercial.mk.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.comercial.mk.dto.CuadrantesDescuentoMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.CuadrantesDescuentoMKMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ICuadrantesDescuentoMKBusiness extends IBasicBusiness<CuadrantesDescuentoMKDTO, CuadrantesDescuentoMKMapper> {

    List<String> obtenerPaqueteCuadrante(CuadrantesDescuentoMKDTO dto) throws BusinessException;

    List<String> obtenerAgrupacionCuadrante(CuadrantesDescuentoMKDTO dto) throws BusinessException;

    void eliminarPorServicio(CuadrantesDescuentoMKDTO dto) throws BusinessException;
}