package es.gossan.gosbilling.wizard;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.jsf.utils.StaticRed;

public enum EstadosMKEnum {
    instance;

    private Map<String, Map<String, List<String>>> grafos = null;

    private EstadosMKEnum() {
        grafos = new HashMap<String, Map<String, List<String>>>();
        Map<String, List<String>> estados = null;
        // CREAR CUOTA.
        // estados = new HashMap<String, List<String>>();
        // grafos.put(GrafosEstadosMKEnum.CREAR_CUOTA.name(), estados);
        // estados.put(StaticRed.INI_CREAR_CUOTA, Arrays.asList(StaticRed.CREAR_PAQUETE, StaticRed.BUSCAR_PAQUETE));
        // estados.put(StaticRed.CREAR_PAQUETE, Arrays.asList(StaticRed.ELECCION_PAQUETE));
        // estados.put(StaticRed.BUSCAR_PAQUETE, Arrays.asList(StaticRed.ELECCION_PAQUETE));
        // estados.put(StaticRed.ELECCION_PAQUETE, Arrays.asList(StaticRed.CREAR_SERVICIO, StaticRed.BUSCAR_SERVICIO));
        // estados.put(StaticRed.CREAR_SERVICIO, Arrays.asList(StaticRed.CREAR_CUOTA));
        // estados.put(StaticRed.BUSCAR_SERVICIO, Arrays.asList(StaticRed.CREAR_CUOTA));
        // estados.put(StaticRed.CREAR_CUOTA, Arrays.asList(StaticRed.FIN_CREAR_CUOTA));
        // estados.put(StaticRed.FIN_CREAR_CUOTA, Arrays.asList(StaticRed.ELECCION_PAQUETE, StaticRed.HOME));
        //
        // // MODIFICAR CUOTA.
        // estados = new HashMap<String, List<String>>();
        // grafos.put(GrafosEstadosMKEnum.MODIFICAR_CUOTA.name(), estados);
        // estados.put(StaticRed.INI_MODIFICAR_CUOTA, Arrays.asList(StaticRed.BUSCAR_PAQUETE));
        // estados.put(StaticRed.BUSCAR_PAQUETE, Arrays.asList(StaticRed.BUSCAR_SERVICIO));
        // estados.put(StaticRed.BUSCAR_SERVICIO, Arrays.asList(StaticRed.MODIFICAR_CUOTA));
        // estados.put(StaticRed.MODIFICAR_CUOTA, Arrays.asList(StaticRed.VIGENCIA_CUOTA));
        // estados.put(StaticRed.VIGENCIA_CUOTA, Arrays.asList(StaticRed.FIN_MODIFICAR_CUOTA));
        // estados.put(StaticRed.FIN_MODIFICAR_CUOTA, Arrays.asList(StaticRed.HOME));
        //
        // // ELIMINAR CUOTA.
        // estados = new HashMap<String, List<String>>();
        // grafos.put(GrafosEstadosMKEnum.ELIMINAR_CUOTA.name(), estados);
        // estados.put(StaticRed.INI_ELIMINAR_CUOTA, Arrays.asList(StaticRed.BUSCAR_PAQUETE));
        // estados.put(StaticRed.BUSCAR_PAQUETE, Arrays.asList(StaticRed.BUSCAR_SERVICIO));
        // estados.put(StaticRed.BUSCAR_SERVICIO, Arrays.asList(StaticRed.MOSTRAR_CUOTA));
        // estados.put(StaticRed.MOSTRAR_CUOTA, Arrays.asList(StaticRed.ELIMINAR_CUOTA));
        // estados.put(StaticRed.ELIMINAR_CUOTA, Arrays.asList(StaticRed.FIN_ELIMINAR_CUOTA));
        // estados.put(StaticRed.FIN_ELIMINAR_CUOTA, Arrays.asList(StaticRed.HOME));

        // DESCUENTO CUOTA.
        estados = new HashMap<String, List<String>>();
        grafos.put(GrafosEstadosMKEnum.CREAR_OFERTA.name(), estados);
        estados.put(StaticRed.INI_CREAR_OFERTA, Arrays.asList(StaticRed.BUSCAR_PAQUETE));
        estados.put(StaticRed.BUSCAR_PAQUETE, Arrays.asList(StaticRed.ELECCION_AGRUPACION_DESCUENTO));
        estados.put(StaticRed.ELECCION_AGRUPACION_DESCUENTO, Arrays.asList(StaticRed.CREAR_AGRUPACION_DESCUENTO, StaticRed.BUSCAR_AGRUPACION));

        estados.put(StaticRed.CREAR_AGRUPACION_DESCUENTO, Arrays.asList(StaticRed.ELECCION_CUADRANTE));
        estados.put(StaticRed.ELECCION_CUADRANTE, Arrays.asList(StaticRed.CREAR_CUADRANTE, StaticRed.BUSCAR_CUADRANTE));

        estados.put(StaticRed.CREAR_CUADRANTE, Arrays.asList(StaticRed.MOSTRAR_AGRUPACION));
        estados.put(StaticRed.BUSCAR_CUADRANTE, Arrays.asList(StaticRed.MOSTRAR_AGRUPACION));
        estados.put(StaticRed.BUSCAR_AGRUPACION, Arrays.asList(StaticRed.MOSTRAR_AGRUPACION));

        estados.put(StaticRed.MOSTRAR_AGRUPACION, Arrays.asList(StaticRed.FIN_CREAR_OFERTA));
        estados.put(StaticRed.FIN_CREAR_OFERTA, Arrays.asList(StaticRed.HOME));

        // CREAR PAQUETE.
        estados = new HashMap<String, List<String>>();
        grafos.put(GrafosEstadosMKEnum.CREAR_PAQUETE.name(), estados);
        estados.put(StaticRed.INI_CREAR_PAQUETE, Arrays.asList(StaticRed.CREAR_PAQUETE));
        estados.put(StaticRed.CREAR_PAQUETE, Arrays.asList(StaticRed.ELECCION_SERVICIO_PAQUETE));
        estados.put(StaticRed.ELECCION_SERVICIO_PAQUETE,
                Arrays.asList(StaticRed.CREAR_SERVICIO, StaticRed.BUSCAR_SERVICIO, StaticRed.VER_CONFIGURACION_CUOTA));
        estados.put(StaticRed.CREAR_SERVICIO, Arrays.asList(StaticRed.CREAR_CUOTA));
        estados.put(StaticRed.BUSCAR_SERVICIO, Arrays.asList(StaticRed.CREAR_CUOTA));
        estados.put(StaticRed.CREAR_CUOTA, Arrays.asList(StaticRed.CONFIRMAR_PAQUETE));
        estados.put(StaticRed.CONFIRMAR_PAQUETE, Arrays.asList(StaticRed.ELECCION_SERVICIO_PAQUETE, StaticRed.VER_CONFIGURACION_CUOTA));
        estados.put(StaticRed.VER_CONFIGURACION_CUOTA, Arrays.asList(StaticRed.FIN_CREAR_PAQUETE));
        estados.put(StaticRed.FIN_CREAR_PAQUETE, Arrays.asList(StaticRed.HOME));

        // MODIFICAR PAQUETE.
        estados = new HashMap<String, List<String>>();
        grafos.put(GrafosEstadosMKEnum.MODIFICAR_PAQUETE.name(), estados);
        estados.put(StaticRed.INI_MODIFICAR_PAQUETE, Arrays.asList(StaticRed.BUSCAR_PAQUETE));
        estados.put(StaticRed.BUSCAR_PAQUETE, Arrays.asList(StaticRed.ELECCION_OPERACION_MODIFICAR_PAQUETE));
        estados.put(StaticRed.ELECCION_OPERACION_MODIFICAR_PAQUETE, Arrays.asList(StaticRed.ELECCION_SERVICIO_PAQUETE, StaticRed.MODIFICAR_CUOTA,
                StaticRed.ELIMINAR_CUOTA, StaticRed.MODIFICAR_DATOS_PAQUETE, StaticRed.MODIFICAR_DESCUENTOS_PAQUETE));
        // opc1
        estados.put(StaticRed.ELECCION_SERVICIO_PAQUETE, Arrays.asList(StaticRed.CREAR_SERVICIO, StaticRed.BUSCAR_SERVICIO));
        estados.put(StaticRed.CREAR_SERVICIO, Arrays.asList(StaticRed.CREAR_CUOTA));
        estados.put(StaticRed.BUSCAR_SERVICIO, Arrays.asList(StaticRed.CREAR_CUOTA));
        estados.put(StaticRed.CREAR_CUOTA, Arrays.asList(StaticRed.CONFIRMAR_PAQUETE));
        estados.put(StaticRed.CONFIRMAR_PAQUETE, Arrays.asList(StaticRed.ELECCION_SERVICIO_PAQUETE, StaticRed.VER_CONFIGURACION_CUOTA));
        estados.put(StaticRed.VER_CONFIGURACION_CUOTA, Arrays.asList(StaticRed.FIN_MODIFICAR_PAQUETE));
        // opc2
        estados.put(StaticRed.MODIFICAR_CUOTA, Arrays.asList(StaticRed.VIGENCIA_CUOTA));
        estados.put(StaticRed.VIGENCIA_CUOTA, Arrays.asList(StaticRed.FIN_MODIFICAR_PAQUETE));
        // opc3
        estados.put(StaticRed.ELIMINAR_CUOTA, Arrays.asList(StaticRed.FIN_MODIFICAR_PAQUETE));
        // opc4
        estados.put(StaticRed.MODIFICAR_DATOS_PAQUETE, Arrays.asList(StaticRed.FIN_MODIFICAR_PAQUETE));
        // opc 5
        estados.put(StaticRed.MODIFICAR_DESCUENTOS_PAQUETE, Arrays.asList(StaticRed.FIN_MODIFICAR_PAQUETE));
        // fin
        estados.put(StaticRed.FIN_MODIFICAR_PAQUETE, Arrays.asList(StaticRed.HOME));

        // ELIMINAR PAQUETE.
        estados = new HashMap<String, List<String>>();
        grafos.put(GrafosEstadosMKEnum.ELIMINAR_PAQUETE.name(), estados);
        estados.put(StaticRed.INI_ELIMINAR_PAQUETE, Arrays.asList(StaticRed.BUSCAR_PAQUETE));
        estados.put(StaticRed.BUSCAR_PAQUETE, Arrays.asList(StaticRed.MOSTRAR_PAQUETE));
        estados.put(StaticRed.MOSTRAR_PAQUETE, Arrays.asList(StaticRed.FIN_ELIMINAR_PAQUETE));
        estados.put(StaticRed.FIN_ELIMINAR_PAQUETE, Arrays.asList(StaticRed.HOME));

        // MDOFICIAR SERVICIO.
        estados = new HashMap<String, List<String>>();
        grafos.put(GrafosEstadosMKEnum.MODIFICAR_SERVICIOS.name(), estados);
        estados.put(StaticRed.INI_MODIFICAR_SERVICIO, Arrays.asList(StaticRed.BUSCAR_SERVICIO));
        estados.put(StaticRed.BUSCAR_SERVICIO, Arrays.asList(StaticRed.MODIFICAR_SERVICIO));
        estados.put(StaticRed.MODIFICAR_SERVICIO, Arrays.asList(StaticRed.FIN_MODIFICAR_SERVICIO));
        estados.put(StaticRed.FIN_MODIFICAR_SERVICIO, Arrays.asList(StaticRed.HOME));

        // CREAR DESCUENTOS TARIFARIOS.
        estados = new HashMap<String, List<String>>();
        grafos.put(GrafosEstadosMKEnum.CREAR_DESCUENTO_TARIFARIO.name(), estados);
        estados.put(StaticRed.INI_CREAR_DESCUENTO_TARIFARIO, Arrays.asList(StaticRed.CREAR_DESCUENTO_TARIFARIO));
        estados.put(StaticRed.CREAR_DESCUENTO_TARIFARIO, Arrays.asList(StaticRed.BUSCAR_DESCUENTO_LLAMADAS));
        estados.put(StaticRed.BUSCAR_DESCUENTO_LLAMADAS, Arrays.asList(StaticRed.CREAR_DESCUENTO_LLAMADA));
        estados.put(StaticRed.CREAR_DESCUENTO_LLAMADA, Arrays.asList(StaticRed.FIN_CREAR_DESCUENTO_TARIFARIO));
        estados.put(StaticRed.FIN_CREAR_DESCUENTO_TARIFARIO, Arrays.asList(StaticRed.HOME));

        // MODIFICAR DESCUENTOS TARIFARIOS.
        estados = new HashMap<String, List<String>>();
        grafos.put(GrafosEstadosMKEnum.MODIFICAR_DESCUENTO_TARIFARIO.name(), estados);
        estados.put(StaticRed.INI_MODIFICAR_DESCUENTO_TARIFARIO, Arrays.asList(StaticRed.BUSCAR_DESCUENTO_TARIFARIO));
        estados.put(StaticRed.BUSCAR_DESCUENTO_TARIFARIO, Arrays.asList(StaticRed.MODIFICAR_DESCUENTO_TARIFARIO));
        estados.put(StaticRed.MODIFICAR_DESCUENTO_TARIFARIO, Arrays.asList(StaticRed.CREAR_DESCUENTO_LLAMADA));
        estados.put(StaticRed.CREAR_DESCUENTO_LLAMADA, Arrays.asList(StaticRed.FIN_MODIFICAR_DESCUENTO_TARIFARIO));
        estados.put(StaticRed.FIN_MODIFICAR_DESCUENTO_TARIFARIO, Arrays.asList(StaticRed.HOME));

        // MODIFICAR DESCUENTOS COMERCIALES
        estados = new HashMap<String, List<String>>();
        grafos.put(GrafosEstadosMKEnum.MODIFICAR_DESCUENTO_COMERCIAL.name(), estados);
        estados.put(StaticRed.INI_MODIFICAR_DESCUENTO_COMERCIAL, Arrays.asList(StaticRed.BUSCAR_AGRUPACION));
        estados.put(StaticRed.BUSCAR_AGRUPACION, Arrays.asList(StaticRed.MODIFICAR_DESCUENTO_COMERCIAL));
        estados.put(StaticRed.MODIFICAR_DESCUENTO_COMERCIAL, Arrays.asList(StaticRed.CONFIRMAR_MODIF_DESCUENTO_COMERCIAL));
        estados.put(StaticRed.CONFIRMAR_MODIF_DESCUENTO_COMERCIAL, Arrays.asList(StaticRed.FIN_MODIFICAR_DESCUENTO_COMERCIAL));
        estados.put(StaticRed.FIN_MODIFICAR_DESCUENTO_COMERCIAL, Arrays.asList(StaticRed.HOME));

    }

    public String siguienteEstado(GrafosEstadosMKEnum camino, String estado, int... param) {
        Map<String, List<String>> estados = null;
        List<String> opciones = null;
        String outcome = null;
        int index = 0;

        if (!StringUtils.isBlank(estado)) {
            estados = (Map<String, List<String>>) grafos.get(camino.name());
            opciones = (List<String>) estados.get(estado);
            if (opciones != null && !opciones.isEmpty()) {
                if (param != null && param.length > 0) {
                    index = param[0];
                }
                outcome = opciones.get(index);
            }
        }
        return outcome;
    }
}
