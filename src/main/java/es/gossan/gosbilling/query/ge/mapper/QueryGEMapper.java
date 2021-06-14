package es.gossan.gosbilling.query.ge.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.query.ge.dto.QueryGEDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio QueryGE. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface QueryGEMapper extends BaseMapperInterface<QueryGEDTO> {

    Long obtenerOrdenMaximo(QueryGEDTO dto) throws SQLException, GossanMapperException;

    List<String> permisosQuerys() throws SQLException, GossanMapperException;
}