package es.gossan.gosbilling.clientes.cc.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.clientes.cc.dto.ClienteBloqueoCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio ClienteBloqueoCC. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ClienteBloqueoCCMapper extends BaseMapperInterface<ClienteBloqueoCCDTO> {

    long bloqueado(ClienteBloqueoCCDTO dto) throws SQLException, GossanMapperException;

    long bloqueoPorFallecimiento(ClienteBloqueoCCDTO dto) throws SQLException, GossanMapperException;

    void guardarBloqueo(ClienteBloqueoCCDTO dto) throws SQLException, GossanMapperException;
}