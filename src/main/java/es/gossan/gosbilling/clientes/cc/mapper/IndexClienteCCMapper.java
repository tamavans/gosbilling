package es.gossan.gosbilling.clientes.cc.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksAtributosCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;

public interface IndexClienteCCMapper {

    /**
     * obitiene los datos necesarios para crear un indice de clientes.
     * 
     * @return listado de clientes a indexar
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<ClienteCCDTO> getForIndex(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * Se mantiene la query en cliente para evitar el exceso de inyecciones por la indexación. obtine el txtTerminal de los aboonos que pertenecen al
     * cliente.
     * 
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<AbonadosCCDTO> getAbonadoForIndex(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * Se mantiene la query en cliente para evitar el exceso de inyecciones por la indexación.
     * 
     * obtine el referenicas y numeros de series asociados al cliente.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<AbonadoArticuloCCDTO> getRefSerieForIndex(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * busqueda para indexar las calles de un cliente
     * 
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<DireccionClienteCCDTO> findToIndex(DireccionClienteCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * Localiza todos los equipos asignados a un cliente, esta query se usa para la indexación.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<IVStocksAtributosCCDTO> findArtiCliAttIndex(IVStocksAtributosCCDTO dto) throws SQLException, GossanMapperException;

}
