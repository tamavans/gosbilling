package es.gossan.gosbilling.facturas.bi.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.facturas.bi.dto.AbonadosBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.AbonadosBIMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAbonadosBIBusiness extends IBasicBusiness<AbonadosBIDTO, AbonadosBIMapper> {

    void modificarFacturaInmediata(AbonadosBIDTO dto) throws BusinessException;

    void cambiarAbonadoCliente(AbonadosBIDTO dto) throws BusinessException;

    void baja(AbonadosBIDTO dto) throws BusinessException;

    void rehabilitar(AbonadosBIDTO dto) throws BusinessException;

    void anularBaja(AbonadosBIDTO dto) throws BusinessException;

    void desinstalar(AbonadosBIDTO dto) throws BusinessException, RuleException;
}