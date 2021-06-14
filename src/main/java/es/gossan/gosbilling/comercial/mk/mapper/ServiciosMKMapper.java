package es.gossan.gosbilling.comercial.mk.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio ServiciosMK. * *
 * 
 * @author jmsanchezmartagon
 */
public interface ServiciosMKMapper extends BaseMapperInterface<ServiciosMKDTO> {

    List<String> obtenerPaquetes(ServiciosMKDTO dto) throws SQLException, GossanMapperException;

    List<ServiciosMKDTO> obtenerServiciosVigentes(ServiciosMKDTO dto) throws SQLException, GossanMapperException;

    List<ServiciosMKDTO> obtenerServiciosSinAsignar() throws SQLException, GossanMapperException;
}