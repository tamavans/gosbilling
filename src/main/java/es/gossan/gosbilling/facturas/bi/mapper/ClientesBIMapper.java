package es.gossan.gosbilling.facturas.bi.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.facturas.bi.dto.ClientesBIDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio ClientesBI. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ClientesBIMapper extends BaseMapperInterface<ClientesBIDTO> {

    void actualizarPeriodoANoFacturado(ClientesBIDTO dto) throws SQLException, GossanMapperException;

    void updateDir(ClientesBIDTO dto) throws SQLException, GossanMapperException;

    Long contarPeriodosNofacturados(ClientesBIDTO dto) throws SQLException, GossanMapperException;

    void duplicarCliente(ClientesBIDTO dto) throws SQLException, GossanMapperException;

    void actualizarActuacionEnBaja(ClientesBIDTO dto) throws SQLException, GossanMapperException;

    void bajaCliente(ClientesBIDTO dto) throws SQLException, GossanMapperException;

    Long obtenerPeriodoCliente(ClientesBIDTO dto) throws SQLException, GossanMapperException;

    Long comprobarClientePeriodoFacturado(ClientesBIDTO dto) throws SQLException, GossanMapperException;

}