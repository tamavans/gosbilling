package es.gossan.gosbilling.permisos;

import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.user.bean.DomainDTO;

public enum GosPermisosEnum {

    ACCESO("Permite acceder a la aplicación", GosTypesOfPermissionsEnum.LOGIN),

    BUSCADOR("Permite buscar clientes, si no tiene este permiso no podrá acceder al buscador y no será visible.", GosTypesOfPermissionsEnum.GENERAL),

    ALTA_CLIENTE(
            "Permite realizar un alta de cliente, si no tiene este permiso no podrá acceder a la pantalla de alta, tampo podrá ver la opción desde el menú",
            GosTypesOfPermissionsEnum.CLIENTES),

    BUSCAR_CLIENTE(
            "Permite acceder al buscador de cliente, si no tiene este permiso no podrá acceder al buscador y no podrá ver la opción desde el menú clientes",
            GosTypesOfPermissionsEnum.CLIENTES),

    CONSULTA_CLIENTE("Permite acceder a los datos de cliente pero sin modificación", GosTypesOfPermissionsEnum.CLIENTES),

    CONSULTA_SERVICIOS("Permite acceder a la pantalla servicios de un cliente", GosTypesOfPermissionsEnum.CLIENTES),

    EDITAR_CLIENTE("Permite editar un cliente", GosTypesOfPermissionsEnum.CLIENTES),

    RESET_CLIENTE("Permite reestablecer la contraseña de un cliente y mandarsela por correo", GosTypesOfPermissionsEnum.CLIENTES),

    EDITAR_CLIENTE_FACTURABLE("Permite editar el campo facturable de un cliente", GosTypesOfPermissionsEnum.CLIENTES),

    DESBLOQUEAR_CLIENTE("Permite desbloquear un cliente", GosTypesOfPermissionsEnum.CLIENTES),

    BLOQUEAR_CLIENTE("Permite bloquear un cliente", GosTypesOfPermissionsEnum.CLIENTES),

    ELIMINAR_CLIENTE("Permite borrar un cliente del sistema. Esta operación no es recuperable.", GosTypesOfPermissionsEnum.CLIENTES),

    REHABILITAR_CLIENTE("Permite rehabilitar un cliente en baja lógica", GosTypesOfPermissionsEnum.CLIENTES),

    BAJA_CLIENTE("Permite dar la baja a un cliente", GosTypesOfPermissionsEnum.CLIENTES),

    ASIGNAR_DOMINIOS_CLIENTES("Permite asignar cualquier DOMINIO al cliente", GosTypesOfPermissionsEnum.CLIENTES),

    VER_CCC("En caso de no tener permisos de edición permite ver el código de cuenta del cliente", GosTypesOfPermissionsEnum.CLIENTES),

    ALTA_ABONADO("Permite realizar el alta de un abonado.", GosTypesOfPermissionsEnum.ABONADO),

    ALTA_ABONADO_SIN_INSTALAR("Puedes dar de alta un abonado para dejarlo pendiente de instalar", GosTypesOfPermissionsEnum.ABONADO),

    EDITAR_ABONADO("Permite editar un abonado.", GosTypesOfPermissionsEnum.ABONADO),

    EDITAR_ABONADO_SIN_INSTALAR("Puedes editar un abonado que NO esté INSTALADO porque cambie de paquete y demás", GosTypesOfPermissionsEnum.ABONADO),

    CONSULTA_ABONADO("Permite acceder a la pantalla del abonado", GosTypesOfPermissionsEnum.ABONADO),

    BUSCAR_ABONADO("Permite buscar un abonado.", GosTypesOfPermissionsEnum.ABONADO),

    BAJA_ABONADO("Permite dar la baja a un abonado, anular la baja y rehabilitar ", GosTypesOfPermissionsEnum.ABONADO),

    ELIMINAR_ABONADO("Permite eliminar un abonado.", GosTypesOfPermissionsEnum.ABONADO),

    EDITAR_BAJA_ABONADO("Permite editar un aboando que ha sido dado de baja.", GosTypesOfPermissionsEnum.ABONADO),

    /* REHABILITAR_ABONADO("Permite recuperar un abonado que ha sido dado de baja.", GosTypesOfPermissionsEnum.ABONADO), */

