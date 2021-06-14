package es.gossan.gosbilling.tarificacion.ra.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.tarificacion.ra.dto.AsigImportesRADTO;
import es.gossan.gosbilling.tarificacion.ra.mapper.AsigImportesRAMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAsigImportesRABusiness extends IBasicBusiness<AsigImportesRADTO, AsigImportesRAMapper> {

    List<AsigImportesRADTO> findExportar(AsigImportesRADTO dto) throws BusinessException;

    void modifyAll(List<AsigImportesRADTO> dtoList) throws BusinessException, RuleException;
}