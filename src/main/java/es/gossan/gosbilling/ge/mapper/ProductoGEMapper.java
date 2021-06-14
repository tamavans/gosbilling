package es.gossan.gosbilling.ge.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio ProductoGE.
 * 
 * @author jmsanchezmartagon *
 */
public interface ProductoGEMapper extends BaseMapperInterface<ProductoGEDTO> {

    Long existenProductosNombre(ProductoGEDTO dto) throws SQLException, GossanMapperException;

    Long existenProductosServicios(ProductoGEDTO dto) throws SQLException, GossanMapperException;

    Long existenProductosPaquetes(ProductoGEDTO dto) throws SQLException, GossanMapperException;

    Long existenProductosPlanTarif(ProductoGEDTO dto) throws SQLException, GossanMapperException;

    Long existenProductosConcepto(ProductoGEDTO dto) throws SQLException, GossanMapperException;

}