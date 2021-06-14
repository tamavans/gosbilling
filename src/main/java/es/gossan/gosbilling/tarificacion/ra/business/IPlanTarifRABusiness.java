package es.gossan.gosbilling.tarificacion.ra.business;

import java.io.InputStream;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.tarificacion.ra.dto.PlanTarifRADTO;
import es.gossan.gosbilling.tarificacion.ra.mapper.PlanTarifRAMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IPlanTarifRABusiness extends IBasicBusiness<PlanTarifRADTO, PlanTarifRAMapper> {

    InputStream exportarPlanTarifario(PlanTarifRADTO dto) throws BusinessException;

    InputStream exportarPlanTarifarioEXCEL(PlanTarifRADTO dto) throws BusinessException;
}