package es.gossan.gosbilling.direccion.cc.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.direccion.cc.dto.CallCallesCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio CallCallesCC.
 * 
 * @author jmsanchezmartagon
 */
public interface CallCallesCCMapper extends BaseMapperInterface<CallCallesCCDTO> {

    Long nombreUnico(CallCallesCCDTO dto) throws SQLException, GossanMapperException;
}