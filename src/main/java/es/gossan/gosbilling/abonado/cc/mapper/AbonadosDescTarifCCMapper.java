package es.gossan.gosbilling.abonado.cc.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosDescTarifCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AbonadosDescTarifCC. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface AbonadosDescTarifCCMapper extends BaseMapperInterface<AbonadosDescTarifCCDTO> {

    List<Long> descuentosPorFechas(AbonadosDescTarifCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadosDescTarifCCDTO> obtenerDescuentosAbonado(AbonadosDescTarifCCDTO dto) throws SQLException, GossanMapperException;
}