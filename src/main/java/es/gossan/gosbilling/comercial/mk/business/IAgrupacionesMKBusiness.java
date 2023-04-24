package es.gossan.gosbilling.comercial.mk.business;

import java.util.List;
import java.util.Map;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesDescuentosMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.CuadrantesDescuentoMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteAgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.AgrupacionesMKMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon *
 */
public interface IAgrupacionesMKBusiness extends IBasicBusiness<AgrupacionesMKDTO, AgrupacionesMKMapper> {

    /**
     * Devuelve el listado de agrupaciones/descuentos dado un paquete de servicios.
     * 
     * @param dto
     * @return
     * @throws RuleException
     * @throws BusinessException
     */
    List<AgrupacionesMKDTO> obtenerAgrupacionesPaquete(PaqueteAgrupacionesMKDTO dto) throws RuleException, BusinessException;

    /**
     * Obtener las ofertas de las diferentes agruaciones de descuento.
     * 
     * @param dto
     * @return
     * @throws RuleException
     * @throws BusinessException
     */
    List<AgrupacionesMKDTO> obtenerOfertas(AgrupacionesMKDTO dto) throws RuleException, BusinessException;

    /**
     * 
     * @param dto
     * @param eliminar
     * @throws BusinessException
     * @throws RuleException
     */
    void aplicarModificaciones(AgrupacionesMKDTO dto, List<AgrupacionesDescuentosMKDTO> eliminar) throws BusinessException, RuleException;

    Map<Long, List<CuadrantesDescuentoMKDTO>> obtenerOfertasPorServicio(AgrupacionesMKDTO dto) throws RuleException, BusinessException;
}