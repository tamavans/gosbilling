package es.gossan.core.utils;

public class GosRuleConnectionException extends Exception {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6686908665692013304L;

    public GosRuleConnectionException(String message, Exception ex) {
        super(message, ex);
    }

    public GosRuleConnectionException(String message) {
        super(message);
    }
}
