package es.gossan.gosbilling.facturas.bi.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.facturas.bi.dto.ZonaImpositivaBIDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio ZonaImpositivaBI. *
 * 
 * * @author jmsanchezmartagon *
 */
public interface ZonaImpositivaBIMapper extends BaseMapperInterface<ZonaImpositivaBIDTO> {
    List<ZonaImpositivaBIDTO> obtenerZonaImpositivaDefault() throws GossanMapperException, SQLException;
}