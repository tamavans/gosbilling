package es.gossan.gosbilling.permisos;

import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.user.bean.DomainDTO;

public enum GosPermisosEnum {

    ACCESO("Permite acceder a la aplicación", "LOGIN"),

    BUSCADOR("Permite buscar clientes, si no tiene este permiso no podrá acceder al buscador y no será visible.", "GENERAL"),

    ALTA_CLIENTE(
            "Permite realizar un alta de cliente, si no tiene este permiso no podrá acceder a la pantalla de alta, tampo podrá ver la opción desde el menú",
            "CLIENTES"),

    BUSCAR_CLIENTE(
            "Permite acceder al buscador de cliente, si no tiene este permiso no podrá acceder al buscador y no podrá ver la opción desde el menú clientes",
            "CLIENTES"),

    CONSULTA_CLIENTE("Permite acceder a los datos de cliente pero sin modificación", "CLIENTES"),

    CONSULTA_SERVICIOS("Permite acceder a la pantalla servicios de un cliente", "CLIENTES"),

    EDITAR_CLIENTE("Permite editar un cliente", "CLIENTES"),

    RESET_CLIENTE("Permite reestablecer la contraseña de un cliente y mandarsela por correo", "CLIENTES"),

    EDITAR_CLIENTE_FACTURABLE("Permite editar el campo facturable de un cliente", "CLIENTES"),

    DESBLOQUEAR_CLIENTE("Permite desbloquear un cliente", "CLIENTES"),

    BLOQUEAR_CLIENTE("Permite bloquear un cliente", "CLIENTES"),

    ELIMINAR_CLIENTE("Permite borrar un cliente del sistema. Esta operación no es recuperable.", "CLIENTES"),

    REHABILITAR_CLIENTE("Permite rehabilitar un cliente en baja lógica", "CLIENTES"),

    BAJA_CLIENTE("Permite dar la baja a un cliente", "CLIENTES"),

    ASIGNAR_DOMINIOS_CLIENTES("Permite asignar cualquier DOMINIO al cliente", "CLIENTES"),

    VER_CCC("En caso de no tener permisos de edición permite ver el código de cuenta del cliente", "CLIENTES"),

    ALTA_ABONADO("Permite realizar el alta de un abonado.", "ABONADO"),

    ALTA_ABONADO_SIN_INSTALAR("Puedes dar de alta un abonado para dejarlo pendiente de instalar", "ABONADO"),

    EDITAR_ABONADO("Permite editar un abonado.", "ABONADO"),

    EDITAR_ABONADO_SIN_INSTALAR("Puedes editar un abonado que NO esté INSTALADO porque cambie de paquete y demás", "ABONADO"),

    CONSULTA_ABONADO("Permite acceder a la pantalla del abonado", "ABONADO"),

    BUSCAR_ABONADO("Permite buscar un abonado.", "ABONADO"),

    BAJA_ABONADO("Permite dar la baja a un abonado, anular la baja y rehabilitar ", "ABONADO"),

    ELIMINAR_ABONADO("Permite eliminar un abonado.", "ABONADO"),

    EDITAR_BAJA_ABONADO("Permite editar un aboando que ha sido dado de baja.", "ABONADO"),

    /* REHABILITAR_ABONADO("Permite recuperar un abonado que ha sido dado de baja.", "ABONADO"), */

    CONSULTA_CARGOS_EXTRA("Permite acceder a la pantalla de cargos extras", "FACTURACION"),

    GESTIONAR_CARGOS_EXTRA("Permite crear, modificar y eliminar cargos extras", "FACTURACION"),

    CONSULTA_FACTURA("Permite acceder a las facturas del cliente, pero permite su modificación", "FACTURACION"),

    FACTURA_SIMULADA("Permite generar una factura simulada desde la pantalla del cliente", "FACTURACION"),

    FACTURA_REAL("Permite generar factura real desde la pantalla del cliente", "FACTURACION"),

    ELIMINAR_FACTURA("Permite eliminar una factura", "FACTURACION"),

    DESAPLICAR_FACTURA("Permite desplicar una factura", "FACTURACION"),

    EDITAR_FACTURA("permite modificar una factura por los datos actuales, editar", "FACTURACION"),

    GENERAR_ABONO("permite acceder en modo consulta y generar una factura de abono al cliente", "FACTURACION"),

    ALTA_FACTURA_INMEDIATA("Permite crear una factura inmediata", "FACTURACION"),

