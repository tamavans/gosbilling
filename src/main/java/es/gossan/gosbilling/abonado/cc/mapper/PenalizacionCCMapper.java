package es.gossan.gosbilling.abonado.cc.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.abonado.cc.dto.PenalizacionCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AbonadosDescTarifCC. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface PenalizacionCCMapper extends BaseMapperInterface<PenalizacionCCDTO> {

    Long exists(PenalizacionCCDTO dto) throws SQLException, GossanMapperException;
}