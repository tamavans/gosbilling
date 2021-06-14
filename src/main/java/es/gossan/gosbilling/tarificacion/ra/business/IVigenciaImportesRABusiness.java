package es.gossan.gosbilling.tarificacion.ra.business;

import java.util.Date;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.tarificacion.ra.dto.VigenciaImportesRADTO;
import es.gossan.gosbilling.tarificacion.ra.mapper.VigenciaImportesRAMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IVigenciaImportesRABusiness extends IBasicBusiness<VigenciaImportesRADTO, VigenciaImportesRAMapper> {

    Date findExportar(VigenciaImportesRADTO dto) throws BusinessException;
}