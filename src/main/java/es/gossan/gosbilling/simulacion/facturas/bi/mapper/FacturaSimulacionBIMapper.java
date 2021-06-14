package es.gossan.gosbilling.simulacion.facturas.bi.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.simulacion.facturas.bi.dto.FacturaSimulacionBIDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio FacturaSimulacionBI. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface FacturaSimulacionBIMapper extends BaseMapperInterface<FacturaSimulacionBIDTO> {

    Long facturasProcesadas(FacturaSimulacionBIDTO dto) throws SQLException, GossanMapperException;

    List<FacturaBIDTO> findLikeFactura(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    int deleteAll() throws SQLException, GossanMapperException;

    int deleteCiclo(FacturaSimulacionBIDTO dto) throws SQLException, GossanMapperException;

    FacturaSimulacionBIDTO totalesFacturas(FacturaSimulacionBIDTO dto) throws SQLException, GossanMapperException;
}