    CONSULTA_CARGOS_EXTRA("Permite acceder a la pantalla de cargos extras", GosTypesOfPermissionsEnum.FACTURACION),

    GESTIONAR_CARGOS_EXTRA("Permite crear, modificar y eliminar cargos extras", GosTypesOfPermissionsEnum.FACTURACION),

    CONSULTA_FACTURA("Permite acceder a las facturas del cliente, pero permite su modificación", GosTypesOfPermissionsEnum.FACTURACION),

    FACTURA_SIMULADA("Permite generar una factura simulada desde la pantalla del cliente", GosTypesOfPermissionsEnum.FACTURACION),

    FACTURA_REAL("Permite generar factura real desde la pantalla del cliente", GosTypesOfPermissionsEnum.FACTURACION),

    ELIMINAR_FACTURA("Permite eliminar una factura", GosTypesOfPermissionsEnum.FACTURACION),

    DESAPLICAR_FACTURA("Permite desplicar una factura", GosTypesOfPermissionsEnum.FACTURACION),

    EDITAR_FACTURA("permite modificar una factura por los datos actuales, editar", GosTypesOfPermissionsEnum.FACTURACION),

    GENERAR_ABONO("permite acceder en modo consulta y generar una factura de abono al cliente", GosTypesOfPermissionsEnum.FACTURACION),

    ALTA_FACTURA_INMEDIATA("Permite crear una factura inmediata", GosTypesOfPermissionsEnum.FACTURACION),

    GESTION_COBROS("Permite gestionar los cobros de los clientes, refinanciar, desplicar, pagos manuales,…", GosTypesOfPermissionsEnum.FACTURACION),

    AJUSTE_INTERNO("Si tiene gestion de cobros, permite ajustes internos", GosTypesOfPermissionsEnum.FACTURACION),

    PAGO_MANUAL("Si tiene gestion de cobros, permite realizar pagos manuales", GosTypesOfPermissionsEnum.FACTURACION),

    /**
     * @deprecated Cuando Parlem deje de usar la versión legacy de Paymefy se puede eliminar
     */
    @Deprecated
    PAGO_MANUAL_NOTIFICAR_PAYMEFY("Al hacer un pago manual notifica a Paymefy que el cargo ha sigo pagado", GosTypesOfPermissionsEnum.FACTURACION),

    PAGO_TARJETA("Pago con tarjeta desde la gestión de cobros", GosTypesOfPermissionsEnum.GESTION_COBROS),

    PAGO_TARJETA_TVP("Pago con tarjeta desde la gestión de cobros a través de TVP", GosTypesOfPermissionsEnum.GESTION_COBROS),

    PAGO_MAIL_SMS("Pago enviado un MAIL o SMS desde la gestión de cobros", GosTypesOfPermissionsEnum.GESTION_COBROS),

    CAMBIAR_SISTEMA_PAGO("Si tiene tiene gestión de cobros, permite cambiar el sistema de pago", GosTypesOfPermissionsEnum.FACTURACION),

    REFINANCIAR_DEUDA("Si tiene tiene gestión de cobros, permite refinanciar la deuda", GosTypesOfPermissionsEnum.FACTURACION),

    AMORTIZAR("Permite amortizar una deuda", GosTypesOfPermissionsEnum.FACTURACION),

    CONSULTA_GESTION_COBROS("Permite ver los cobros pero no permite modificar nada", GosTypesOfPermissionsEnum.FACTURACION),

    ALTA_INCIDENCIAS("Permite crear una incidencia", GosTypesOfPermissionsEnum.INCIDENCIAS),

    BUSCAR_INCIDENCIAS("Permite buscar una incidencia", GosTypesOfPermissionsEnum.INCIDENCIAS),

    CONSULTA_INCIDENCIAS("Permite consultar una incidencia, no se podrá modificar.", GosTypesOfPermissionsEnum.INCIDENCIAS),

    EDITAR_INCIDENCIAS("Permite editar incidencias", GosTypesOfPermissionsEnum.INCIDENCIAS),

    ELIMINAR_INCIDENCIAS("Permite eliminar incidencias", GosTypesOfPermissionsEnum.INCIDENCIAS),

