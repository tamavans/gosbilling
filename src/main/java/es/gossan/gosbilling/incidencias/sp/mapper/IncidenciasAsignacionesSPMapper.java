package es.gossan.gosbilling.incidencias.sp.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasAsignacionesSPDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio IncidenciasAsignacionesSP. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IncidenciasAsignacionesSPMapper extends BaseMapperInterface<IncidenciasAsignacionesSPDTO> {

    void actualizarIncidenciasAsignaciones(IncidenciasAsignacionesSPDTO dto) throws GossanMapperException, SQLException;

    void deleteIncidencia(long id) throws GossanMapperException, SQLException;
}