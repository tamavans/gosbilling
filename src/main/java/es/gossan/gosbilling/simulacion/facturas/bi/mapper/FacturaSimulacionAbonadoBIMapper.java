package es.gossan.gosbilling.simulacion.facturas.bi.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.simulacion.facturas.bi.dto.FacturaSimulacionAbonadoBIDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio FacturaSimulacionAbonadoBI. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface FacturaSimulacionAbonadoBIMapper extends BaseMapperInterface<FacturaSimulacionAbonadoBIDTO> {

    int deleteAll() throws SQLException, GossanMapperException;
}