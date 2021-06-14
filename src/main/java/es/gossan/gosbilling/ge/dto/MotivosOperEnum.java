package es.gossan.gosbilling.ge.dto;

/**
 * Codigo de la operacion (1-baja, 2-rehabilitacion)
 * 
 * @author jmsanchezmartagon
 * 
 */
public enum MotivosOperEnum {
    BAJA_ABONADO(1l), REHABILITAR_ABONADO(2l);

    private long valor;

    private MotivosOperEnum(long valor) {
        this.valor = valor;
    }

    public long getValor() {
        return this.valor;
    }
}
