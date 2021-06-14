package es.gossan.gosbilling.almacen.cc.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.almacen.cc.dto.IVCATArticulosCCDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio IVAlmacenCCDTO.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IVCATArticulosCCMapper extends BaseMapperInterface<IVCATArticulosCCDTO> {

    long exists(IVCATArticulosCCDTO dto) throws SQLException, GossanMapperException;

    long isUsed(IVCATArticulosCCDTO dto) throws SQLException, GossanMapperException;

}
