package es.gossan.gosbilling.comercial.mk.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.comercial.mk.dto.PlanComisionesMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio PlanComisionesMK. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface PlanComisionesMKMapper extends BaseMapperInterface<PlanComisionesMKDTO> {

    Integer enUso(PlanComisionesMKDTO dto) throws GossanMapperException, SQLException;
}