package es.gossan.gosbilling.facturas.bi.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.facturas.bi.dto.ImpuestoBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.ImpuestoBIMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IImpuestoBIBusiness extends IBasicBusiness<ImpuestoBIDTO, ImpuestoBIMapper> {

    ImpuestoBIDTO obtenerImpuestoConcepto(ImpuestoBIDTO dto) throws BusinessException;

    Double obtenerImpuestoServicio(ImpuestoBIDTO dto) throws BusinessException;
}