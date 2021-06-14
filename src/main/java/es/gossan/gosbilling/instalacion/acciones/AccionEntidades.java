package es.gossan.gosbilling.instalacion.acciones;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;

public interface AccionEntidades<E> {
    public void realizarAccion(E dto) throws RuleException, BusinessException;
}
