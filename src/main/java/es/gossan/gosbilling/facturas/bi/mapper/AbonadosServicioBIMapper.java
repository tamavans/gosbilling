package es.gossan.gosbilling.facturas.bi.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.facturas.bi.dto.AbonadosServicioBIDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AbonadosSservicioBI. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface AbonadosServicioBIMapper extends BaseMapperInterface<AbonadosServicioBIDTO> {

    /**
     * actualizar el abonado para rehabilitar de la bajas
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    int anularBajaServicio(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    /**
     * Aplica la baja a un servicio.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    int bajaAbonadoServicio(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    /**
     * busca abonado servicios sin tener en cuenta el codsec
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<AbonadosServicioBIDTO> findSinCodSec(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    /**
     * Devuelve el listado de servicio por tipofacturación último codsec.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<AbonadosServicioBIDTO> serviciosParaRehabilitar(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    /**
     * Comprueba que el servicio exista y no esté en baja
     * 
     * @param dto
     * @return devuelve un valor mayor que cero si existe y está activo (fec_h asta null ) en otro caso 0
     * @throws SQLException
     * @throws GossanMapperException
     */
    int existeServicioYNoBaja(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    void eliminarPorAbonado(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    void updateRehabilitacionProrrateo(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    void deleteServiciosNoVinculados(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    List<AbonadosServicioBIDTO> findCCMatch(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    void eliminarSuspensionesVigenteYFuturas(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    void cerrarSuspension(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

}