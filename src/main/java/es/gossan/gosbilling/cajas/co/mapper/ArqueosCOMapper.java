package es.gossan.gosbilling.cajas.co.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.cajas.co.dto.ArqueosCODTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio ArqueosCO. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ArqueosCOMapper extends BaseMapperInterface<ArqueosCODTO> {

    List<ArqueosCODTO> obtenerMonedasArqueo() throws SQLException, GossanMapperException;
}