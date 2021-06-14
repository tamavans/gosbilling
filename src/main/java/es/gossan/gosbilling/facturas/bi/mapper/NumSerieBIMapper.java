package es.gossan.gosbilling.facturas.bi.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.facturas.bi.dto.NumSerieBIDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio ConceptosBI.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface NumSerieBIMapper extends BaseMapperInterface<NumSerieBIDTO> {

    Long exists(NumSerieBIDTO criteria) throws GossanMapperException, SQLException;

    Long erasable(NumSerieBIDTO criteria) throws GossanMapperException, SQLException;

}
