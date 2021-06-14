package es.gossan.gosbilling.tarificacion.ra.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.tarificacion.ra.dto.DescuLlamadaMKRADTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio DescuLlamadaMKRA. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface DescuLlamadaMKRAMapper extends BaseMapperInterface<DescuLlamadaMKRADTO> {

    List<String> obtenerPrefijos() throws SQLException, GossanMapperException;
}