    ALTA_GESTOR_DOCUMENTAL("Permite crear. ", GosTypesOfPermissionsEnum.GESTOR_DOCUMENTAL),

    ELIMINAR_GESTOR_DOCUMENTAL("Permite eliminar registros en la pantalla gestion documental.", GosTypesOfPermissionsEnum.GESTOR_DOCUMENTAL),

    CONSULTA_GESTOR_DOCUMENTAL("Permite la consulta pero no la edición.", GosTypesOfPermissionsEnum.GESTOR_DOCUMENTAL),

    ALTA_SUSPENSION("Permite crear una suspensión, será necesario disponer del permiso de consulta", GosTypesOfPermissionsEnum.ABONADO),

    EDITAR_SUSPENSION("Permite editar una suspensión, será necesario disponer del permiso de consulta", GosTypesOfPermissionsEnum.ABONADO),

    ELIMINAR_SUSPENSION("Permite eliminar una suspensión, será necesario disponer del permiso de consulta", GosTypesOfPermissionsEnum.ABONADO),

    CONSULTA_SUSPENSION("Permite consultar las suspensiones de los clientes", GosTypesOfPermissionsEnum.ABONADO),

    CONSULTA_LLAMADAS("Permite consultar las llamadas del abonado", GosTypesOfPermissionsEnum.ABONADO),

    CODIGO_BARRAS("Permite introducir códigos de barras", GosTypesOfPermissionsEnum.COBROS),

    CAJA("Permite al usuario gestionar las cajas asociadas", GosTypesOfPermissionsEnum.COBROS),

    CREAR_PAQUETE("Permite utilizar el wizard para crear paquetes", GosTypesOfPermissionsEnum.GESTION_COMERCIAL),

    MODIFICAR_PAQUETE("Permite utilizar el wizard para modificar paquetes", GosTypesOfPermissionsEnum.GESTION_COMERCIAL),

    ELIMINAR_PAQUETE("Permite utilizar el wizard para eliminar paquete", GosTypesOfPermissionsEnum.GESTION_COMERCIAL),

    CREAR_OFERTA("Permite utilizar el wizard para crear ofertas", GosTypesOfPermissionsEnum.GESTION_COMERCIAL),

    MODIFICAR_DESCUENTO_COMERCIAL("Permite la modificación de un descuento comercial", GosTypesOfPermissionsEnum.GESTION_COMERCIAL),

    MODIFICAR_SERVICIO("Permite utilizar el wizard para modificar servicios", GosTypesOfPermissionsEnum.GESTION_COMERCIAL),

    ELIMINAR_SERVICIO("Permite eliminar servicios que no estén relacionados ni con el abonado ni con paquetes",
            GosTypesOfPermissionsEnum.GESTION_COMERCIAL),

    CREAR_DESCUENTO_TARIFARIO("Permite utilizar el wizard para crear descuentos tarifarios", GosTypesOfPermissionsEnum.GESTION_COMERCIAL),

    MODIFICAR_DESCUENTO_TARIFARIO("Permite utilizar el wizard para  modificar descuentos tarifarios", GosTypesOfPermissionsEnum.GESTION_COMERCIAL),

    BUSCAR_FACTURA("Permite buscar una factura", GosTypesOfPermissionsEnum.FACTURACION),

    GESTION_CICLOS("Gestiona los ciclos y periodos de facturación", GosTypesOfPermissionsEnum.FACTURACION),

    GESTION_EMPRESAS("Gestiona las empresas.", GosTypesOfPermissionsEnum.FACTURACION),

    GESTION_PARAMETROS("Gestiona los parámetros de dirección, clientes, grupos de impresión y mensajes.", GosTypesOfPermissionsEnum.PARAMETRIZACION),

    ALTA_ALMACEN("Permite crear un almacen", GosTypesOfPermissionsEnum.ALMACEN),

    EDITAR_ALMACEN("Permite modificar un almacen", GosTypesOfPermissionsEnum.ALMACEN),

    ELIMINAR_ALMACEN("Permite eliminar un almacen", GosTypesOfPermissionsEnum.ALMACEN),

