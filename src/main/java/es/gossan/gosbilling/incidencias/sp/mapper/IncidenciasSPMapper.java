package es.gossan.gosbilling.incidencias.sp.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasSPDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio IncidenciasSP. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IncidenciasSPMapper extends BaseMapperInterface<IncidenciasSPDTO> {

    List<IncidenciasSPDTO> incidenciasPendientes(IncidenciasSPDTO dto) throws SQLException, GossanMapperException;

    void updateAbono(IncidenciasSPDTO dto) throws SQLException, GossanMapperException;

    int cambiarAbonadoCliente(IncidenciasSPDTO dto) throws SQLException, GossanMapperException;

    /**
     * El codigo de abonado y cliente será obligatorio para realizar la consulta.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    Long tieneIncidencias(IncidenciasSPDTO dto) throws SQLException, GossanMapperException;

    /**
     * El codigo de abonado y cliente será obligatorio para realizar la consulta.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    Long tieneIncidenciasPendientes(IncidenciasSPDTO dto) throws SQLException, GossanMapperException;
}