package es.gossan.gosbilling.cobros.devoluciones.co.business;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;
import es.gossan.gosbilling.facturas.bi.dto.ErroresRecepcionCSBDTO;

public abstract class DevolucionAbstractDecorator implements IDevolucionesBancarias {

    private IDevolucionesBancarias componenteDevolucion;
    
    protected void comprobarRequisitosDecorador(DevolucionDTO dto) throws RuleException{};
    
    protected abstract ErroresRecepcionCSBDTO aplicarDevolucionDecorador(DevolucionDTO dto) throws BusinessException, RuleException;
    
    @Override
    public void comprobarRequisitos(DevolucionDTO dto) throws RuleException {
        this.componenteDevolucion.comprobarRequisitos(dto);
        comprobarRequisitosDecorador(dto);
    }

    @Override
    public ErroresRecepcionCSBDTO aplicarDevolucion(DevolucionDTO dto) throws BusinessException, RuleException {
        ErroresRecepcionCSBDTO error = componenteDevolucion.aplicarDevolucion(dto);
        if (error == null) {
            error = aplicarDevolucionDecorador(dto);
        }
        return error;
    }
    
    public void setComponenteDevolucion(IDevolucionesBancarias componenteDevolucion) {
        this.componenteDevolucion = componenteDevolucion;
    }

}
