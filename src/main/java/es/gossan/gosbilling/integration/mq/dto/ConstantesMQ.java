package es.gossan.gosbilling.integration.mq.dto;

public abstract class ConstantesMQ {

    public abstract class Queues {
        public static final long CREAR_CLIENTE = 1l;
        public static final long EDITAR_CLIENTE = 2l;
        public static final long ELIMINAR_CLIENTE = 3l;
        public static final long BAJA_CLIENTE = 4l;
        public static final long REHABILITAR_CLIENTE = 5l;
        public static final long BLOQUEAR_CLIENTE = 6l;
        public static final long DESBLOQUEAR_CLIENTE = 7l;
        public static final long CREAR_ABONADO = 8l;
        public static final long EDITAR_ABONADO = 9l;
        public static final long ELIMINAR_ABONADO = 10l;
        public static final long BAJA_ABONADO = 11l;
        public static final long ANULAR_BAJA_ABONADO = 12l;
        public static final long REHABILITAR_ABOANDO = 13l;
        public static final long INSTALAR_ABONADO = 14l;
        public static final long DESINSTALAR_ABONADO = 15l;
        public static final long CREAR_SUSPENSIÓN_ABONADO = 16l;
        public static final long EDITAR_SUSPENSIÓN_ABONADO = 17l;
        public static final long ELIMINAR_SUSPENSIÓN = 18l;
        public static final long CREAR_SERVICIO_OPCIONAL_ABONADO = 19l;
        public static final long EDITAR_SERVICIO_OPCIONAL_ABONADO = 20l;
        public static final long ELIMINAR_SERVICIO_OPCIONAL_ABONADO = 21l;
        public static final long DEVOLUCION = 22l;
        public static final long PAGO = 23l;
        /**
         * @deprecated Cuando Parlem deje de usar la versión legacy de Paymefy se puede eliminar
         */
        @Deprecated
        public static final long PAGO_MANUAL_PAYMEFY = 24l;
        public static final long PASO_A_COBROS = 25l;
        public static final long DIARIA = 26l;
        public static final long CREAR_CARGO_EXTRA = 27l;
        public static final long EDITAR_CARGO_EXTRA = 28l;
        public static final long ELIMINAR_CARGO_EXTRA = 29l;

        public static final long MASMOVIL_LINEA_MOVIL_NUEVA = 100l;

        public static final long MASMOVIL_LINEA_MOVIL_PORTABILIDAD = 101l;
    }

    public abstract class AttributesJSON {
        public static final String REFRENCIA = "referencia";
        public static final String ICCID = "iccid";
        public static final String DOMAIN = "domain";
        public static final String COD_ABONADO = "codAbonado";
        public static final String COD_CONTRATO = "codContrato";
        public static final String COD_CLIENTE = "codCliente";
        public static final String NUM_FACTINTERNO = "numFactInterno";
        public static final String COD_EJECUCION = "codEjecucion";
    }

}
