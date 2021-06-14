package es.gossan.gosbilling.incidencias.sp.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasAtributosSPDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio IncidenciasAtributosSP. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IncidenciasAtributosSPMapper extends BaseMapperInterface<IncidenciasAtributosSPDTO> {

    List<IncidenciasAtributosSPDTO> obtenerAtributosIncidenciasParteTrabajo(IncidenciasAtributosSPDTO dto) throws SQLException, GossanMapperException;
}