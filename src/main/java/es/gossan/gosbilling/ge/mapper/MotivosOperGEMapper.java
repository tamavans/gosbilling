package es.gossan.gosbilling.ge.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.ge.dto.MotivosOperGEDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio MotivosOperGE. * *
 * 
 * @author jmsanchezmartagon
 */
public interface MotivosOperGEMapper extends BaseMapperInterface<MotivosOperGEDTO> {

    Long exists(MotivosOperGEDTO criteria) throws GossanMapperException, SQLException;

    Long erasable(MotivosOperGEDTO dto) throws GossanMapperException, SQLException;
}