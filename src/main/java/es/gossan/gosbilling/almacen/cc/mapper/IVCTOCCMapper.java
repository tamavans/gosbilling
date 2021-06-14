package es.gossan.gosbilling.almacen.cc.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio IVCTOCC. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IVCTOCCMapper extends BaseMapperInterface<IVCTOCCDTO> {

    Integer consultaReferencia(IVCTOCCDTO dto) throws SQLException, GossanMapperException;

    Integer enUso(IVCTOCCDTO dto) throws SQLException, GossanMapperException;

    Integer equiposDisponibles() throws SQLException, GossanMapperException;

    List<IVCTOCCDTO> findAvailable(IVCTOCCDTO dto) throws SQLException, GossanMapperException;
}