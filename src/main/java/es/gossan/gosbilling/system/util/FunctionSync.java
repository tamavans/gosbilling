package es.gossan.gosbilling.system.util;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;

@FunctionalInterface
public interface FunctionSync<T, R> {
    R apply(T t) throws BusinessException, RuleException;
}
