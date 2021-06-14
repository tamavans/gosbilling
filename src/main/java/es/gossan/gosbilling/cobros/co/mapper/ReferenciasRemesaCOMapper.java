package es.gossan.gosbilling.cobros.co.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.cobros.co.dto.ReferenciasRemesaCODTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio RemesaCO. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ReferenciasRemesaCOMapper extends BaseMapperInterface<ReferenciasRemesaCODTO> {
    void actualizarCuenta(ReferenciasRemesaCODTO dto) throws SQLException, GossanMapperException;

    int tipoCliente(ReferenciasRemesaCODTO dto) throws SQLException, GossanMapperException;

    void eliminarMandato(ReferenciasRemesaCODTO dto) throws SQLException, GossanMapperException;
}