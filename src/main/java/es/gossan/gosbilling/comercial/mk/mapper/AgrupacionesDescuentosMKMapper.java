package es.gossan.gosbilling.comercial.mk.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesDescuentosMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AgrupacionesDescuentosMK. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface AgrupacionesDescuentosMKMapper extends BaseMapperInterface<AgrupacionesDescuentosMKDTO> {

    void desvincularCuadrantes(AgrupacionesDescuentosMKDTO dto) throws SQLException, GossanMapperException;
}