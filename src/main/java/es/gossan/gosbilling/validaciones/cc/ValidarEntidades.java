package es.gossan.gosbilling.validaciones.cc;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;

public interface ValidarEntidades<E> {
    public void validar(E dto) throws RuleException, BusinessException;
}
