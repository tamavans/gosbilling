package es.gossan.gosbilling.direccion.ge.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio Town.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface LocalidadGEMapper extends BaseMapperInterface<LocalidadGEDTO> {
    /**
     * devuelve un listado con los coincidentes.
     * 
     * @param criteria
     * @return listado de registros que coinciden con los criterios
     * @throws GossanMapperException
     */
    List<LocalidadGEDTO> exists(LocalidadGEDTO criteria) throws GossanMapperException, SQLException;

    /**
     * Busca si existe el código postal en el sistema.
     * 
     * @param criteria
     *            criterios, informar el código postal.
     * @return 1 si exsite, 0 no existe.
     * @throws GossanMapperException
     */
    Integer existsPostalCode(LocalidadGEDTO criteria) throws GossanMapperException, SQLException;

    /***
     * Obtiene el codigo y el nombre de la localidad. Minima información para mostrar los combos en pantalla.
     * 
     * @param localidad
     *            usa para filtrar el parametro name.
     * @return listado de localidades que cumplen con el filtro.
     * @throws GossanMapperException
     * @throws SQLException
     */
    List<LocalidadGEDTO> obtenerCombo(LocalidadGEDTO localidad) throws GossanMapperException, SQLException;

    // Elimina los códigos postales asociados a la localidad
    void deleteCodigoPostal(LocalidadGEDTO localidad) throws GossanMapperException, SQLException;

    /**
     * Comprueba que no existen dependencias para mantener la integridad referencial al realizar el borrado.
     * 
     * @param dto
     * @return 1 si exsite, 0 no existe.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Long erasable(LocalidadGEDTO dto) throws GossanMapperException, SQLException;
}