    GESTION_COBROS("Permite gestionar los cobros de los clientes, refinanciar, desplicar, pagos manuales,…", "FACTURACION"),

    AJUSTE_INTERNO("Si tiene gestion de cobros, permite ajustes internos", "FACTURACION"),

    PAGO_MANUAL("Si tiene gestion de cobros, permite realizar pagos manuales", "FACTURACION"),

    PAGO_MANUAL_NOTIFICAR_PAYMEFY("Al hacer un pago manual notifica a Paymefy que el cargo ha sigo pagado", "FACTURACION"),

    PAGO_TARJETA("Pago con tarjeta desde la gestión de cobros", "GESTION COBROS"),

    PAGO_TARJETA_TVP("Pago con tarjeta desde la gestión de cobros a través de TVP", "GESTION COBROS"),

    PAGO_MAIL_SMS("Pago enviado un MAIL o SMS desde la gestión de cobros", "GESTION COBROS"),

    CAMBIAR_SISTEMA_PAGO("Si tiene tiene gestión de cobros, permite cambiar el sistema de pago", "FACTURACION"),

    REFINANCIAR_DEUDA("Si tiene tiene gestión de cobros, permite refinanciar la deuda", "FACTURACION"),

    AMORTIZAR("Permite amortizar una deuda", "FACTURACION"),

    CONSULTA_GESTION_COBROS("Permite ver los cobros pero no permite modificar nada", "FACTURACION"),

    ALTA_INCIDENCIAS("Permite crear una incidencia", "INCIDENCIAS"),

    BUSCAR_INCIDENCIAS("Permite buscar una incidencia", "INCIDENCIAS"),

    CONSULTA_INCIDENCIAS("Permite consultar una incidencia, no se podrá modificar.", "INCIDENCIAS"),

    EDITAR_INCIDENCIAS("Permite editar incidencias", "INCIDENCIAS"),

    ELIMINAR_INCIDENCIAS("Permite eliminar incidencias", "INCIDENCIAS"),

    ALTA_GESTOR_DOCUMENTAL("Permite crear. ", "GESTOR_DOCUMENTAL"),

    ELIMINAR_GESTOR_DOCUMENTAL("Permite eliminar registros en la pantalla gestion documental.", "GESTOR_DOCUMENTAL"),

    CONSULTA_GESTOR_DOCUMENTAL("Permite la consulta pero no la edición.", "GESTOR_DOCUMENTAL"),

    ALTA_SUSPENSION("Permite crear una suspensión, será necesario disponer del permiso de consulta", "ABONADO"),

    EDITAR_SUSPENSION("Permite editar una suspensión, será necesario disponer del permiso de consulta", "ABONADO"),

    ELIMINAR_SUSPENSION("Permite eliminar una suspensión, será necesario disponer del permiso de consulta", "ABONADO"),

    CONSULTA_SUSPENSION("Permite consultar las suspensiones de los clientes", "ABONADO"),

    CONSULTA_LLAMADAS("Permite consultar las llamadas del abonado", "ABONADO"),

    CODIGO_BARRAS("Permite introducir códigos de barras", "COBROS"),

    CAJA("Permite al usuario gestionar las cajas asociadas", "COBROS"),

    CREAR_PAQUETE("Permite utilizar el wizard para crear paquetes", "GESTION COMERICAL"),

    MODIFICAR_PAQUETE("Permite utilizar el wizard para modificar paquetes", "GESTION COMERICAL"),

    ELIMINAR_PAQUETE("Permite utilizar el wizard para eliminar paquete", "GESTION COMERICAL"),

    CREAR_OFERTA("Permite utilizar el wizard para crear ofertas", "GESTION COMERICAL"),

    MODIFICAR_DESCUENTO_COMERCIAL("Permite la modificación de un descuento comercial", "GESTION COMERCIAL"),

    MODIFICAR_SERVICIO("Permite utilizar el wizard para modificar servicios", "GESTION COMERICAL"),

    ELIMINAR_SERVICIO("Permite eliminar servicios que no estén relacionados ni con el abonado ni con paquetes", "GESTION COMERICAL"),

    CREAR_DESCUENTO_TARIFARIO("Permite utilizar el wizard para crear descuentos tarifarios", "GESTION COMERICAL"),

    MODIFICAR_DESCUENTO_TARIFARIO("Permite utilizar el wizard para  modificar descuentos tarifarios", "GESTION COMERICAL"),

    BUSCAR_FACTURA("Permite buscar una factura", "FACTURACION"),

