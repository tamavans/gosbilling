package es.gossan.gosbilling.cobros.co.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.cobros.co.dto.CanceladoCODTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio CanceladoCO. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface CanceladoCOMapper extends BaseMapperInterface<CanceladoCODTO> {

    Double totalDeudaCancelada(CanceladoCODTO dto) throws SQLException, GossanMapperException;

    List<CanceladoCODTO> obtenerDeudaCancelada(CanceladoCODTO dto) throws SQLException, GossanMapperException;

    void updateCambioFactura(CanceladoCODTO dto) throws SQLException, GossanMapperException;

    Long obtenerNumEjecucion() throws SQLException, GossanMapperException;
}