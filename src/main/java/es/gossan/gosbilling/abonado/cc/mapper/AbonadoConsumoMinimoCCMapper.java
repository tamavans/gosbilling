package es.gossan.gosbilling.abonado.cc.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoConsumoMinimoCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AbonadoConsumoMinimoCC. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface AbonadoConsumoMinimoCCMapper extends BaseMapperInterface<AbonadoConsumoMinimoCCDTO> {

    List<AbonadoConsumoMinimoCCDTO> obtenerVigente(AbonadoConsumoMinimoCCDTO dto) throws GossanMapperException, SQLException;

    void cambiarAbonadoCliente(AbonadoConsumoMinimoCCDTO dto) throws GossanMapperException, SQLException;
}