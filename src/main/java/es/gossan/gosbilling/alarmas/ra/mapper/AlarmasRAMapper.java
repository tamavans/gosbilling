package es.gossan.gosbilling.alarmas.ra.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AlarmasRA. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface AlarmasRAMapper extends BaseMapperInterface<AlarmasRADTO> {

    /**
     * Obtener las alarmas
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<AlarmasRADTO> obtenerAlarmasSMS(AlarmasRADTO dto) throws SQLException, GossanMapperException;

    List<AlarmasRADTO> obtenerAvisosPendientes() throws SQLException, GossanMapperException;

    /**
     * actualiza las alarmas durante el proceso de envío, si boolejecutado es 0 o 3
     * 
     * @param dto
     * @throws SQLException
     * @throws GossanMapperException
     */
    void updateProcesoEnvioAlarmaCliente(AlarmasRADTO dto) throws SQLException, GossanMapperException;

    /**
     * actualiza las alarmas durante el proceso de envío, si boolejecutado es 1
     * 
     * @param dto
     * @throws SQLException
     * @throws GossanMapperException
     */
    void updateProcesoEnvioAlarma(AlarmasRADTO dto) throws SQLException, GossanMapperException;

    void cambiarAbonadoCliente(AlarmasRADTO dto) throws SQLException, GossanMapperException;

    /**
     * 
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<AlarmasRADTO> obtenerAlamarmas4ProcesoEnvio(AlarmasRADTO dto) throws SQLException, GossanMapperException;

    void deleteBaja(AlarmasRADTO dto) throws SQLException, GossanMapperException;

}