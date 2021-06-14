package es.gossan.gosbilling.lucene.bean;

import org.apache.commons.lang3.StringUtils;

public enum GosLuCliente {
    COD_CLIENTE("COD_CLIENTE"), NOMBRE("NOMBRE"), PRIMER_APELLIDO("PRIMER_APELLIDO"), SEGUNDO_APELLIDO("SEGUNDO_APELLIDO"), EMAIL("EMAIL"), DNI(
            "DNI"), NIF("NIF"), CIF("CIF"), FAX("FAX"), TELEFONO("TELEFONO"), TELEFONO_SECUNDARIO(
                    "TELEFONO_SECUNDARIO"), OBSERVACIONES("OBSERVACIONES"), FECHA_ALTA("FECHA_ALTA"), FECHA_BAJA(
                            "FECHA_BAJA"), DIR_FACTURACION("DIRECCION_FACTURACION"), DIR_INSTALACION("DIRECCION_INSTALACION"), DIR_PERSONAL(
                                    "DIRECCION_PERSONAL"), DIR_CORRES("DIRECCION_CORRESPONDENCIA"), ARTICULOS("ARTICULOS"), COD_POSTAL(
                                            "CODIGO_POSTAL"), CALLE("CALLE"), TERMINAL("TERMINAL"), NUM_SERIE("NUMERO_SERIE"), REF_ARTICULO(
                                                    "REFERENCIA_ARTICULO"), DOMAIN("DOMAIN"), COD_CLIENTE_PADRE("COD_CLIENTE_PADRE");

    private String name;

    private GosLuCliente(String value) {
        this.name = value;
    }

    public String getValue() {
        return name;
    }

    public static GosLuCliente reverse(String value) {
        for (GosLuCliente item : GosLuCliente.values()) {
            if (StringUtils.equalsIgnoreCase(item.name, value)) {
                return item;
            }
        }
        return null;
    }

    public static String[] toArray() {
        String[] lista = new String[GosLuCliente.values().length];
        for (int i = 0, max = GosLuCliente.values().length; i < max; i++) {
            lista[i] = GosLuCliente.values()[i].getValue();
        }
        return lista;
    }
}
