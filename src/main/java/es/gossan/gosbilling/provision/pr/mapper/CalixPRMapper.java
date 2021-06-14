package es.gossan.gosbilling.provision.pr.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.pr.dto.CalixPRDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AccionesProgramadasPR. *
 * 
 * * @author jmsanchezmartagon *
 */
public interface CalixPRMapper extends BaseMapperInterface<CalixPRDTO> {

    List<CalixPRDTO> findByLocalidad(CalixPRDTO dto) throws SQLException, GossanMapperException;
}