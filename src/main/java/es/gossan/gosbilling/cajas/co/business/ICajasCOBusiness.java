package es.gossan.gosbilling.cajas.co.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.cajas.co.dto.CajasCODTO;
import es.gossan.gosbilling.cajas.co.mapper.CajasCOMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ICajasCOBusiness extends IBasicBusiness<CajasCODTO, CajasCOMapper> {

    boolean operacionesEnCurso(CajasCODTO dto) throws BusinessException;

    CajasCODTO cajaActiva() throws BusinessException, RuleException;

    boolean bloquearCaja(Long codCaja);

    void liberarCaja(Long codCaja);

    boolean estaBloqueada(Long codCaja);
}