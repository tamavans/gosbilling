package es.gossan.gosbilling.cobros.co.dto;

import es.gossan.core.utils.UtilsMessagesEnum;

/**
 * Indica el código del proceso de pago en la operaicon de vfn_pago
 * 
 * @author jmsanchezmartagon
 * 
 */
public enum CodigoProcesoPagoEnum {

    PASO_COBROS(1), AJUSTE_INTERNO(2), PAGO_MANUAL(3), PAGO_BANCARIO(4), PAGO_TARJETA(5),

    PREPAGO_TELEFONICO(6),

    REFINANCIACION(7), // 7

    ABONO(8), // 8

    PAGO_TRANSFERENCIA(20),

    INGRESO_A_CUENTA(21),

    AMORTIZACION(22),

    PAYMILL(23),

    PAGO_CHEQUE(24),

    PAYPAL(25),

    PAYME(26),

    SUBVENCION_KIT_DIGITAL(27),

    NO_ESPECIFICADO(0);

    private static final String KEY = "es.gossan.gosbilling.intro.caretera.origen_";

    private int id;
    private String name;

    private CodigoProcesoPagoEnum(int id) {
        this.id = id;
        this.name = UtilsMessagesEnum.instance.getMessage(KEY + id);
    }

    public static CodigoProcesoPagoEnum inverser(Integer id) {
        if (id != null) {
            for (CodigoProcesoPagoEnum item : CodigoProcesoPagoEnum.values()) {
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
