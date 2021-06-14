package es.gossan.gosbilling.comercial.mk.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteAgrupacionesMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AgrupacionesMK.
 * 
 * @author jmsanchezmartagon *
 */
public interface AgrupacionesMKMapper extends BaseMapperInterface<AgrupacionesMKDTO> {

    //

    List<AgrupacionesMKDTO> obtenerAgrupacionesPaquete(PaqueteAgrupacionesMKDTO dto) throws SQLException, GossanMapperException;

    List<AgrupacionesMKDTO> obtenerOfertas(AgrupacionesMKDTO dto) throws SQLException, GossanMapperException;
}