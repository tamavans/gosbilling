package es.gossan.gosbilling.cobros.co.dto;

import es.gossan.core.utils.UtilsMessagesEnum;

/**
 * Posibles valores del campo cod_origen_intro_cartera de la tabla co_intro_cartera
 * 
 * VER --->>> CodigoProcesoPagoEnum
 * 
 * @author jmsanchezmartagon
 * 
 */
@Deprecated
public enum OrigenIntroEnum {
    PASO_COBROS(1l), AJUSTE_INTERNO(2l), PAGO_MANUAL(3l), PAGO_BANCARIO(4l), PAGO_TARJETA(5l), REFINANCIACIONES(7l), ABONO(8l);

    private static final String KEY = "es.gossan.gosbilling.intro.caretera.origen_";

    private String name;
    private long id;

    private OrigenIntroEnum(long id) {
        this.id = id;
        this.name = UtilsMessagesEnum.instance.getMessage(KEY + id);
    }

    public static OrigenIntroEnum inverser(Long id) {
        if (id != null) {
            for (OrigenIntroEnum item : OrigenIntroEnum.values()) {
                if (item.id == id.longValue()) {
                    return item;
                }
            }
        }
        return null;
    }

    /**
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * @return the id
     */
    public long getId() {
        return id;
    }

}
