package es.gossan.gosbilling.llamadas.ra.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.llamadas.ra.dto.AcumuladoRADTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AcumuladoRA. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface AcumuladoRAMapper extends BaseMapperInterface<AcumuladoRADTO> {
    
    void cambiarAbonadoCliente(AcumuladoRADTO dto) throws SQLException, GossanMapperException;
}