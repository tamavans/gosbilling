package es.gossan.gosbilling.param.gs.dto;

/**
 * tipo de parametro.
 * 
 * @author jmsanchezmartagon
 * 
 */
public enum TipoGSEnum {
    SIMPLE(1), MULTIPLE(2), MARCA_ESPECIAL(0);

    private int value;

    private TipoGSEnum(int value) {
        this.value = value;
    }

    public int getValue() {
        return this.value;
    }

    public static TipoGSEnum inverse(int value) {
        if (value == 2) {
            return TipoGSEnum.MULTIPLE;
        } else {
            if (value == 1) {
                return TipoGSEnum.SIMPLE;
            } else {
                return TipoGSEnum.MARCA_ESPECIAL;
            }
        }
    }
}
