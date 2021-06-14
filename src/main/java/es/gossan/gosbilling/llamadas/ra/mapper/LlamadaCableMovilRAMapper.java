package es.gossan.gosbilling.llamadas.ra.mapper;

import java.sql.SQLException;
import java.util.Date;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.llamadas.ra.dto.LlamadaCableMovilRADTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio LlamadaCableMovilRA. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface LlamadaCableMovilRAMapper extends BaseMapperInterface<LlamadaCableMovilRADTO> {

    Date findIniLlamada(LlamadaCableMovilRADTO dto) throws SQLException, GossanMapperException;
}