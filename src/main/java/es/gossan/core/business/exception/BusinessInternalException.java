package es.gossan.core.business.exception;

/**
 * 
 * @author jmsanchezmartagon
 * 
 */
public class BusinessInternalException extends Exception {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2803468215123905087L;

    /**
     * @param cause
     * @param th
     */
    public BusinessInternalException(String cause, Throwable th) {
        super(cause, th);
    }

    /**
     * No usar para excepciones internas para no perder la traza.
     * 
     * @param cause
     */
    public BusinessInternalException(String cause) {
        super(cause);
    }

    /**
     * 
     * @param th
     */
    public BusinessInternalException(Throwable th) {
        super(th);
    }
}
