package es.gossan.gosbilling.cajas.co.business;

import java.util.Hashtable;
import java.util.Map;

import es.gossan.core.jsf.utils.JSFUtils;

/**
 * Controla el bloqueo de una caja, una caja está bloqueada si está en el mapa y el tiempo de bloqueo no ha superado el tiemout.
 * 
 * @author jmsanchezmartagon
 * 
 */
public enum ControladorCajasEnum {
    instance;

    // tiempo en milisegundos mili - seg - min
    private final long TIME_OUT = 1000 * 60 * 10;

    private Map<String, Long> cajasBloqueadas;

    private ControladorCajasEnum() {
        cajasBloqueadas = new Hashtable<>();
    }

    public synchronized boolean bloquearCaja(Long codCaja) {
        if (codCaja != null) {
            final String keyCajaBloqueada = getKeyCajaBloqueada(codCaja);
            Long time = cajasBloqueadas.get(keyCajaBloqueada);
            if (time == null || time + TIME_OUT - System.currentTimeMillis() < 0) {
                cajasBloqueadas.put(keyCajaBloqueada, System.currentTimeMillis());
                return true;
            }
        }
        return false;
    }

    public void liberarCaja(Long codCaja) {
        if (codCaja != null) {
            cajasBloqueadas.remove(getKeyCajaBloqueada(codCaja));
        }
    }

    public boolean estaBloqueada(Long codCaja) {
        if (codCaja != null) {
            Long time = cajasBloqueadas.get(getKeyCajaBloqueada(codCaja));
            if (time == null || time + TIME_OUT - System.currentTimeMillis() < 0) {
                return false;
            }
        } else {
            return false;
        }
        return true;
    }

    private String getKeyCajaBloqueada(Long codCaja) {
        final String sessionName = JSFUtils.instance.getUser().getSessionProfile().name();
        return sessionName.concat(String.valueOf(codCaja));
    }
}