    GESTION_CICLOS("Gestiona los ciclos y periodos de facturación", "FACTURACION"),

    GESTION_EMPRESAS("Gestiona las empresas.", "FACTURACION"),

    GESTION_PARAMETROS("Gestiona los parámetros de dirección, clientes, grupos de impresión y mensajes.", "PARAMETRIZACION"),

    ALTA_ALMACEN("Permite crear un almacen", "ALMACEN"),

    EDITAR_ALMACEN("Permite modificar un almacen", "ALMACEN"),

    ELIMINAR_ALMACEN("Permite eliminar un almacen", "ALMACEN"),

    CONSULTA_ALMACEN("Permte acceder a la pantalla de gestión del almacen", "ALMACEN"),

    ALTA_ARTICULO("Permite crear un articulo", "ALMACEN"),

    EDITAR_ARTICULO("Permite modificar un articulo", "ALMACEN"),

    ELIMINAR_ARTICULO("Permite eliminar un articulo", "ALMACEN"),

    CONSULTA_ARTICULO("Permite acceder a la pantala de gestión de artículos", "ALMACEN"),

    ALTA_PROVEEDOR("Permite crear un proveedor", "ALMACEN"),

    EDITAR_PROVEEDOR("Permite modificar un proveedor", "ALMACEN"),

    ELIMINAR_PROVEEDOR("permite eliminar un proveedor", "ALMACEN"),

    BUSCAR_PROVEEDOR("Permite buscar proveedores", "ALMACEN"),

    ALTA_ORDEN_ALMACEN("Crea una orden desde el almacne", "ALMACEN"),

    ALTA_ORDEN_PROVEEDOR("Crear una orden desde proveedor", "ALMACEN"),

    EDITAR_ORDEN("Permite modificar una orden", "ALMACEN"),

    BUSCAR_ORDEN("Permite buscar ordenes", "ALMACEN"),

    CONSULTA_STOCK("Permite ver los artículos en stock", "ALMACEN"),

    GESTION_STOCK("Permite gestionar el stock", "ALMACEN"),

    GESTION_CAJAS("Gestiona las operaciones de alta caja, conceptos, asociar a usuarios, etc…", "PARAMETRIZACION"),

    GESTION_INFORMES("Gestiona los informes", "PARAMETRIZACION"),

    GESTION_TIPO_INFORME("Gestiona los tipos de informe", "PARAMETRIZACION"),

    GENERAR_INFORME("Permite generar informes", "PARAMETRIZACION"),

    GESTION_USUARIOS("Permite realizar las operacioens de alta, modificación, bloqueo, baja y asignaciónes de permisos", "GENERAL"),

    GESTION_PERMISOS("Permite crear, modificar y eliminar permisos y grupos", "GENERAL"),

    PARAMETROS_INTERNO("Permite ajustar los parametros internos de la aplicación", "GENERAL"),

    INDEXACION("Permite realizar una indexación de todos los clientes", "GENERAL"),

    PROCESOS_SISTEMA("Permite acceder los procesos del sistema", "PROCESOS DEL SISTEMA"),

    APROC_FACTURACION("Permite arrancar el proceso de facturación", "PROCESOS DEL SISTEMA"),

    PPROC_FACTURACION("Permite para el proceso de facturación", "PROCESOS DEL SISTEMA"),

    APROC_FACTURACION_CLIENTE("Permite arrancar el proceso de facturación con y sin simulación", "PROCESOS DEL SISTEMA"),

    APROC_FACTURACION_CLIENTE_SIM("Permite arrancar el proceso de facturación cliente sólo en simulación.", "PROCESOS DEL SISTEMA"),

    PROC_CONTABILIDAD_FACT("Permite arrancar el proceso paso a cobros.", "PROCESOS DEL SISTEMA"),

    PROC_CONTABILIDAD_FACT_SIM("Permite arrancar el proceso paso a cobros Sólo simulación.", "PROCESOS DEL SISTEMA"),

    PROC_GEN_IMPRESION("Permite utilizar las operaciones dinamicas de impresión de facturas, envío por mail, etc…", "PROCESOS DEL SISTEMA"),

    PROC_TARIFICACION("Permite lanzar las operaciones de tarifiación", "PROCESOS DEL SISTEMA"),

    PASO_COBRO("Permite realizar el paso a cobros", "PROCESOS DEL SISTEMA"),

    GENERAR_CSB_N19("Permite genera la remesa CSB_N19", "PROCESOS DEL SISTEMA"),

