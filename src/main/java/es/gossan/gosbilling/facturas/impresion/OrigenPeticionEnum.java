package es.gossan.gosbilling.facturas.impresion;

public enum OrigenPeticionEnum {
    SIN_DEFINIR(0),

    DESCARGA_FACTURA(1),

    AREA_CLIENTE(2),

    PROCESO_IMPRESION_PDF(3),

    ENVIO_FACTURA_MASIVO(4),

    SERVICIO_REST(5),

    ENVIO_FACTURA(6);

    private int valor;

    private OrigenPeticionEnum(int v) {
        this.valor = v;
    }

    public int getValor() {
        return valor;
    }

    public static OrigenPeticionEnum find(int valor) {
        OrigenPeticionEnum find = null;

        for (OrigenPeticionEnum item : OrigenPeticionEnum.values()) {
            if (item.getValor() == valor) {
                find = item;
                break;
            }
        }

        return find;
    }
}