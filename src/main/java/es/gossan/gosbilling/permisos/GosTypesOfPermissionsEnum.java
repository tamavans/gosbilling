package es.gossan.gosbilling.permisos;

public enum GosTypesOfPermissionsEnum {

    LOGIN("LOGIN"),

    GENERAL("GENERAL"),

    CLIENTES("CLIENTES"),

    SISTEMA("SISTEMA"),

    ABONADO("ABONADO"),

    INCIDENCIAS("INCIDENCIAS"),

    FACTURA("FACTURA"),

    ALMACEN("ALMACEN"),

    PROVISION("PROVISION"),

    COMERCIAL("COMERCIAL"),

    CALL_CENTER("CALL CENTER"),

    COBROS("COBROS"),

    FACTURACION("FACTURACION"),

    INTEGRACION("INTEGRACION"),

    INCIDENICAS("INCIDENICAS"),

    TARIFICACION("TARIFICACION"),

    PARAMETRIZACION("PARAMETRIZACION"),

    GESTION_COBROS("GESTION COBROS"),

    PROCESOS_DEL_SISTEMA("PROCESOS DEL SISTEMA"),

    GESTION_COMERCIAL("GESTION COMERCIAL"),

    GESTOR_DOCUMENTAL("GESTOR_DOCUMENTAL"),

    LLAMADAS("LLAMADAS"),

    ;

    private String descripcion;

    private GosTypesOfPermissionsEnum(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
