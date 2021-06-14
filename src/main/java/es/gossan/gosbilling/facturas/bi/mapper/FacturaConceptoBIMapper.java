package es.gossan.gosbilling.facturas.bi.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.facturas.bi.dto.FacturaConceptoBIDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio FacturaConceptoBI. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface FacturaConceptoBIMapper extends BaseMapperInterface<FacturaConceptoBIDTO> {

    void modificarConcepto(FacturaConceptoBIDTO dto) throws GossanMapperException, SQLException;

}