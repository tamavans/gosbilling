package es.gossan.core.utils.bean;

/**
 * Interfaz que permite la sincroncización entre dos componentes, a través de la accion.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface CallBackAction {

    /***
     * Operación que se lanza cuando lo determina el bean padre.
     */
    void action();
}
