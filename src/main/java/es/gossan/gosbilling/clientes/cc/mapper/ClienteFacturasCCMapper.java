package es.gossan.gosbilling.clientes.cc.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.clientes.cc.dto.ClienteFacturasCCDTO;

/** * Contiene las operaciones básicas de la capa de persistencia para el dominio ClienteFacturasCC. * * @author jmsanchezmartagon * */
public interface ClienteFacturasCCMapper extends BaseMapperInterface<ClienteFacturasCCDTO> {

    List<String> validarDelete(ClienteFacturasCCDTO dto) throws GossanMapperException, SQLException;

    Long validarExisteCoRefRemesa(ClienteFacturasCCDTO dto) throws GossanMapperException, SQLException;

    Long validarExisteCliente(ClienteFacturasCCDTO dto) throws GossanMapperException, SQLException;

    Long seUsaEnOtrasFormasDePago(ClienteFacturasCCDTO dto) throws GossanMapperException, SQLException;
}