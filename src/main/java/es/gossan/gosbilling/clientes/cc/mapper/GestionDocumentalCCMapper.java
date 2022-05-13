package es.gossan.gosbilling.clientes.cc.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio GestionDocumentalCC. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface GestionDocumentalCCMapper extends BaseMapperInterface<GestionDocumentalCCDTO> {

    List<String> obtenerComboTipos(GestionDocumentalCCDTO dto) throws SQLException, GossanMapperException;

    void cambioCliente(GestionDocumentalCCDTO dto) throws SQLException, GossanMapperException;

    void cambiarAbonadoCliente(GestionDocumentalCCDTO dto) throws SQLException, GossanMapperException;

    void modificarEstado(GestionDocumentalCCDTO dto) throws SQLException, GossanMapperException;

}