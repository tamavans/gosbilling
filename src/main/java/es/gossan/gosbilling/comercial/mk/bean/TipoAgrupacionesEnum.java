/**
 * 
 */
package es.gossan.gosbilling.comercial.mk.bean;

/**
 * @author jmsanchezmartagon
 * 
 */
public enum TipoAgrupacionesEnum {
    SERVICIOS("S"), CLIENTES("C");

    private String value;

    private TipoAgrupacionesEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }
}
