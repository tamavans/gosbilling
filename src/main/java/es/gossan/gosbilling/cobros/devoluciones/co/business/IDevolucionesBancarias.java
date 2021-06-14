package es.gossan.gosbilling.cobros.devoluciones.co.business;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;
import es.gossan.gosbilling.facturas.bi.dto.ErroresRecepcionCSBDTO;

/**
 * Define un componente de devolución
 * @author jmsanchez
 *
 */
public interface IDevolucionesBancarias {

    void comprobarRequisitos(DevolucionDTO dto) throws RuleException;
    
    ErroresRecepcionCSBDTO aplicarDevolucion(DevolucionDTO dto) throws BusinessException, RuleException;
}