    CONSULTA_ALMACEN("Permte acceder a la pantalla de gestión del almacen", GosTypesOfPermissionsEnum.ALMACEN),

    ALTA_ARTICULO("Permite crear un articulo", GosTypesOfPermissionsEnum.ALMACEN),

    EDITAR_ARTICULO("Permite modificar un articulo", GosTypesOfPermissionsEnum.ALMACEN),

    ELIMINAR_ARTICULO("Permite eliminar un articulo", GosTypesOfPermissionsEnum.ALMACEN),

    CONSULTA_ARTICULO("Permite acceder a la pantala de gestión de artículos", GosTypesOfPermissionsEnum.ALMACEN),

    ALTA_PROVEEDOR("Permite crear un proveedor", GosTypesOfPermissionsEnum.ALMACEN),

    EDITAR_PROVEEDOR("Permite modificar un proveedor", GosTypesOfPermissionsEnum.ALMACEN),

    ELIMINAR_PROVEEDOR("permite eliminar un proveedor", GosTypesOfPermissionsEnum.ALMACEN),

    BUSCAR_PROVEEDOR("Permite buscar proveedores", GosTypesOfPermissionsEnum.ALMACEN),

    ALTA_ORDEN_ALMACEN("Crea una orden desde el almacne", GosTypesOfPermissionsEnum.ALMACEN),

    ALTA_ORDEN_PROVEEDOR("Crear una orden desde proveedor", GosTypesOfPermissionsEnum.ALMACEN),

    EDITAR_ORDEN("Permite modificar una orden", GosTypesOfPermissionsEnum.ALMACEN),

    BUSCAR_ORDEN("Permite buscar ordenes", GosTypesOfPermissionsEnum.ALMACEN),

    CONSULTA_STOCK("Permite ver los artículos en stock", GosTypesOfPermissionsEnum.ALMACEN),

    GESTION_STOCK("Permite gestionar el stock", GosTypesOfPermissionsEnum.ALMACEN),

    GESTION_CAJAS("Gestiona las operaciones de alta caja, conceptos, asociar a usuarios, etc…", GosTypesOfPermissionsEnum.PARAMETRIZACION),

    GESTION_INFORMES("Gestiona los informes", GosTypesOfPermissionsEnum.PARAMETRIZACION),

    GESTION_TIPO_INFORME("Gestiona los tipos de informe", GosTypesOfPermissionsEnum.PARAMETRIZACION),

    GENERAR_INFORME("Permite generar informes", GosTypesOfPermissionsEnum.PARAMETRIZACION),

    GESTION_USUARIOS("Permite realizar las operacioens de alta, modificación, bloqueo, baja y asignaciónes de permisos",
            GosTypesOfPermissionsEnum.GENERAL),

    GESTION_PERMISOS("Permite crear, modificar y eliminar permisos y grupos", GosTypesOfPermissionsEnum.GENERAL),

    PARAMETROS_INTERNO("Permite ajustar los parametros internos de la aplicación", GosTypesOfPermissionsEnum.GENERAL),

    INDEXACION("Permite realizar una indexación de todos los clientes", GosTypesOfPermissionsEnum.GENERAL),

