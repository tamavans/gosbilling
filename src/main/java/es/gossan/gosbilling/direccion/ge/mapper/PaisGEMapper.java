package es.gossan.gosbilling.direccion.ge.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio Country.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface PaisGEMapper extends BaseMapperInterface<PaisGEDTO> {

    List<PaisGEDTO> exists(PaisGEDTO criteria) throws GossanMapperException, SQLException;

    /**
     * Comprueba la resctricción de integrida 0 se cumple, en otro caso no.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 0 no existe por tanto se puede borrar, 1 existen elementos no cumple la restricción de integridad.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer erasable(PaisGEDTO criteria) throws GossanMapperException, SQLException;

    List<PaisGEDTO> obtenerPaisDefault() throws GossanMapperException, SQLException;
}
