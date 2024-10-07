package es.gossan.gosbilling.asignar.valores.cc;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;

public interface AsignarValoresEntidades<E> {
    public void asignarValores(E dto) throws RuleException, BusinessException;
}
