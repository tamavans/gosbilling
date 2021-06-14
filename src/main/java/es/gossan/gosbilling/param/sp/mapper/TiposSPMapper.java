package es.gossan.gosbilling.param.sp.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio TiposSP.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface TiposSPMapper extends BaseMapperInterface<TiposSPDTO> {

    /**
     * Busca si existe otro tipo con el mismo nombre en el sistema
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 1 si exsite, 0 no existe.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer exists(TiposSPDTO criteria) throws GossanMapperException, SQLException;

    /**
     * Comprueba la resctricción de integrida 0 se cumple, en otro caso no.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 0 no existe por tanto se puede borrar, 1 existen elementos no cumple la restricción de integridad.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer erasable(TiposSPDTO criteria) throws GossanMapperException, SQLException;
}
