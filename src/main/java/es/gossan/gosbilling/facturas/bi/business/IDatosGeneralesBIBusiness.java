package es.gossan.gosbilling.facturas.bi.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.facturas.bi.dto.DatosGeneralesBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.DatosGeneralesBIMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IDatosGeneralesBIBusiness extends IBasicBusiness<DatosGeneralesBIDTO, DatosGeneralesBIMapper> {

    public DatosGeneralesBIDTO obtenerDatosGenerales() throws BusinessException;
}