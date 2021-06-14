package es.gossan.gosbilling.cobros.co.dto;

import es.gossan.core.utils.UtilsMessagesEnum;

public enum CodigoProcesoPagoSubTipoEnum {

    PAGO_EFECTIVO(1),

    PAGO_TARJETA(2),

    PAGO_TRANSFERENCIA(3),

    PAGO_CHEQUE(4),

    PAYMILL(5),

    PAYPAL(6),

    PAYME(7),

    NO_ESPECIFICADO(0);

    private static final String KEY = "es.gossan.gosbilling.intro.caretera.origenSubTipo_";

    private int id;
    private String name;

    private CodigoProcesoPagoSubTipoEnum(int id) {
        this.id = id;
        this.name = UtilsMessagesEnum.instance.getMessage(KEY + id);
    }

    public static CodigoProcesoPagoSubTipoEnum inverser(Integer id) {
        if (id != null) {
            for (CodigoProcesoPagoSubTipoEnum item : CodigoProcesoPagoSubTipoEnum.values()) {
                if (item.id == id.intValue()) {
                    return item;
                }
            }
        }
        return NO_ESPECIFICADO;
    }

    /**
     * @return the id
     */
    public int getId() {
        return id;
    }

    /**
     * @return the name
     */
    public String getName() {
        return name;
    }

}
