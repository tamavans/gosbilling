package es.gossan.gosbilling.tarificacion.ra.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.tarificacion.ra.dto.AsigImportesRADTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AsigImportesRA. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface AsigImportesRAMapper extends BaseMapperInterface<AsigImportesRADTO> {

    List<AsigImportesRADTO> findExportar(AsigImportesRADTO dto) throws GossanMapperException, SQLException;
}