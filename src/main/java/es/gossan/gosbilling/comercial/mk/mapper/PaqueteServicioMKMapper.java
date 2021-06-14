package es.gossan.gosbilling.comercial.mk.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio PaqueteServicioMK. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface PaqueteServicioMKMapper extends BaseMapperInterface<PaqueteServicioMKDTO> {

    Long existe(PaqueteServicioMKDTO dto) throws SQLException, GossanMapperException;

    void actualizarRegistroAnterior(PaqueteServicioMKDTO dto) throws SQLException, GossanMapperException;

    void borrarPorPaquete(PaqueteServicioMKDTO dto) throws SQLException, GossanMapperException;
}