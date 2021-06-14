package es.gossan.gosbilling.comercial.mk.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteGRPImpresionMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio PaqueteServicioMK. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface PaqueteGRPImpresionMKMapper extends BaseMapperInterface<PaqueteGRPImpresionMKDTO> {

    void deleteByPackage(PaqueteGRPImpresionMKDTO p) throws SQLException, GossanMapperException;
}