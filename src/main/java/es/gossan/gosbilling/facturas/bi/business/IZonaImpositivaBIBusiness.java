package es.gossan.gosbilling.facturas.bi.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.facturas.bi.dto.ZonaImpositivaBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.ZonaImpositivaBIMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. *
 * 
 * * @author jmsanchezmartagon *
 */
public interface IZonaImpositivaBIBusiness extends IBasicBusiness<ZonaImpositivaBIDTO, ZonaImpositivaBIMapper> {

    List<ZonaImpositivaBIDTO> obtenerZonaImpositivaDefault() throws BusinessException;
}