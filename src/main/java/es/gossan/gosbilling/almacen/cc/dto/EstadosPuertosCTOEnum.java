package es.gossan.gosbilling.almacen.cc.dto;

public enum EstadosPuertosCTOEnum {

    LIBRE(0),

    OCUPADO(1),

    BAJA(2),

    BLOQUEADO(3);

    private final int id;

    private EstadosPuertosCTOEnum(int i) {
        id = i;
    }

    public int valor() {
        return id;
    }

    public static EstadosPuertosCTOEnum inverse(int i) {
        for (EstadosPuertosCTOEnum e : EstadosPuertosCTOEnum.values()) {
            if (i == e.id)
                return e;
        }
        return null;
    }

    public static boolean esLibre(Integer i) {
        if (i != null)
            return (i.intValue() == BAJA.id || i.intValue() == LIBRE.id);
        return false;
    }
}
