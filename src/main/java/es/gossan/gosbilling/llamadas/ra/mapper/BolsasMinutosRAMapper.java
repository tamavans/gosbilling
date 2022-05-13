package es.gossan.gosbilling.llamadas.ra.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.llamadas.ra.dto.BolsasMinutosRADTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio BolsasMinutosRA. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface BolsasMinutosRAMapper extends BaseMapperInterface<BolsasMinutosRADTO> {

    void cambiarAbonadoCliente(BolsasMinutosRADTO dto) throws SQLException, GossanMapperException;
}