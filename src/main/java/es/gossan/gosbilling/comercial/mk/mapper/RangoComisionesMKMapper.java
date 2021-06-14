package es.gossan.gosbilling.comercial.mk.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.comercial.mk.dto.RangoComisionesMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio RangoComisionesMK. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface RangoComisionesMKMapper extends BaseMapperInterface<RangoComisionesMKDTO> {

    Integer exists(RangoComisionesMKDTO dto) throws SQLException, GossanMapperException;
}