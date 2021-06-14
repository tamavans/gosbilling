package es.gossan.gosbilling.abonado.cc.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.abonado.cc.dto.PenalizacionAbonadoCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AbonadosDescTarifCC. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface PenalizacionAbonadoCCMapper extends BaseMapperInterface<PenalizacionAbonadoCCDTO> {

    Long exists(PenalizacionAbonadoCCDTO dto) throws SQLException, GossanMapperException;

}