package es.gossan.gosbilling.incidencias.sp.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasSPDTO;
import es.gossan.gosbilling.incidencias.sp.mapper.IncidenciasSPMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IIncidenciasSPBusiness extends IBasicBusiness<IncidenciasSPDTO, IncidenciasSPMapper> {

    /***
     * obtiene el lisatdo de incidencias pendiente dado un cliente / abonado o ambos.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    List<IncidenciasSPDTO> incidenciasPendientes(IncidenciasSPDTO dto) throws BusinessException;

    void cambiarAbonadoCliente(IncidenciasSPDTO dto) throws BusinessException;

    Long tieneIncidencias(IncidenciasSPDTO dto) throws BusinessException;

    Long tieneIncidenciasPendientes(IncidenciasSPDTO dto) throws BusinessException;

    void updateAbono(IncidenciasSPDTO dto) throws BusinessException;
}