package es.gossan.gosbilling.facturas.bi.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.facturas.bi.dto.FacturaConceptoBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.FacturaConceptoBIMapper;

/**
 * 
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IFacturaConceptoBIBusiness extends IBasicBusiness<FacturaConceptoBIDTO, FacturaConceptoBIMapper> {

    void modificarConcepto(FacturaConceptoBIDTO dto) throws RuleException, BusinessException;
}