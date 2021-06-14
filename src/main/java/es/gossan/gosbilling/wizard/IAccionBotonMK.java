package es.gossan.gosbilling.wizard;

/**
 * pensado para la navegación.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IAccionBotonMK {

    /**
     * Se ejecuta cuando el usuario lanza un accion.
     * 
     * valores -1 error de validación, 0 o mayor opción de navegación.
     * 
     * @return devuelve el outcome para la redirección.
     */
    public int action();
}
