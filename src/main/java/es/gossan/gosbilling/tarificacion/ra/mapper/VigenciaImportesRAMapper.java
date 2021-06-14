package es.gossan.gosbilling.tarificacion.ra.mapper;

import java.sql.SQLException;
import java.util.Date;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.tarificacion.ra.dto.VigenciaImportesRADTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio VigenciaImportesRA. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface VigenciaImportesRAMapper extends BaseMapperInterface<VigenciaImportesRADTO> {

    Date findExportar(VigenciaImportesRADTO dto) throws GossanMapperException, SQLException;
}