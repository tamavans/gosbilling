package es.gossan.gosbilling.pda.sp.mapper;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.pda.sp.dto.GeoPositionPDASPDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio GeoPositionPDASP. * *
 * 
 * * @author jmsanchezmartagon *
 */
public interface GeoPositionPDASPMapper extends BaseMapperInterface<GeoPositionPDASPDTO> {

    List<Date> comboFecha(GeoPositionPDASPDTO dto) throws GossanMapperException, SQLException;

    List<GeoPositionPDASPDTO> obtenerPosicionTecnicos() throws GossanMapperException, SQLException;
}