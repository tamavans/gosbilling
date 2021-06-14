package es.gossan.gosbilling.cobros.co.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.cobros.co.dto.ReferenciasRemesaCODTO;
import es.gossan.gosbilling.cobros.co.mapper.ReferenciasRemesaCOMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IReferenciasRemesaCOBusiness extends IBasicBusiness<ReferenciasRemesaCODTO, ReferenciasRemesaCOMapper> {

    void actualizarCuenta(ReferenciasRemesaCODTO dto) throws BusinessException;

    String generaRefRemesa(ReferenciasRemesaCODTO dto);

    int tipoCliente(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException;

    void eliminarMandato(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException;
}