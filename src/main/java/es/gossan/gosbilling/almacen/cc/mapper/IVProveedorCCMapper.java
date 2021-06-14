package es.gossan.gosbilling.almacen.cc.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.almacen.cc.dto.IVProveedorCCDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio IVProveedorCC.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IVProveedorCCMapper extends BaseMapperInterface<IVProveedorCCDTO> {

    /**
     * Busca si existe el elemento en el sistema.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 1 si exsite, 0 no existe.
     * @throws GossanMapperException
     */
    Integer exists(IVProveedorCCDTO criteria) throws GossanMapperException, SQLException;

    Integer enUso(IVProveedorCCDTO dto) throws GossanMapperException, SQLException;

}
