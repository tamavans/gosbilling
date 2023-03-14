package es.gossan.gosbilling.facturas.bi.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.facturas.bi.dto.CargosBIDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio CargosBI. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface CargosBIMapper extends BaseMapperInterface<CargosBIDTO> {

    int rehabilitarAbonadoCargos(CargosBIDTO dto) throws SQLException, GossanMapperException;

    int cambiarAbonadoCliente(CargosBIDTO dto) throws SQLException, GossanMapperException;
}