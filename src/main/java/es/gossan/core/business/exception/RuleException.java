/**
 * 
 */
package es.gossan.core.business.exception;

/**
 * @author jmsanchezmartagon
 * 
 */
public class RuleException extends BusinessInternalException {

    /**
     * serial uid.
     */
    private static final long serialVersionUID = -2988776607299455364L;

    /**
     * @param message
     * @param throwable
     */
    public RuleException(String message, Throwable throwable) {
        super(message, throwable);
    }

    /**
     * 
     * @param message
     */
    public RuleException(String message) {
        super(message);
    }
}
