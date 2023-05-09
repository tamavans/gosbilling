package es.gossan.gosbilling.incidencias.sp.business;

import java.io.InputStream;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.incidencias.sp.mapper.IncidenciasPasosSPMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IIncidenciasPasosSPBusiness extends IBasicBusiness<IncidenciasPasosSPDTO, IncidenciasPasosSPMapper> {

    /**
     * crear una incidencia identica a la facilitada por codIncidencia aumentando el codseq.
     * 
     * @param dto
     * @throws BusinessException
     */
    void avanzarIncidencia(IncidenciasPasosSPDTO dto) throws BusinessException;

    /**
     * Avanza la incidencia e inserta un registro actualizado en incidencias asignaciones.
     * 
     * @param dto
     * @throws BusinessException
     */
    void anvanzarIncidenciaTrabajo(IncidenciasPasosSPDTO dto) throws BusinessException;

    /**
     * devuelve un listado de incidencias por tipo de trabajo.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    List<IncidenciasPasosSPDTO> obtenerIncidenciasPorTrabajo(IncidenciasPasosSPDTO dto) throws BusinessException;

    List<IncidenciasPasosSPDTO> obtenerHistorico(IncidenciasPasosSPDTO dto) throws BusinessException;

    List<IncidenciasPasosSPDTO> calendarioIncidencias(IncidenciasPasosSPDTO dto) throws BusinessException;

    List<IncidenciasPasosSPDTO> obtenerIncidenciasDevolucionesComunicacion(IncidenciasPasosSPDTO dto) throws BusinessException;

    List<IncidenciasPasosSPDTO> find4Home(IncidenciasPasosSPDTO dto) throws BusinessException;

    Long obtenerCodSecMax(IncidenciasPasosSPDTO dto) throws BusinessException;

    void lanzarNotificaciones(IncidenciasPasosSPDTO dto) throws BusinessException, RuleException;

    void lanzarNotificaciones(IncidenciasPasosSPDTO dto, String preSubject) throws BusinessException, RuleException;

    void loadExtraData(List<IncidenciasPasosSPDTO> list, int ini, int max) throws BusinessException;

    InputStream generarInforme(String informe, Long codIncidencia) throws BusinessException, RuleException;

    Long incidenciasAbiertasImpagados(IncidenciasPasosSPDTO dto) throws BusinessException;

    Date maxFecIntroduccion() throws GossanMapperException, SQLException;

    Date minFecIntroduccion() throws GossanMapperException, SQLException;

}