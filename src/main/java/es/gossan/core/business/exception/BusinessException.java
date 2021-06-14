/**
 * 
 */
package es.gossan.core.business.exception;

/**
 * @author jmsanchezmartagon
 * 
 */
public class BusinessException extends BusinessInternalException {

    /**
     * serial uid.
     */
    private static final long serialVersionUID = -1544417806221754012L;
    private String[] args = null;

    /**
     * @param cause
     *            indica la causa del error (será un dato interno).
     * @param message
     *            mensaje al usuario.
     */
    public BusinessException(String message, String cause) {
        this(message, new Exception(cause), true);
    }

    public BusinessException(String message, String cause, boolean envioMail) {
        this(message, new Exception(cause), envioMail);
    }

    public BusinessException(String cause, Throwable throwable) {
        this(cause, throwable, true);
    }

    /**
     * 
     * @param message
     * @param throwable
     */
    public BusinessException(String cause, Throwable throwable, boolean envioMail) {
        super(cause, throwable);
    }

    public BusinessException(String cause, Throwable th, String... args) {
        this(cause, th);
        this.args = args;
    }

    /**
     * @return the args
     */
    public String[] getArgs() {
        return args;
    }

}
