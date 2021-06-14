package es.gossan.gosbilling.param.re.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.param.re.dto.TipoInformeREDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio TipoInformeRE.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface TipoInformeREMapper extends BaseMapperInterface<TipoInformeREDTO> {

    /**
     * Busca si existe otro estado en el sistema con el mismo nombre.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 1 si exsite, 0 no existe.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer exists(TipoInformeREDTO criteria) throws GossanMapperException, SQLException;

    /**
     * Comprueba la resctricción de integrida 0 se cumple, en otro caso no.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 0 no existe por tanto se puede borrar, 1 existen elementos no cumple la restricción de integridad.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer erasable(TipoInformeREDTO criteria) throws GossanMapperException, SQLException;

}
