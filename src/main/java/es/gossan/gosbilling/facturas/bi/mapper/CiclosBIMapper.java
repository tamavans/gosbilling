package es.gossan.gosbilling.facturas.bi.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio ConceptosBI.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface CiclosBIMapper extends BaseMapperInterface<CiclosBIDTO> {

    Long validarBorrado(CiclosBIDTO dto) throws SQLException, GossanMapperException;

}
