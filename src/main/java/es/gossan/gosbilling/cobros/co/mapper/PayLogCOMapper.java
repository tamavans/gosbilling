package es.gossan.gosbilling.cobros.co.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.cobros.co.dto.PayLogCODTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio RemesaCO. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface PayLogCOMapper extends BaseMapperInterface<PayLogCODTO> {

    Long estado(PayLogCODTO dto) throws GossanMapperException, SQLException;
}