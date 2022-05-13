package es.gossan.gosbilling.alarmas.ra.business;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;
import es.gossan.gosbilling.alarmas.ra.mapper.AlarmasRAMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAlarmasRABusiness extends IBasicBusiness<AlarmasRADTO, AlarmasRAMapper> {

    List<AlarmasRADTO> obtenerAlarmasSMS(AlarmasRADTO dto) throws BusinessException;

    List<AlarmasRADTO> obtenerAvisosPendientes() throws BusinessException;

    /**
     * actualiza las alarmas durante el proceso de envío, si boolejecutado es 0 o 3
     * 
     * @param dto
     * @throws SQLException
     * @throws GossanMapperException
     */
    void updateProcesoEnvioAlarmaCliente(AlarmasRADTO dto) throws BusinessException;

    /**
     * actualiza las alarmas durante el proceso de envío, si boolejecutado es 1
     * 
     * @param dto
     * @throws SQLException
     * @throws GossanMapperException
     */
    void updateProcesoEnvioAlarma(AlarmasRADTO dto) throws BusinessException;

    /**
     * devuelve las alarmas pendientes de envío.
     * 
     * @return
     * @throws BusinessException
     */
    List<AlarmasRADTO> obtenerAlamarmas4ProcesoEnvio(AlarmasRADTO dto) throws BusinessException;

    void borrarBaja(AlarmasRADTO dto) throws BusinessException;

    void cambiarAbonadoCliente(AlarmasRADTO alarmaRA) throws BusinessException;
}