package es.gossan.gosbilling.almacen.cc.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.almacen.cc.dto.IVAlmacenCCDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio IVAlmacenCCDTO.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IVAlmacenCCMapper extends BaseMapperInterface<IVAlmacenCCDTO> {

    /**
     * Busca si existe el grupo de impresión en el sistema.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 1 si exsite, 0 no existe.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer exists(IVAlmacenCCDTO criteria) throws GossanMapperException, SQLException;

    List<IVAlmacenCCDTO> obtenerAlmacenesPorAticulo(IVAlmacenCCDTO criteria) throws GossanMapperException, SQLException;

    Integer enUso(IVAlmacenCCDTO dto) throws GossanMapperException, SQLException;

}
