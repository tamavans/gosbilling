package es.gossan.gosbilling.llamadas.ra.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.llamadas.ra.dto.LlamadaRADTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio LlamadaRA. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface LlamadaRAMapper extends BaseMapperInterface<LlamadaRADTO> {

    int cambiarAbonadoCliente(LlamadaRADTO dto) throws SQLException, GossanMapperException;

    List<LlamadaRADTO> llamadasDeAyerPorOperador(LlamadaRADTO dto) throws SQLException, GossanMapperException;

    List<LlamadaRADTO> llamadasTotalesMesPorOperador(LlamadaRADTO dto) throws SQLException, GossanMapperException;

    List<LlamadaRADTO> numLlamadasPorCarrierMesCurso(LlamadaRADTO dto) throws SQLException, GossanMapperException;

    List<LlamadaRADTO> minNumLlamadasPorCarrier(LlamadaRADTO dto) throws SQLException, GossanMapperException;

}