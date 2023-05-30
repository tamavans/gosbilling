package es.gossan.gosbilling.process.bean;

import org.apache.commons.lang3.StringUtils;

public class AccionesSistemaProcesos {

    public enum FACTURACION {

        // valor del combo, label del combo
        ARRANCAR_PROCESO("arrancar", "es.gossan.gosbilling.procesos.sistema.operaciones.facturacion.arrancar.proceso"),

        PARAR_PROCESO("parar", "es.gossan.gosbilling.procesos.sistema.operaciones.facturacion.parar.proceso"),

        // BACKUP("bakup", "es.gossan.gosbilling.procesos.sistema.operaciones.facturacion.backup.facturacion"),

        PROCESO_CLIENTE("cliente", "es.gossan.gosbilling.procesos.sistema.operaciones.facturacion.arrancar.proceso.cliente"),

        PASO_A_CONTABILIDAD("contabilidad", "es.gossan.gosbilling.procesos.sistema.operaciones.facturacion.paso.contabilidad"),

        MOSTRAR_FICHEROS_CONTABLES("mostrar_contabilidad", "es.gossan.gosbilling.procesos.sistema.operaciones.facturacion.paso.contabilidad.mostrar"),

        // key combo label
        ELIMINAR_SIMULACIONES("eliminar_simulacion", "es.gossan.gosbilling.procesos.sistema.operaciones.facturacion.eliminar.simulacion"),

        MOSTRAR_IMPRESIONES("mostrar_impresiones", "es.gossan.gosbilling.procesos.sistema.operaciones.facturacion.mostrar.impresiones"),

        // IMPRESION("impresion", "es.gossan.gosbilling.procesos.sistema.operaciones.facturacion.impresion.facturas"),

        // ENVIO("envio", "es.gossan.gosbilling.procesos.sistema.operaciones.facturacion.envio.facturas");
        MOSTRAR_LOG_MAIL("mostrar_log_mail", "es.gossan.gosbilling.procesos.sistema.operaciones.facturacion.mostrar.log.mail"),

        DESHACER_FACTURACION("des_facturacion", "es.gossan.gosbilling.procesos.sistema.operaciones.facturacion.deshacer_facturacion");

        private String keyMessage;
        private String value; // Valor del parametro en bbdd. GSPARAM

        private FACTURACION(String value, String keyMessage) {
            this.keyMessage = keyMessage;
            this.value = value;
        }

        /**
         * @return the message
         */
        public String getKeyMessage() {
            return keyMessage;
        }

        /**
         * @return the value
         */
        public String getValue() {
            return value;
        }

        public static FACTURACION inverse(String value) {
            if (!StringUtils.isBlank(value)) {
                for (FACTURACION item : FACTURACION.values()) {
                    if (StringUtils.equalsIgnoreCase(item.getValue(), value)) {
                        return item;
                    }
                }
            }
            return null;
        }
    }

    public enum TARIFICACION {
        ARRANCAR_PROCESO("arrancar", "es.gossan.gosbilling.procesos.sistema.operaciones.tarificacion.arrancar.proceso"),

        PARAR_PROCESO("parar", "es.gossan.gosbilling.procesos.sistema.operaciones.tarificacion.parar.proceso"),

        ARRANCAR_CLIENTE_RA_TARIF("cliente", "es.gossan.gosbilling.procesos.sistema.operaciones.tarificacion.cliente.tarif"),

        ARRANCAR_CLIENTE_RA_ANOMALIA("anomalia", "es.gossan.gosbilling.procesos.sistema.operaciones.tarificacion.cliente.anomalia");

        // ,ARRANCAR_GEN_ALARMA_PREPAGO("prepago", "es.gossan.gosbilling.procesos.sistema.operaciones.tarificacion.alarma.prepago");

        private String keyMessage;
        private String value; // Valor del parametro en bbdd. GSPARAM

        private TARIFICACION(String value, String keyMessage) {
            this.keyMessage = keyMessage;
            this.value = value;
        }

        /**
         * @return the message
         */
        public String getKeyMessage() {
            return keyMessage;
        }

        /**
         * @return the value
         */
        public String getValue() {
            return value;
        }

        public static TARIFICACION inverse(String value) {
            if (!StringUtils.isBlank(value)) {
                for (TARIFICACION item : TARIFICACION.values()) {
                    if (StringUtils.equalsIgnoreCase(item.getValue(), value)) {
                        return item;
                    }
                }
            }
            return null;
        }
    }

    public enum COBROS {
        PASO_A_COBRO("cobro", "es.gossan.gosbilling.procesos.sistema.operaciones.cobros.paso.cobros"),

        GENERAR_CSB("csb", "es.gossan.gosbilling.procesos.sistema.operaciones.cobros.generar.csb"),

        GENERAR_CSB_EXTRAORDINARIO("extraordinario", "es.gossan.gosbilling.procesos.sistema.operaciones.cobros.generar.csb.extraordinario"),

        CARGOS_EN_TARJETA("cargos_en_tarjeta", "es.gossan.gosbilling.procesos.sistema.operaciones.cobros.cobros.en.tarjeta"),

        RECEPCION_CSB("recepcion", "es.gossan.gosbilling.procesos.sistema.operaciones.cobros.recepcion.csb"),

        MOSTRAR_CSB("mostrar_csb", "es.gossan.gosbilling.procesos.sistema.operaciones.cobros.mostrar_csb"),

        PASO_A_CONTABILIDAD("contabilidad", "es.gossan.gosbilling.procesos.sistema.operaciones.cobros.paso.contabilidad"),

        MOSTRAR_FICHEROS_CONTABLES("mostrar_contabilidad", "es.gossan.gosbilling.procesos.sistema.operaciones.facturacion.paso.contabilidad.mostrar"),

        DESHACER_PASO_A_COBROS("des_paso_cobros", "es.gossan.gosbilling.procesos.sistema.operaciones.facturacion.deshacer_paso_a_cobros"),

        DESHACER_REMESA("des_remesa", "es.gossan.gosbilling.procesos.sistema.operaciones.cobros.deshacer_remesa"),

        ENVIAR_FACTURAS_ELECTRONICAS("enviar_facturas_electronicas",
                "es.gossan.gosbilling.procesos.sistema.operaciones.cobros.enviar_facturas_electronicas");

        private String keyMessage;
        private String value; // Valor del parametro en bbdd. GSPARAM

        private COBROS(String value, String keyMessage) {
            this.keyMessage = keyMessage;
            this.value = value;
        }

        /**
         * @return the message
         */
        public String getKeyMessage() {
            return keyMessage;
        }

        /**
         * @return the value
         */
        public String getValue() {
            return value;
        }

        public static COBROS inverse(String value) {
            if (!StringUtils.isBlank(value)) {
                for (COBROS item : COBROS.values()) {
                    if (StringUtils.equalsIgnoreCase(item.getValue(), value)) {
                        return item;
                    }
                }
            }
            return null;
        }
    }

    // No será instanciable, clase de enumerados
    private AccionesSistemaProcesos() {
    }

}
