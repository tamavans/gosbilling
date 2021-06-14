package es.gossan.gosbilling.facturas.bi.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.facturas.bi.dto.ViewFacturaBIDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio ViewFacturaBI. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ViewFacturaBIMapper extends BaseMapperInterface<ViewFacturaBIDTO> {

    List<ViewFacturaBIDTO> findFacturasByCliente(ViewFacturaBIDTO dto) throws SQLException, GossanMapperException;
}