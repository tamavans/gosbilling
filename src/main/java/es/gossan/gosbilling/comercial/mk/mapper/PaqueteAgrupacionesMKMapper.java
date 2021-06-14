package es.gossan.gosbilling.comercial.mk.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteAgrupacionesMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio PaqueteAgrupacionesMK. *
 * 
 * @author jmsanchezmartagon *
 */
public interface PaqueteAgrupacionesMKMapper extends BaseMapperInterface<PaqueteAgrupacionesMKDTO> {
    void borrarPorPaquete(PaqueteAgrupacionesMKDTO dto) throws SQLException, GossanMapperException;
}