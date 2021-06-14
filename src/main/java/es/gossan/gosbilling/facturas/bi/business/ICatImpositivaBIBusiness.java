package es.gossan.gosbilling.facturas.bi.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CatImpositivaBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.CatImpositivaBIMapper;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface ICatImpositivaBIBusiness extends IBasicBusiness<CatImpositivaBIDTO, CatImpositivaBIMapper> {

    final long EXENTO_IVA = 2;
}
