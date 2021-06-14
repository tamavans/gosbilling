package es.gossan.core.exception;

/**
 * Indica que la funcionalidad aún no ha sido implementad pero que está comtemplada para una futura versión.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class NotYetImplemented extends RuntimeException {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 8068996604589814874L;

    public NotYetImplemented(String message) {
        super(message);
    }

}