    PROCESOS_SISTEMA("Permite acceder los procesos del sistema", GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    APROC_FACTURACION("Permite arrancar el proceso de facturación", GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    PPROC_FACTURACION("Permite para el proceso de facturación", GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    APROC_FACTURACION_CLIENTE("Permite arrancar el proceso de facturación con y sin simulación", GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    APROC_FACTURACION_CLIENTE_SIM("Permite arrancar el proceso de facturación cliente sólo en simulación.",
            GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    PROC_CONTABILIDAD_FACT("Permite arrancar el proceso paso a cobros.", GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    PROC_CONTABILIDAD_FACT_SIM("Permite arrancar el proceso paso a cobros Sólo simulación.", GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    PROC_GEN_IMPRESION("Permite utilizar las operaciones dinamicas de impresión de facturas, envío por mail, etc…",
            GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    PROC_TARIFICACION("Permite lanzar las operaciones de tarifiación", GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    PASO_COBRO("Permite realizar el paso a cobros", GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    GENERAR_CSB_N19("Permite genera la remesa CSB_N19", GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    GENERAR_CSB_N19_SIM("Permite genera la remesa CSB_N19 SOLO permite simulación", GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    GENERAR_CSB_N19_EXTRA("Permite generar remesa extraordinaria", GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    GENERAR_CSB_N19_EXTRA_SIM("Permite generar remesa extraordinaria, sólo permite simulación", GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    RECEPCION_CSB_N19("Permite recepcionar el csbn19 generado por la entidad bancaria", GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    PASO_CONTABILIDAD("Permite arrancar el proceso paso a contabilidad", GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    PASO_CONTABILIDAD_SIM("Permite arrancar el proceso paso a contabilidad. Sólo permite simulación.",
            GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    CONSULTA_REMESA("Permite visualizar las remesas generadas.", GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    EXPORTAR_EXCEL("Permite exportar los resultados de la busqueda a excel", GosTypesOfPermissionsEnum.GENERAL),

    BUSCAR_PLAN_TARIFARIO("Permite buscar los planes tarifarios.", GosTypesOfPermissionsEnum.TARIFICACION),

    EXPORTAR_PLAN_TARIFARIO("Permite exportar el plan tarifario, recuerde que para exportar el plan debe tener acceso al buscador.",
            GosTypesOfPermissionsEnum.TARIFICACION),

    GESTION_ALARMAS("Permite la gestion de alarmas asociadas al cliente.", GosTypesOfPermissionsEnum.CLIENTES),

    ENVIO_SMS("Permite enviar mensajes desde la pantalla del cliente.", GosTypesOfPermissionsEnum.CLIENTES),

    GESTION_CONCEPTOS("Permite la gesitón de conceptos de facturación.", GosTypesOfPermissionsEnum.FACTURACION),

    PROCEDIMIENTO_VERIFICACION("Permite Ver los elemento del proceso de validación", GosTypesOfPermissionsEnum.FACTURACION),

    PROCESO_VERIFICACION("Permite ejecutar los elemento del proceso de validación", GosTypesOfPermissionsEnum.FACTURACION),

    PASO_COBROS_FACTURA("Permite pasar a cobor una factura desde la pantalla de facturas de clientes o bien desde el buscador de clientes",
            GosTypesOfPermissionsEnum.FACTURACION),

    ALEA_FELIX("Permite interaccionar con alea", GosTypesOfPermissionsEnum.CLIENTES),

    ALEA_FELIX_TEMPLATE("Permite mapear las plantillas de felix", GosTypesOfPermissionsEnum.CLIENTES),

    EDITAR_ALEA_FELIX("Permite realizar modificaciones en felix", GosTypesOfPermissionsEnum.CLIENTES),

    COMUNICACIONES("Concede permisos de acceso al area de comunicaciones", GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    PARAMETROS_SISTEMA("Concede permisos ara modificar los parámetros del sistema", GosTypesOfPermissionsEnum.PARAMETRIZACION),

    EJECUCION_COMANDOS("Permite ejecutar comando desde el combo de facturación", GosTypesOfPermissionsEnum.PROCESOS_DEL_SISTEMA),

    MODIFICAR_FACTURA_CICLICA("Permite modificar una factura cíclica", GosTypesOfPermissionsEnum.FACTURACION),

    MODIFICAR_FACTURA_INMEDIATA("Permite modificar una factura inmediata", GosTypesOfPermissionsEnum.FACTURACION),

    MODIFICAR_FACTURA_OTRAS_LINEAS("Permite modificar facturas de otras lineas de facturacion", GosTypesOfPermissionsEnum.FACTURACION),

    MODIFICAR_FACTURA_PROFORMA("Permite modificar una factura Proforma", GosTypesOfPermissionsEnum.FACTURACION),

    MODIFICAR_FACTURA_ABONO("Permite modificar un abono", GosTypesOfPermissionsEnum.FACTURACION),

    ELIMINAR_FACTURA_CO("Permite eliminar una factura que está pendiente de cobro o ha sido cobrada", GosTypesOfPermissionsEnum.FACTURACION),

    ELIMINAR_FACTURA_CONTABILIDAD("Permite eliminar una factura que está en contabilidad", GosTypesOfPermissionsEnum.FACTURACION),

    EDITAR_EN_BLOQUEO("Permite realizar acciones sobre un cliente/ abonado bloqueado", GosTypesOfPermissionsEnum.CLIENTES),

    COBRO_EN_BLOQUEO("Permite realizar acciones pagos manuales, ajustes internos y crear inmediatas en bloqueo", GosTypesOfPermissionsEnum.CLIENTES),

    CAMBIAR_ABONADO_CLIENTE("Permite mover el abonado a otro cliente ", GosTypesOfPermissionsEnum.CLIENTES),

    CENTINELA("Permite acceso al centinela", GosTypesOfPermissionsEnum.CLIENTES),

    CONFIGURACION_FACTURAS("CONFIGURACION_FACTURAS", GosTypesOfPermissionsEnum.CLIENTES),

    PDA_SEGUIMIENTO("Permite acceder al posicionamiento de los técnicos", GosTypesOfPermissionsEnum.PARAMETRIZACION),

    CLEAR_PASS("Permite acceder a la provision de clearpass", GosTypesOfPermissionsEnum.CLIENTES),

    BORRAR_REFERENCIAS_SEPA("Permite eliminar las referencias SEPA del cliente", GosTypesOfPermissionsEnum.CLIENTES),

    EDITAR_PLAN_TARIFARIO("Editar Plan Tarifario", GosTypesOfPermissionsEnum.TARIFICACION),

    PROVISION_SFVIEW("Provision de SafeView", GosTypesOfPermissionsEnum.PROVISION),

    INGRESO_A_CUENTA("Permite realizar un ingreso a cuenta en la cartera del cliente", GosTypesOfPermissionsEnum.FACTURACION),

    CERRAR_INCIDENCIA("Permite cerrar una incidencia", GosTypesOfPermissionsEnum.INCIDENICAS),

    IPTV_ALTA("Integración con IPTV: alta", GosTypesOfPermissionsEnum.INTEGRACION),

    IPTV_ACTUALIZAR("Integración con IPTV: actualizar datos", GosTypesOfPermissionsEnum.INTEGRACION),

    IPTV_ELIMINAR("Integración con IPTV: eliminar cliente de iptv", GosTypesOfPermissionsEnum.INTEGRACION),

    PROC_DESHACER_PASO_A_COBROS("Deshacer el paso a cobros", GosTypesOfPermissionsEnum.FACTURACION),

    PROC_DESHACER_FACTURACION("Deshacer la facturación", GosTypesOfPermissionsEnum.FACTURACION),

    PROC_DESHACER_REMESA("Deshacer la remesa", GosTypesOfPermissionsEnum.COBROS),

    CARGOS_EN_TARJETA("Cargos en tarjeta", GosTypesOfPermissionsEnum.COBROS),

    ENVIAR_FACTURAS_ELECTRONICAS("Enviar facturas electrónicas", GosTypesOfPermissionsEnum.COBROS),

    ASISTENTE_CALL_CENTER("Asistentes de Atención al cliente", GosTypesOfPermissionsEnum.CALL_CENTER),

    CLIENTE_POTENCIAL_CALL_CENTER("Alta de cliente Potencial", GosTypesOfPermissionsEnum.CALL_CENTER),

    GESTION_ASISTENTES_CALL_CENTER("Gestión de Asistentes", GosTypesOfPermissionsEnum.CALL_CENTER),

    ENVIO_CORREO_BUSCADOR("Muestra la opción de envío de correos en el buscador", GosTypesOfPermissionsEnum.CLIENTES),

    SELECCIONAR_COLUMNAS_BUSCADOR("Permite seleccionar las columnas que se deseen ver.", GosTypesOfPermissionsEnum.CLIENTES),

    MOSTRAR_IMPRESION_CLIENTE("Permite mostrar impresión del cliente", GosTypesOfPermissionsEnum.CLIENTES),

    CAMBIO_CLIENTE_GESTOR_DOCUMENTAL("Permite cambiar un documento de cliente", GosTypesOfPermissionsEnum.CLIENTES),

    SAGE("Provision SAGE", GosTypesOfPermissionsEnum.CLIENTES),

    ASIGNADOR_ARTICULOS_CLIENTE("Permite utilizar la funcionalidad para Asignar artículos a los clientes", GosTypesOfPermissionsEnum.ALMACEN),

    SEAFILE("Permite administrar una cuenta en seafile", GosTypesOfPermissionsEnum.CLIENTES),

    MIKROTIK("Acceso a las pantallas de mikrotik", GosTypesOfPermissionsEnum.CLIENTES),

    MIKROTIK_WL("Acceso a las pantallas de mikrotik wireless", GosTypesOfPermissionsEnum.CLIENTES),

    MIKROTIK_HOTSPOT("Acceso a las pantallas de mikrotik hotspot", GosTypesOfPermissionsEnum.CLIENTES),

    AIRENETWORK("Permite lanzar operaciones en AIRE", GosTypesOfPermissionsEnum.CLIENTES),

    MASMOVIL("Permite lanzar operaciones en MM", GosTypesOfPermissionsEnum.CLIENTES),

    MASMOVIL_PORT_LIST("Muestra el listado de portabilidades", GosTypesOfPermissionsEnum.CLIENTES),

    CONFIRMAR_VENTA("Granollers. Permite la confirmación de una venta de cliente", GosTypesOfPermissionsEnum.CLIENTES),

    ALTA_COMERCIAL("Alta comercial", GosTypesOfPermissionsEnum.COMERCIAL),

    ELIMINAR_COMERCIAL("Eliminar comercial", GosTypesOfPermissionsEnum.COMERCIAL),

    EDITAR_COMERCIAL("Editar comercial", GosTypesOfPermissionsEnum.COMERCIAL),

    BUSCAR_COMERCIAL("Buscar comercial", GosTypesOfPermissionsEnum.COMERCIAL),

    ALTA_PLAN_COMISIONES("Alta plan comisiones", GosTypesOfPermissionsEnum.COMERCIAL),

    EDITAR_PLAN_COMISIONES("Editar plan comisiones", GosTypesOfPermissionsEnum.COMERCIAL),

    ELIMINAR_PLAN_COMISIONES("Eliminar plan comisiones", GosTypesOfPermissionsEnum.COMERCIAL),

    BUSCAR_PLAN_COMISIONES("Buscar plan comisiones", GosTypesOfPermissionsEnum.COMERCIAL),

    EDITAR_RAGNOS_COMISIONES("Editar plan rangos comisiones", GosTypesOfPermissionsEnum.COMERCIAL),

    ELIMINAR_ATR_CLI_AB("Permite eliminar atributos del cliente y el abonado", GosTypesOfPermissionsEnum.CLIENTES),

    DESINSTALAR_ABONADO("Permite desinstalar un abonado", GosTypesOfPermissionsEnum.ABONADO),

    CAMBIAR_TEMA("Permite cambiar el tema", GosTypesOfPermissionsEnum.SISTEMA),

    AIRE_FIJO("Permite hacer portabilidades de fijo", GosTypesOfPermissionsEnum.CLIENTES),

    CARGAR_CDRS("Permite la carga manual de CDRS", GosTypesOfPermissionsEnum.LLAMADAS),

    CALIX("Acceso Calix", GosTypesOfPermissionsEnum.CLIENTES),

    KRILL("Acceso a KWS", GosTypesOfPermissionsEnum.CLIENTES),

    PAQUETE_INCIDENCIA("Pantalla de gestión para envío de incidencias al realizar acciones sobre el abonado", GosTypesOfPermissionsEnum.COMERCIAL),

    PAQUETE_PENALIZACION("Pantalla que permitie establecer la penalización asociada a cada paquete", GosTypesOfPermissionsEnum.COMERCIAL),

    GESTION_SERVICIOS_GOLIX("Pantalla que permite establecer la plantilla de Golix asociada a los servicios de los paquete",
            GosTypesOfPermissionsEnum.COMERCIAL),

    GESTION_SERVICIOS_MASMOVIL("Pantalla que permite relacionar los servicios de Gossan con los servicios de MasMovil",
            GosTypesOfPermissionsEnum.PROVISION),

    GESTION_SERVICIOS_MASMOVIL_CLIENTE_EXTERNO(
            "Pantalla que permite relacionar los servicios de Gossan con los servicios de MasMovil cliente externo",
            GosTypesOfPermissionsEnum.PROVISION),

    GESTION_SERVICIOS_PTV_MOVIL("Pantalla que permite relacionar los servicios de Gossan con los servicios de PTV móvil",
            GosTypesOfPermissionsEnum.PROVISION),

    GESTION_SERVICIOS_PTV_FIJO("Pantalla que permite relacionar los servicios de Gossan con los servicios de PTV fijo",
            GosTypesOfPermissionsEnum.PROVISION),

    GESTION_SERVICIOS_PTV_FTTH("Pantalla que permite relacionar los servicios de Gossan con los servicios de PTV ftth",
            GosTypesOfPermissionsEnum.PROVISION),

    GESTION_SERVICIOS_AIRE_TARIFAS("Pantalla que permite relacionar los servicios de Gossan con los servicios de migracion de tarifas Aire",
            GosTypesOfPermissionsEnum.PROVISION),

    CONSULTA_DATOS_SISTEMA("Muestra información del sistema", GosTypesOfPermissionsEnum.SISTEMA),

    FACTURAI_EDITAR_FECHA("Editar fecha emision de la Factura immediata", GosTypesOfPermissionsEnum.FACTURA),

    FACTURAI_EDITAR_NUMERO("Editar campo de la factura immediata", GosTypesOfPermissionsEnum.FACTURA),

    GENERAR_M340("Generar modelo 340", GosTypesOfPermissionsEnum.FACTURA),

    DESCUENTOS_TOTALES("Descuento totales por cliente", GosTypesOfPermissionsEnum.FACTURA),

    MANAGER_CTO("Gestión de CTOs", GosTypesOfPermissionsEnum.ALMACEN),

    GENERAR_MANUAL_SII("SII Iva", GosTypesOfPermissionsEnum.FACTURA),

    MANAGER_PENALIZACIONES("Getionar las Penalizaciones", GosTypesOfPermissionsEnum.ABONADO),

    SUB_INCIDENCIAS("Permite asignar subincidencias a una incidencia", GosTypesOfPermissionsEnum.INCIDENCIAS),

    TVUP("Permite realizar altas y modificaicones en TVPlus", GosTypesOfPermissionsEnum.ABONADO),

    DOMAIN_AGIG("Permite asignar un dominios a una entidad del sistema", GosTypesOfPermissionsEnum.SISTEMA),

    PROVISION_ATENEA("Permite mostrar las pantallas de integraion con Atenea", GosTypesOfPermissionsEnum.CLIENTES),

    EDITAR_ABONADO_ATENEA("Permite editar un abonado de ATENEA", GosTypesOfPermissionsEnum.ABONADO),

    MOSTRAR_VERSIONES("Puede ver el changelog y el aviso de nuevas versiones", GosTypesOfPermissionsEnum.GENERAL),
    
    EDITAR_FECHA_CARGO_PAGO_MANUAL("Puede ver el changelog y el aviso de nuevas versiones", GosTypesOfPermissionsEnum.GESTION_COBROS),

    ;

    private String descripcion;
    private GosTypesOfPermissionsEnum tipo;

    private GosPermisosEnum(String descripcion, GosTypesOfPermissionsEnum tipo) {
        this.descripcion = descripcion;
        this.tipo = tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public GosTypesOfPermissionsEnum getTipo() {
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
            GosUserDTO user = JSFUtils.instance.getUser();
            for (DomainDTO d : user.getDominios()) {
                if (d.getId().equals(dominio)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Devuelve true si el usuario tiene al menos uno de los permisos indicados
     * 
     * @param permissions
     * @return
     */
    public static boolean areAnyGranted(GosPermisosEnum... permissions) {
        for (GosPermisosEnum permission : permissions) {
            if (tienePermiso(permission.name())) {
                return true;
            }
        }

        return false;
    }

    /**
     * Devuelve true si el usuario tiene todos los permisos indicados
     * 
     * @param permissions
     * @return
     */
    public static boolean areAllGranted(GosPermisosEnum... permissions) {
        for (GosPermisosEnum permission : permissions) {
            if (!tienePermiso(permission.name())) {
                return false;
            }
        }

        return true;
    }
}
