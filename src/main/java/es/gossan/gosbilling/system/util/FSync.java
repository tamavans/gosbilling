package es.gossan.gosbilling.system.util;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;

public class FSync<D, T, R> extends Sync<D> {

    public R execute(D data, T t, FunctionSync<T, R> f) throws RuleException, BusinessException {
        synchronized (getReference(data)) {
            try {
                return f.apply(t);
            } finally {
                removeReference(data);
            }
        }
    }
}
