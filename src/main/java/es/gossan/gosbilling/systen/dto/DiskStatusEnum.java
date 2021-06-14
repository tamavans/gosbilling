package es.gossan.gosbilling.systen.dto;

public enum DiskStatusEnum {
    SIN_RIESGO(0), RIESGO(1), RIESGO_IMPORTANTE(2), RIESGO_EXTREMO(3);

    private int estado;

    private DiskStatusEnum(int estado) {
        this.estado = estado;
    }

    public int valor() {
        return estado;
    }
}
