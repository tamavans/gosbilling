package es.gossan.gosbilling.param.re.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.param.re.dto.InformesREDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio InformesRE.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface InformesREMapper extends BaseMapperInterface<InformesREDTO> {
    /**
     * Busca si existe otro estado en el sistema con el mismo nombre.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 1 si exsite, 0 no existe.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer exists(InformesREDTO criteria) throws GossanMapperException, SQLException;

    /**
     * Comprueba la resctricción de integrida 0 se cumple, en otro caso no.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 0 no existe por tanto se puede borrar, 1 existen elementos no cumple la restricción de integridad.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer erasable(InformesREDTO criteria) throws GossanMapperException, SQLException;

    /**
     * Añade un permiso a un informe, solo lo podrán ver aquellos usuarios con ese permiso
     * 
     * @param dto
     * @throws GossanMapperException
     * @throws SQLException
     */
    void anadirPermiso(InformesREDTO dto) throws GossanMapperException, SQLException;

    /**
     * Deuvelve una lista de elementos únicos con los permisos asignados a los informes.
     * 
     * @return
     * @throws GossanMapperException
     * @throws SQLException
     */
    List<String> listarPermisos() throws GossanMapperException, SQLException;
}
