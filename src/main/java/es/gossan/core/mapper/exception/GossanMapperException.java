/**
 * 
 */
package es.gossan.core.mapper.exception;

/**
 * @author jmsanchezmartagon
 *
 */
public class GossanMapperException extends Exception {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1375886897902927665L;

    /**
     * Excepcion al ejecutar el mapper.
     * @param cause motivo
     * @param th excepción
     */
    public GossanMapperException(String cause, Throwable th) {
        super (cause, th);
    }
    
}
