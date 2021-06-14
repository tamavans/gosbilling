package es.gossan.gosbilling.query.ge.bean;

import es.gossan.core.utils.UtilsMessagesEnum;

public enum TipoQueryEnum {
    PROCEDIMIENTO_VERIFICACION(1), INFORME_CONSULTA(2);

    private long valor;
    private String etiqueta;

    private TipoQueryEnum(int valor) {
        etiqueta = UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.query.tipo.query_" + valor);
        this.valor = valor;
    }

    /**
     * @return the valor
     */
    public long getValor() {
        return valor;
    }

    /**
     * @return the etiqueta
     */
    public String getEtiqueta() {
        return etiqueta;
    }

}
