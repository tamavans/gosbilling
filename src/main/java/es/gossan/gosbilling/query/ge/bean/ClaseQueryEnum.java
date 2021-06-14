package es.gossan.gosbilling.query.ge.bean;

import es.gossan.core.utils.UtilsMessagesEnum;

public enum ClaseQueryEnum {
    INSERT(0), UPDATE(1), DELETE(2), SELECT(3);

    private int valor;
    private String etiqueta;

    private ClaseQueryEnum(int valor) {
        etiqueta = UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.query.clase.query_" + valor);
        this.valor = valor;
    }

    /**
     * @return the valor
     */
    public int getValor() {
        return valor;
    }

    /**
     * @return the etiqueta
     */
    public String getEtiqueta() {
        return etiqueta;
    }

}
