package es.gossan.gosbilling.simulacion.facturas.bi.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.simulacion.facturas.bi.dto.FacturaSimulacionAbonadoBIDTO;
import es.gossan.gosbilling.simulacion.facturas.bi.mapper.FacturaSimulacionAbonadoBIMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IFacturaSimulacionAbonadoBIBusiness extends IBasicBusiness<FacturaSimulacionAbonadoBIDTO, FacturaSimulacionAbonadoBIMapper> {

    /**
     * Borra todas las facturas simulacion abonados
     * 
     * @return
     * @throws BusinessException
     */
    int deleteAll() throws BusinessException;
}