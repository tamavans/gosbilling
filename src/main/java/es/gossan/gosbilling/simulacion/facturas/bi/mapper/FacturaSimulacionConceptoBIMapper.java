package es.gossan.gosbilling.simulacion.facturas.bi.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.simulacion.facturas.bi.dto.FacturaSimulacionConceptoBIDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio FacturaSimulacionConceptoBI. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface FacturaSimulacionConceptoBIMapper extends BaseMapperInterface<FacturaSimulacionConceptoBIDTO> {

    int deleteAll() throws SQLException, GossanMapperException;
}