    GENERAR_CSB_N19_SIM("Permite genera la remesa CSB_N19 SOLO permite simulación", "PROCESOS DEL SISTEMA"),

    GENERAR_CSB_N19_EXTRA("Permite generar remesa extraordinaria", "PROCESOS DEL SISTEMA"),

    GENERAR_CSB_N19_EXTRA_SIM("Permite generar remesa extraordinaria, sólo permite simulación", "PROCESOS DEL SISTEMA"),

    RECEPCION_CSB_N19("Permite recepcionar el csbn19 generado por la entidad bancaria", "PROCESOS DEL SISTEMA"),

    PASO_CONTABILIDAD("Permite arrancar el proceso paso a contabilidad", "PROCESOS DEL SISTEMA"),

    PASO_CONTABILIDAD_SIM("Permite arrancar el proceso paso a contabilidad. Sólo permite simulación.", "PROCESOS DEL SISTEMA"),

    CONSULTA_REMESA("Permite visualizar las remesas generadas.", "PROCESOS DEL SISTEMA"),

    EXPORTAR_EXCEL("Permite exportar los resultados de la busqueda a excel", "GENERAL"),

    BUSCAR_PLAN_TARIFARIO("Permite buscar los planes tarifarios.", "TARIFICACION"),

    EXPORTAR_PLAN_TARIFARIO("Permite exportar el plan tarifario, recuerde que para exportar el plan debe tener acceso al buscador.", "TARIFICACION"),

    GESTION_ALARMAS("Permite la gestion de alarmas asociadas al cliente.", "CLIENTES"),

    ENVIO_SMS("Permite enviar mensajes desde la pantalla del cliente.", "CLIENTES"),

    GESTION_CONCEPTOS("Permite la gesitón de conceptos de facturación.", "FACTURACION"),

    PROCEDIMIENTO_VERIFICACION("Permite Ver los elemento del proceso de validación", "FACTURACION"),

    PROCESO_VERIFICACION("Permite ejecutar los elemento del proceso de validación", "FACTURACION"),

    PASO_COBROS_FACTURA("Permite pasar a cobor una factura desde la pantalla de facturas de clientes o bien desde el buscador de clientes",
            "FACTURACION"),

    ALEA_FELIX("Permite interaccionar con alea", "CLIENTES"),

    ALEA_FELIX_TEMPLATE("Permite mapear las plantillas de felix", "CLIENTES"),

    EDITAR_ALEA_FELIX("Permite realizar modificaciones en felix", "CLIENTES"),

    COMUNICACIONES("Concede permisos de acceso al area de comunicaciones", "PROCESOS DEL SISTEMA"),

    PARAMETROS_SISTEMA("Concede permisos ara modificar los parámetros del sistema", "PARAMETRIZACION"),

    EJECUCION_COMANDOS("Permite ejecutar comando desde el combo de facturación", "PROCESOS DEL SISTEMA"),

    MODIFICAR_FACTURA_CICLICA("Permite modificar una factura cíclica", "FACTURACION"),

    MODIFICAR_FACTURA_INMEDIATA("Permite modificar una factura inmediata", "FACTURACION"),

    MODIFICAR_FACTURA_OTRAS_LINEAS("Permite modificar facturas de otras lineas de facturacion", "FACTURACION"),

    MODIFICAR_FACTURA_PROFORMA("Permite modificar una factura Proforma", "FACTURACION"),

    MODIFICAR_FACTURA_ABONO("Permite modificar un abono", "FACTURACION"),

    ELIMINAR_FACTURA_CO("Permite eliminar una factura que está pendiente de cobro o ha sido cobrada", "FACTURACION"),

    ELIMINAR_FACTURA_CONTABILIDAD("Permite eliminar una factura que está en contabilidad", "FACTURACION"),

    EDITAR_EN_BLOQUEO("Permite realizar acciones sobre un cliente/ abonado bloqueado", "CLIENTES"),

    COBRO_EN_BLOQUEO("Permite realizar acciones pagos manuales, ajustes internos y crear inmediatas en bloqueo", "CLIENTES"),

    CAMBIAR_ABONADO_CLIENTE("Permite mover el abonado a otro cliente ", "CLIENTES"),

    CENTINELA("Permite acceso al centinela", "CLIENTES"),

    CONFIGURACION_FACTURAS("CONFIGURACION_FACTURAS", "CLIENTES"),

    PDA_SEGUIMIENTO("Permite acceder al posicionamiento de los técnicos", "PARAMETRIZACION"),

