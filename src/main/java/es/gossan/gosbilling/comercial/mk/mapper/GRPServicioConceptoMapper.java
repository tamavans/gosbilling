package es.gossan.gosbilling.comercial.mk.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.comercial.mk.dto.GRPServicioConceptoDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio GRPServicioConcepto. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface GRPServicioConceptoMapper extends BaseMapperInterface<GRPServicioConceptoDTO> {

    List<GRPServicioConceptoDTO> obtenerIntervalo(GRPServicioConceptoDTO dto) throws SQLException, GossanMapperException;

    void actualizarUltima(GRPServicioConceptoDTO dto) throws SQLException, GossanMapperException;
}