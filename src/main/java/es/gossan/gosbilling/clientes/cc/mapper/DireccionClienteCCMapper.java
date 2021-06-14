package es.gossan.gosbilling.clientes.cc.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio DireccionClienteCC. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface DireccionClienteCCMapper extends BaseMapperInterface<DireccionClienteCCDTO> {

    List<Long> buscarDireccionUnica(DireccionClienteCCDTO dto) throws SQLException, GossanMapperException;
}