    CLEAR_PASS("Permite acceder a la provision de clearpass", "CLIENTES"),

    BORRAR_REFERENCIAS_SEPA("Permite eliminar las referencias SEPA del cliente", "CLIENTES"),

    EDITAR_PLAN_TARIFARIO("Editar Plan Tarifario", "TARIFICACION"),

    PROVISION_SFVIEW("Provision de SafeView", "PROVISION"),

    INGRESO_A_CUENTA("Permite realizar un ingreso a cuenta en la cartera del cliente", "FACTURACION"),

    CERRAR_INCIDENCIA("Permite cerrar una incidencia", "INCIDENICAS"),

    IPTV_ALTA("Integración con IPTV: alta", "INTEGRACION"),

    IPTV_ACTUALIZAR("Integración con IPTV: actualizar datos", "INTEGRACION"),

    IPTV_ELIMINAR("Integración con IPTV: eliminar cliente de iptv", "INTEGRACION"),

    PROC_DESHACER_PASO_A_COBROS("Deshacer el paso a cobros", "FACTURACION"),

    PROC_DESHACER_FACTURACION("Deshacer la facturación", "FACTURACION"),

    PROC_DESHACER_REMESA("Deshacer la remesa", "COBROS"),

    CARGOS_EN_TARJETA("Cargos en tarjeta", "COBROS"),

    ENVIAR_FACTURAS_ELECTRONICAS("Enviar facturas electrónicas", "COBROS"),

    ASISTENTE_CALL_CENTER("Asistentes de Atención al cliente", "CALL_CENTER"),

    CLIENTE_POTENCIAL_CALL_CENTER("Alta de cliente Potencial", "CALL_CENTER"),

    GESTION_ASISTENTES_CALL_CENTER("Gestión de Asistentes", "CALL_CENTER"),

    ENVIO_CORREO_BUSCADOR("Muestra la opción de envío de correos en el buscador", "CLIENTES"),

    SELECCIONAR_COLUMNAS_BUSCADOR("Permite seleccionar las columnas que se deseen ver.", "CLIENTES"),

    MOSTRAR_IMPRESION_CLIENTE("Permite mostrar impresión del cliente", "CLIENTES"),

    CAMBIO_CLIENTE_GESTOR_DOCUMENTAL("Permite cambiar un documento de cliente", "CLIENTES"),

    SAGE("Provision SAGE", "CLIENTES"),

    ASIGNADOR_ARTICULOS_CLIENTE("Permite utilizar la funcionalidad para Asignar artículos a los clientes", "ALMACEN"),

    SEAFILE("Permite administrar una cuenta en seafile", "CLIENTES"),

    MIKROTIK("Acceso a las pantallas de mikrotik", "CLIENTES"),

    MIKROTIK_WL("Acceso a las pantallas de mikrotik wireless", "CLIENTES"),

    MIKROTIK_HOTSPOT("Acceso a las pantallas de mikrotik hotspot", "CLIENTES"),

    AIRENETWORK("Permite lanzar operaciones en AIRE", "CLIENTES"),

    MASMOVIL("Permite lanzar operaciones en MM", "CLIENTES"),

    MASMOVIL_PORT_LIST("Muestra el listado de portabilidades", "CLIENTES"),

    CONFIRMAR_VENTA("Granollers. Permite la confirmación de una venta de cliente", "Clientes"),

    ALTA_COMERCIAL("Alta comercial", "COMERCIAL"),

    ELIMINAR_COMERCIAL("Eliminar comercial", "COMERCIAL"),

    EDITAR_COMERCIAL("Editar comercial", "COMERCIAL"),

    BUSCAR_COMERCIAL("Buscar comercial", "COMERCIAL"),

    ALTA_PLAN_COMISIONES("Alta plan comisiones", "COMERCIAL"),

    EDITAR_PLAN_COMISIONES("Editar plan comisiones", "COMERCIAL"),

    ELIMINAR_PLAN_COMISIONES("Eliminar plan comisiones", "COMERCIAL"),

    BUSCAR_PLAN_COMISIONES("Buscar plan comisiones", "COMERCIAL"),

    EDITAR_RAGNOS_COMISIONES("Editar plan rangos comisiones", "COMERCIAL"),

    ELIMINAR_ATR_CLI_AB("Permite eliminar atributos del cliente y el abonado", "CLIENTES"),

    DESINSTALAR_ABONADO("Permite desinstalar un abonado", "ABONADO"),

    CAMBIAR_TEMA("Permite cambiar el tema", "SISTEMA"),

