package es.gossan.gosbilling.llamadas.ra.business;

import java.util.Date;
import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.llamadas.ra.dto.AnomaliaRADTO;
import es.gossan.gosbilling.llamadas.ra.mapper.AnomaliaRAMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAnomaliaRABusiness extends IBasicBusiness<AnomaliaRADTO, AnomaliaRAMapper> {

    void crearAnomaliaCliente(AnomaliaRADTO dto) throws BusinessException;

    void prepararRetasa(AnomaliaRADTO dto) throws BusinessException;

    int prepararRetasaPorBloques(AnomaliaRADTO dto) throws BusinessException;

    Date findIniLlamada(AnomaliaRADTO dto) throws BusinessException;

    Long consultaTotalAnomalias(AnomaliaRADTO dto) throws BusinessException;

    List<AnomaliaRADTO> consultaAgrupadaAnomalias() throws BusinessException;

}