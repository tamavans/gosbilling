package es.gossan.gosbilling.comercial.mk.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio PaquetesMK. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface PaquetesMKMapper extends BaseMapperInterface<PaquetesMKDTO> {

    /**
     * El campo id es obligatorio. comprueba si el paquete se esta usando en los abonados.
     * 
     * @return devuelve el numero de abonados que usan el paquete
     */
    Long comprobarPaqueteEnUso(PaquetesMKDTO dto) throws SQLException, GossanMapperException;

    /**
     * Devuelve el listado de pauqtes asociado con el codigo de agrupacion indicado.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<PaquetesMKDTO> obtenerPaquetes4Agrupacion(PaquetesMKDTO dto) throws SQLException, GossanMapperException;
}