    AIRE_FIJO("Permite hacer portabilidades de fijo", "CLIENTES"),

    CARGAR_CDRS("Permite la carga manual de CDRS", "LLAMADAS"),

    CALIX("Acceso Calix", "CLIENTES"),

    KRILL("Acceso a KWS", "CLIENTES"),

    PAQUETE_INCIDENCIA("Pantalla de gestión para envío de incidencias al realizar acciones sobre el abonado", "COMERCIAL"),

    PAQUETE_PENALIZACION("Pantalla que permitie establecer la penalización asociada a cada paquete", "COMERCIAL"),

    GESTION_SERVICIOS_GOLIX("Pantalla que permite establecer la plantilla de Golix asociada a los servicios de los paquete", "COMERCIAL"),

    GESTION_SERVICIOS_MASMOVIL("Pantalla que permite relacionar los servicios de Gossan con los servicios de MasMovil", "PROVISION"),

    GESTION_SERVICIOS_MASMOVIL_CLIENTE_EXTERNO(
            "Pantalla que permite relacionar los servicios de Gossan con los servicios de MasMovil cliente externo", "PROVISION"),

    GESTION_SERVICIOS_PTV_MOVIL("Pantalla que permite relacionar los servicios de Gossan con los servicios de PTV móvil", "PROVISION"),

    GESTION_SERVICIOS_PTV_FIJO("Pantalla que permite relacionar los servicios de Gossan con los servicios de PTV fijo", "PROVISION"),

    GESTION_SERVICIOS_PTV_FTTH("Pantalla que permite relacionar los servicios de Gossan con los servicios de PTV ftth", "PROVISION"),

    GESTION_SERVICIOS_AIRE_TARIFAS("Pantalla que permite relacionar los servicios de Gossan con los servicios de migracion de tarifas Aire",
            "PROVISION"),

    CONSULTA_DATOS_SISTEMA("Muestra información del sistema", "SISTEMA"),

    FACTURAI_EDITAR_FECHA("Editar fecha emision de la Factura immediata", "FACTURA"),

    FACTURAI_EDITAR_NUMERO("Editar campo de la factura immediata", "FACTURA"),

    GENERAR_M340("Generar modelo 340", "FACTURA"),

    DESCUENTOS_TOTALES("Descuento totales por cliente", "FACTURA"),

    MANAGER_CTO("Gestión de CTOs", "ALMACEN"),

    GENERAR_MANUAL_SII("SII Iva", "FACTURA"),

    MANAGER_PENALIZACIONES("Getionar las Penalizaciones", "ABONADO"),

    SUB_INCIDENCIAS("Permite asignar subincidencias a una incidencia", "INCIDENCIAS"),

    TVUP("Permite realizar altas y modificaicones en TVPlus", "ABONADO"),

    DOMAIN_AGIG("Permite asignar un dominios a una entidad del sistema", "SISTEMA"),

    PROVISION_ATENEA("Permite mostrar las pantallas de integraion con Atenea", "CLIENTES"),

    EDITAR_ABONADO_ATENEA("Permite editar un abonado de ATENEA", "ABONADO"),

    ;

    private String descripcion;
    private String tipo;

    private GosPermisosEnum(String descripcion, String tipo) {
        this.descripcion = descripcion;
        this.tipo = tipo;
    }

    /**
     * @return the descripcion
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * @return the tipo
     */
    public String getTipo() {
        return tipo;
    }

    public static boolean tienePermiso(GosPermisosEnum permiso) {
        return tienePermiso(permiso.name());
    }

    public static boolean tienePermiso(String permiso) {
        boolean valido = false;
        if (!StringUtils.isBlank(permiso)) {
            Authentication userAuthen = JSFUtils.instance.getUserAuthenticated();
            // esto afecta a los test de clientes
            if (userAuthen != null && userAuthen.getAuthorities() != null && !userAuthen.getAuthorities().isEmpty()) {
                for (GrantedAuthority item : userAuthen.getAuthorities()) {
                    if (StringUtils.equalsIgnoreCase(item.getAuthority(), permiso)) {
                        valido = true;
                        break;
                    }
                }
            }
        }
        return valido;
    }

    public static boolean estaEnElDominio(Long dominio) {
        if (dominio != null) {
            GosUser user = JSFUtils.instance.getUser();
            for (DomainDTO d : user.getDominios()) {
                if (d.getId().equals(dominio)) {
                    return true;
                }
            }
        }
        return false;
    }
}
