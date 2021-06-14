package es.gossan.gosbilling.incidencias.sp.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.incidencias.sp.dto.PDARertornoSPDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio PDARertornoSP. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface PDARertornoSPMapper extends BaseMapperInterface<PDARertornoSPDTO> {

    List<PDARertornoSPDTO> obtenerPDARetornoParteTrabajo(PDARertornoSPDTO dto) throws SQLException, GossanMapperException;
}