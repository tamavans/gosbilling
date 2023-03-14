package es.gossan.gosbilling.facturas.bi.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.facturas.bi.dto.AbonadosBIDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AbonadosBI. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface AbonadosBIMapper extends BaseMapperInterface<AbonadosBIDTO> {

    void modificarFacturaInmediata(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void cambiarAbonadoCliente(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void baja(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void deletePostBajaLogica(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    Long consultaAbonadoVigenteFecBaja(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    Long maxCodSec(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void modificarFechaHasta(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void anularBaja(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    Long versiones(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    Long facturado(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void eliminarPorDesinstalacion(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void eliminarAbonadosDescTarif(AbonadosBIDTO dto) throws SQLException, GossanMapperException;
}