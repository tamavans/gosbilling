package es.gossan.gosbilling.facturas.bi.bean;

import es.gossan.core.utils.UtilsMessagesEnum;

public enum ModoCobroEnum {
    ADELANTADO(1, "es.gossan.core.generic.combos.modo_cobro_1"),

    VENCIDO(0, "es.gossan.core.generic.combos.modo_cobro_0");

    private Integer valor = 0;
    private String message = "";

    private ModoCobroEnum(int valor, String key) {
        this.valor = valor;
        message = UtilsMessagesEnum.instance.getMessage(key);
    }

    /**
     * @return the valor
     */
    public Integer getValor() {
        return valor;
    }

    /**
     * @return the message
     */
    public String getMessage() {
        return message;
    }

}
