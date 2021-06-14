package es.gossan.gosbilling.cobros.devoluciones.co.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;
import es.gossan.gosbilling.facturas.bi.dto.ErroresRecepcionCSBDTO;

public class DevolucionesBancariasBusiness implements IDevolucionesBancariasBussines {

    private IDevolucionesBancarias componenteDevoluciones;

    @Override
    @Transactional(propagation = Propagation.SUPPORTS, rollbackFor = BusinessInternalException.class)
    public void comprobarRequisitos(DevolucionDTO dto) throws RuleException {
        componenteDevoluciones.comprobarRequisitos(dto);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = BusinessInternalException.class)
    public ErroresRecepcionCSBDTO aplicarDevolucion(DevolucionDTO dto) throws BusinessException, RuleException {
        return componenteDevoluciones.aplicarDevolucion(dto);
    }

    public void setComponenteDevoluciones(IDevolucionesBancarias componenteDevoluciones) {
        this.componenteDevoluciones = componenteDevoluciones;
    }

}
