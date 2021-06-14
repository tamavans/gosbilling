package es.gossan.gosbilling.param.cc.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.param.cc.dto.GRPImpresionDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio GRPImpresion.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface GRPImpresionMapper extends BaseMapperInterface<GRPImpresionDTO> {

    /**
     * Busca si existe el grupo de impresión en el sistema.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 1 si exsite, 0 no existe.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer exists(GRPImpresionDTO criteria) throws GossanMapperException, SQLException;

}
