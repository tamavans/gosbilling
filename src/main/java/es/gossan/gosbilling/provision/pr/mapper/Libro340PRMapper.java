package es.gossan.gosbilling.provision.pr.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.provision.pr.dto.Libro340PRDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio Libro340PR. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface Libro340PRMapper extends BaseMapperInterface<Libro340PRDTO> {

    Integer consultaSecuencia(Libro340PRDTO dto) throws SQLException, GossanMapperException;

}