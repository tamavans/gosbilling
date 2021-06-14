package es.gossan.core.business.exception;

public class MailBusinessException extends Exception {

    /**
     * 
     */
    private static final long serialVersionUID = 308086012365458020L;

    public MailBusinessException(String message, String cause) {
        this(message, new Exception(cause));
    }

    public MailBusinessException(String cause, Throwable throwable) {
        super(cause, throwable);
    }
}
