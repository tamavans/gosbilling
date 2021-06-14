package es.gossan.gosbilling.provision.pr.dto;

/**
 * Actualmente soportamos dos tipos M340 fichero de texto que generamos de 0 o a partir de otro M340
 * 
 * o bien Suministro Inmediato de Información del IVA
 * 
 * @author jmsanchez
 *
 */
public enum TipoLibroIVA {

    M340(0),

    SII(1);

    private int valor;

    private TipoLibroIVA(int valor) {
        this.valor = valor;
    }

    public int getValor() {
        return valor;
    }
}
