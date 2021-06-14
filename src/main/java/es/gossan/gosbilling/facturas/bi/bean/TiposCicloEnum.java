package es.gossan.gosbilling.facturas.bi.bean;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.utils.UtilsMessagesEnum;

public enum TiposCicloEnum {
    SEMANAL("es.gossan.gosbilling.tipo.ciclo.se", "SE", false),

    QUINCENAL("es.gossan.gosbilling.tipo.ciclo.qi", "QI", false),

    MENSUAL("es.gossan.gosbilling.tipo.ciclo.me", "ME", true),

    BIMESTRAL("es.gossan.gosbilling.tipo.ciclo.bi", "BI", false),

    TRIMESTRAL("es.gossan.gosbilling.tipo.ciclo.tr", "TR", false),

    SEMESTRAL("es.gossan.gosbilling.tipo.ciclo.sm", "SM", false),

    ANUAL("es.gossan.gosbilling.tipo.ciclo.an", "AN", false);

    private String valor;
    private String clave;
    private boolean visible;

    private TiposCicloEnum(String clave, String val, boolean visible) {
        this.valor = val;
        this.clave = clave;
        this.visible = visible;
    }

    public String getValor() {
        return valor;
    }

    public String getLabel() {
        // se hace aquí xsi cambia el idioma.
        return UtilsMessagesEnum.instance.getMessage(clave);
    }

    /**
     * @return the visible
     */
    public boolean isVisible() {
        return visible;
    }

    public static final TiposCicloEnum inverse(String valor) {
        if (!StringUtils.isEmpty(valor)) {
            for (TiposCicloEnum item : TiposCicloEnum.values()) {
                if (StringUtils.equalsIgnoreCase(item.getValor(), valor)) {
                    return item;
                }
            }
        }
        return null;
    }
}
