package es.gossan.gosbilling.incidencias.sp.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.incidencias.sp.dto.ResultadoFinalSPDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio ResultadoFinalSP. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ResultadoFinalSPMapper extends BaseMapperInterface<ResultadoFinalSPDTO> {

    Long existe(ResultadoFinalSPDTO dto) throws GossanMapperException, SQLException;

    Integer erasable(ResultadoFinalSPDTO criteria) throws GossanMapperException, SQLException;
}