package es.gossan.gosbilling.ge.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.ge.dto.OperacionesLogGEDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio OperacionesLogGE. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface OperacionesLogGEMapper extends BaseMapperInterface<OperacionesLogGEDTO> {

    void createOp(OperacionesLogGEDTO dto) throws SQLException, GossanMapperException;

    int updateOneMore(OperacionesLogGEDTO dto) throws SQLException, GossanMapperException;
}