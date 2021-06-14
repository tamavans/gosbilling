package es.gossan.gosbilling.co.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio FormaPagoCO.
 * 
 * @author jmsanchezmartagon *
 */
public interface FormaPagoCOMapper extends BaseMapperInterface<FormaPagoCODTO> {

    Long erasable(FormaPagoCODTO dto) throws GossanMapperException, SQLException;
}