package es.gossan.gosbilling.callcenter.cl.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.callcenter.cl.dto.PantallaCLDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio PantallaCL. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface PantallaCLMapper extends BaseMapperInterface<PantallaCLDTO> {

    void updateToDelPantallas(PantallaCLDTO dto) throws SQLException, GossanMapperException;

    void updateToDelAcciones(PantallaCLDTO dto) throws SQLException, GossanMapperException;

    void updateToDelAsistente(PantallaCLDTO dto) throws SQLException, GossanMapperException;
}