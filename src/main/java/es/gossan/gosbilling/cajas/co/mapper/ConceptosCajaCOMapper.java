package es.gossan.gosbilling.cajas.co.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.cajas.co.dto.ConceptosCajaCODTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio ConceptosCajaCO. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ConceptosCajaCOMapper extends BaseMapperInterface<ConceptosCajaCODTO> {

    Long conceptoEnUso(ConceptosCajaCODTO dto) throws SQLException, GossanMapperException;
}