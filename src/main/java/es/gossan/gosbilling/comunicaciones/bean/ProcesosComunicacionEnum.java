package es.gossan.gosbilling.comunicaciones.bean;

import es.gossan.core.utils.UtilsMessagesEnum;

public enum ProcesosComunicacionEnum {
    PROCESO_GEN_ALARMA_DEVOLUCIONES("es.gossan.gosbilling.comunicaciones.generar.procesos.gen.dev"),

    PROCESO_AVANZAR_INCIDENCIAS("es.gossan.gosbilling.comunicaciones.generar.procesos.avanzar.incidencias");

    private String label;

    private ProcesosComunicacionEnum(String key) {
        this.label = UtilsMessagesEnum.instance.getMessage(key);
    }

    /**
     * @return the nombre
     */
    public String getLabel() {
        return label;
    }

    public static ProcesosComunicacionEnum inverse(Integer value) {
        if (value != null) {
            for (ProcesosComunicacionEnum p : ProcesosComunicacionEnum.values()) {
                if (value.intValue() == p.ordinal()) {
                    return p;
                }
            }
        }
        return null;
    }
}
