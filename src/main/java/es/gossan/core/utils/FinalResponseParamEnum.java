/**
 * 
 */
package es.gossan.core.utils;

/**
 * 
 * Contiene las claves de los parametros que el servidor devuelve al cliente.
 * 
 * @author jmsanchezmartagon
 * 
 */
public final class FinalResponseParamEnum {

    /*
     * No se debe instanciar esta clase.
     */
    private FinalResponseParamEnum() {
    }

    /* LOGIN */
    /**
     * Contiene el resultado de la operación de login.
     */
    public static final String LOGGED_IN = "loggedIn";
    /**
     * Contiene el resultado de la operación de login.
     */
    public static final String ERROR_VALIDACION = "errorValidation";
    public static final String ERROR_RECURSO_DESACTUALIZADO = "errorRecrusoDesactualizado";

    /**
     * indica que la operacion ha finalizado bien
     */
    public static final String SUCCESS = "success";
    public static final String URLOPEN = "urlOpen";

    public static final String CONFIRMACION = "confirmacion";
    public static final String TIPO_IMPRESION = "tipoImpresion";

}
