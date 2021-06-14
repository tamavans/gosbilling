package es.gossan.gosbilling.operaciones.qe.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.operaciones.qe.dto.OperacionesQEDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio OperacionesQE. * *
 * 
 * @author jmsanchezmartagon *
 */
@Deprecated
public interface OperacionesQEMapper extends BaseMapperInterface<OperacionesQEDTO> {

    /**
     * actualiza el codigo de operacion al rehabilitar el usuario
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    int rehabilitarAbonado(OperacionesQEDTO dto) throws SQLException, GossanMapperException;
}