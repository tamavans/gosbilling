package es.gossan.gosbilling.cobros.co.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.cobros.co.dto.CtasPagosCODTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio CtasPagosCO. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface CtasPagosCOMapper extends BaseMapperInterface<CtasPagosCODTO> {

    Long existsName(CtasPagosCODTO dto) throws SQLException, GossanMapperException;

    Long existsId(CtasPagosCODTO dto) throws SQLException, GossanMapperException;

}