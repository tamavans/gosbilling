package es.gossan.gosbilling.param.gs.dto;

/**
 * Clase estática con los nombre de los parametros definidos en bbdd.
 * 
 * @author jmsanchezmartagon
 * 
 */
public enum FinalParamGSEnum {
    /**
     * Controla el modo de trabajo de la Pantalla Codigo de barras 1 = modo normal, 2 =modo lista.
     */
    BAR_CODE_MODE("BAR_CODE_MODE"),
    /**
     * Controla el modo de trabajo de la pantalla codigo de barras 1= desplica el pago y 0 aplica el pago.
     */
    BARCODE_DESAPLICA("BARCODE_DESAPLICA"),
    /**
     * Usuario para la conexión por ssh
     */
    REM_USUARIO("REM_USUARIO"),
    /**
     * pass para el usuario de conexión por ssh
     */
    REM_PASSWD("REM_PASSWD"),
    /**
     * ip o nombre de la maquina.
     */
    REM_MACHINE("REM_MACHINE"),
    /**
     * puerto del servicio
     */
    REM_PORT("REM_PORT"),
    /**
     * Procesos del sistema: parametro para obtener información inicial de la máquina.
     */
    REM_GETONLINE("REM_GETONLINE"),
    /**
     * Procesos del Sistema: Acciones habilitadas para los procesos de facturación
     */
    PROC_SISTEMA_FACT("PROC_SISTEMA_FACT"),

    /**
     * Procesos del Sistema: Acciones habilitadas para los procesos de tarificacion
     */
    PROC_SISTEMA_TAR("PROC_SISTEMA_TAR"),
    /**
     * Procesos del Sistema: Acciones habilitadas para los procesos de cobros
     */
    PROC_SISTEMA_CO("PROC_SISTEMA_CO"),

    /**
     * Comando para arrancar proceso Billing
     */
    BI_STARTSERVER("BI_STARTSERVER"),

    /**
     * Comando para parar el proceso Billing
     */
    BI_STOPSERVER("BI_STOPSERVER"),

    /**
     * Comando para arrancar el proceso del cliente.
     */
    BI_CLIENTESTART("BI_CLIENTESTART"),

    /**
     * Directorio enlace contable
     */
    BI_DIR_CONTABLE("BI_DIR_CONTABLE"),

    /**
     * Directorio enlace contable
     */
    CO_DIR_CONTABLE("CO_DIR_CONTABLE"),

    /**
     * <p>
     * Directorio donde se almacena los pasos contables de las facturas inmediatas, abonos y cíclicas editadas.
     * </p>
     * <p>
     * La existencia del parámetro habilita la funcionalidad.
     * </p>
     */
    BI_DIR_CONTABLE_ACCOUNTING("BI_DIR_CONTABLE_ACCOUNTING"),

    /**
     * PARAMETROS para recueperar posibles operaciones de la gestión de procesos.
     */
    PROCESO_GENERADOR_IMPRESION("ProcesoGeneradordeImpresion"),

    /**
     * PARAMETROS para recueperar posibles operaciones de la gestión de procesos.
     */
    PROCESO_GENERADOR_IMPRESION_XML("ProcesoGeneradordeImpresionXML"),

    BI_FACTURA_CLIENTE_PASO_COBRO("BI_FACTURA_CLIENTE_PASO_COBRO"),

    // Si no está definidio por defecto es 1
    BI_FACTURA_CLIENTE_MULTIPROCESO("BI_FACTURA_CLIENTE_MULTIPROCESO"),

    /**
     * indicador de programa contable para la conexión con el servlet.
     */
    BI_PROGRAMA_CONTABLE("BI_PROGRAMA_CONTABLE"),

    /**
     * Arranca el proceso de tasacción;
     * 
     */
    RA_STARTSERVER("RA_STARTSERVER"),

    /**
     * Para el proceso de tasacción
     */
    RA_STOPSERVER("RA_STOPSERVER"),

    /**
     * proceso de rating
     */
    RA_TAMCDR("RA_TAMCDR"),

    /**
     * RA_CDRTASACIONVELOCIDADHORA
     */
    RA_CDRTASACIONVELOCIDADHORA("RA_CDRTASACIONVELOCIDADHORA"),

    /**
     * RA_STARTCLIENTE
     */
    RA_STARTCLIENTE("RA_STARTCLIENTE"),

    /**
     * RA_STARTCLIENTERECU
     */
    RA_STARTCLIENTERECU("RA_STARTCLIENTERECU"),

    /**
     * parametro para generar CSB N19
     */
    CO_GENDEBITOLANZADOR("CO_GENDEBITOLANZADOR"),

    /**
     * CO_DIR_GETDEBITO
     * 
     * directorio donde se obtienen los ficheros csb subidos por el cliente
     */

    CO_DIR_GETDEBITO("CO_DIR_GETDEBITO"),

    /**
     * Directorio donde se han generado los ficheros gen N19
     */
    CO_DIR_GENDEBITO("CO_DIR_GENDEBITO"),

    /**
     * obliga a que todos los registos de la remesa vayan por rcurr
     */
    CO_GENDEBITO_FORCE_RCURR("CO_GENDEBITO_FORCE_RCURR"),

    /**
     * Token stripe
     */
    CO_STRIPE("CO_STRIPE"),

    /**
     * añade un cargo extra al importe total de la factura.
     */
    CO_STRIPE_CARGO("CO_STRIPE_CARGO"),

    /**
     * indica que forma de pago corresponde con stripe
     */
    CO_STRIPE_FORMA_PAGO("CO_STRIPE_FORMA_PAGO"),

    /**
     * Indicador de la lectura de fecha desde fichero
     */
    FECHA_N19_FICHERO("FECHA_N19_FICHERO"),

    /**
     * Valor por defecto codigo de estado GESTIONDEUDA_ESTADO
     */
    GESTIONDEUDA_ESTADO("GESTIONDEUDA_ESTADO"),

    /**
     * GESTIONDEUDA_ESTADO_DEBUG
     */
    GESTIONDEUDA_ESTADO_DEBUG("GESTIONDEUDA_ESTADO_DEBUG"),

    /**
     * valor por defecto del campo descripción de la entidad incidencia_paso
     */
    GESTIONDEUDA_MENSAJE_DEFECTO("GESTIONDEUDA_MENSAJE_DEFECTO"),

    /**
     * codigo por defecto asignación
     */
    GESTIONDEUDA_ASIGNA("GESTIONDEUDA_ASIGNA"),

    /**
     * codigo por defect de trabajo_sp
     */
    GESTIONDEUDA_TRABAJO("GESTIONDEUDA_TRABAJO"),

    /**
     * codigo que se setea cuando se avanza la incidencia desde el proceso generación de alarmas de deudas
     */
    GESTIONDEUDA_TRABAJO_POST("GESTIONDEUDA_TRABAJO_POST"),

    /**
     * codigo de prioridad por defecto
     */
    GESTIONDEUDA_PRIORID("GESTIONDEUDA_PRIORID"),

    /**
     * valor del tipo por defecto.
     */
    GESTIONDEUDA_TIPO("GESTIONDEUDA_TIPO"),

    /**
     * mensaje a utilizar al generar comunicaciones de devolución
     */
    GESTIONDEUDA_MENSAJE_SMS("GESTIONDEUDA_MENSAJE_SMS"),

    /**
     * <b>Opcional</b><br>
     * Si está definido se creará un cargo extra al procesar las devoluciones.<br>
     * Importe a aplicar al cargo extra por devolución.
     */
    DEVOLUCION_CARGO_EXTRA_IMPORTE("DEVOLUCION_CARGO_EXTRA_IMPORTE"),

    /**
     * <b>Opcional</b><br>
     * Si está definido establece que, el cargo extra se asociará al periodo de la factura y no al siguiente periodo facturable.
     */
    DEVOLUCION_CARGO_EXTRA_RECUPERAR_PERIODO_FACTURA("DEVOLUCION_CARGO_EXTRA_RECUPERAR_PERIODO_FACTURA"),

    /**
     * <b>Obligatorio</b><br>
     * Código del concepto a aplicar al cargo extra por devolución.
     */
    DEVOLUCION_CARGO_EXTRA_COD_CONCEPTO("DEVOLUCION_CARGO_EXTRA_COD_CONCEPTO"),

    /**
     * <b>Opcional</b><br>
     * Descripción del concepto a aplicar al cargo extra por devolución.<br>
     * Permite la etiqueta <code>#NUM_FACTURA#</code>, que será sustituida por el número de la factura devuelta.
     */
    DEVOLUCION_CARGO_EXTRA_DESC_CONCEPTO("DEVOLUCION_CARGO_EXTRA_DESC_CONCEPTO"),

    /**
     * <b>Opcional</b><br>
     * Si está definido establece que, solo se aplica el cargo extra si el cliente está activo en el momento de crear el cargo extra.<br>
     * Por defecto se aplica siempre.
     */
    DEVOLUCION_CARGO_EXTRA_APLICAR_SI_CLIENTE_ESTA_ACTIVO("DEVOLUCION_CARGO_EXTRA_APLICAR_SI_CLIENTE_ESTA_ACTIVO"),

    /**
     * Importe por devolución de domiciliación a aplicar directamente en la gestión de cobro
     */
    CARGO_DIRECTO_DEVOLUCION("CARGO_DIRECTO_DEVOLUCION"),

    /**
     * BI PROGRAMA CONTABLE COBROS
     */
    BI_PROGRAMA_CONTABLE_COBROS("BI_PROGRAMA_CONTABLE_COBROS"),

    /**
     * ubicacion de ficheros en la gestion documental
     */
    GESTIONDOCUMENTAL_PWD("GESTIONDOCUMENTAL_PWD"),

    /**
     * acceso al fichero de claves
     */
    GDRIVE_KEY_FILE("GDRIVE_KEY_FILE"),

    /**
     * directorio donde se almacenan los ficheros.
     */
    GDRIVE_KEY_FOLDER("GDRIVE_KEY_FOLDER"),

    /**
     * gestión documental store
     */
    GESTIONDOCUMENTAL_STORE("GESTIONDOCUMENTAL_STORE"),

    /**
     * Parametro que controla si se cierran las cajas todos los días (si es así el sistema no permite movimientos hasta que se cierre).
     */
    CAJA_MODO_CIERRE("CAJA_MODO_CIERRE"),

    /**
     * indica el informe a imprimir desde mis cajas.
     */
    CAJA_INFORME("CAJA_INFORME"),

    /**
     * indica la localidad por defecto.
     */
    DEF_LOCALIDAD("dir.loc.defecto"),
    /**
     * indica la provincia por defecto.
     */
    DEF_PROVINCIA("dir.prov.defecto"),
    /**
     * indica el pais por defecto.
     */
    DEF_PAIS("dir.pais.defecto"),

    /**
     * trata el campo numero como uno de texto libre
     */
    NUMERO_LIBRE("NUMERO_LIBRE"),

    /**
     * plantilla par envío de informes.
     */
    PLANTILLA_ENVIO_INFORMES("PLANTILLA_ENVIO_INFORMES"),

    SERVICIOS_EXTERNOS("SERVICIOS_EXTERNOS"),

    SIPWISE_APACHE_URL("xmlrpc.sipwise.apache.url"),

    SIPWISE_APACHE_USER("xmlrpc.sipwise.apache.user"),

    SIPWISE_APACHE_PASS("xmlrpc.sipwise.apache.pass"),

    SIPWISE_APP_USER("xmlrpc.sipwise.app.user"),

    SIPWISE_APP_PASS("xmlrpc.sipwise.app.pass"),

    SIPWISE_APP_TYPE("xmlrpc.sipwise.app.type"),

    ALEA_XEMA_NOMBRE_SERV("ALEA_XEMA_NOMBRE_SERV"),

    ALEA_XEMA_ASOCIAR("ALEA_XEMA_ASOCIAR"),

    ALEA_XEMA_ELIMINAR("ALEA_XEMA_ELIMINAR"),

    // dirección contable de cobros, ficheros generados de contabilidad
    BI_DIR_CONTABLE_COBROS("BI_DIR_CONTABLE_COBROS"),

    // dirección contable de cobros, ficheros generados de contabilidad
    BI_DIR_CONTABLE_COBROS_WEB("BI_DIR_CONTABLE_COBROS_WEB"),

    URL_INCIDENCIA_PARTE("URL_INCIDENCIA_PARTE"),

    URL_INCIDENCIA_PARTE_DEFAULT("URL_INCIDENCIA_PARTE9999"),

    // GESTION DE ENVIO DE MENSAJES
    SMS_PROVEEDOR("SMS_PROVEEDOR"),

    BULK_SMS_USER("BULK_SMS_USER"),

    BULK_SMS_PASSWD("BULK_SMS_PASSWD"),

    BULK_SMS_URL_CONSULTA("BULK_SMS_URL_CONSULTA"),

    BULK_SMS_URL_ENVIO("BULK_SMS_URL_ENVIO"),

    MENSATEK_USER("MENSATEK_USER"),

    MENSATEK_PASS("MENSATEK_PASS"),

    MENSATEK_URL_ENVIO("MENSATEK_URL_ENVIO"),

    MENSATEK_URL_CONSULTA("MENSATEK_URL_CONSULTA"),

    MENSATEK_REMITENTE("MENSATEK_REMITENTE"),

    MENSATEK_REPORT("MENSATEK_REPORT"),

    MENSATEK_MAIL_REPORT("MENSATEK_MAIL_REPORT"),

    // NOMBRE EMPRESA
    NOMBRE_EMPRESA("NOMBRE_EMPRESA"),

    // logo para la impresion de faccturas por email
    ADOBE_LOGO("ADOBE_LOGO"),

    // nombre de la factura a enviar por mail
    NOMBRE_FACTURA("NOMBRE_FACTURA"),

    // clase customizada de carga de parametros de impresion
    PROCESO_IMPRESION_PARAMETROS("PROCESO_IMPRESION_PARAMETROS"),

    // indican parametros alternativos para carga externa de la factura y la clase
    FACTURA_IMPR_PERSONALIZADA("FACTURA_IMPR_PERSONALIZADA"),

    // indica al sistema si debe poner la fecha del mes en el nombre de la factura.
    PONER_FECHA_NOMBRE_FACTURA("PONER_FECHA_NOMBRE_FACTURA"),

    // indica al sistema si debe poner el número de la factura en el nombre de la factura.
    PONER_NUM_FACTURA_NOMBRE_FACTURA("PONER_NUM_FACTURA_NOMBRE_FACTURA"),

    // si esta informado indica el tiempo de espera en milisegundos entre el envio de un correo y otro
    DELAY_MAIL("DELAY_MAIL"),

    DELAY_SMS("DELAY_SMS"),

    // si está a 1 el sms se envía como certificado
    COM_SMS_CERTIFICADO("COM_SMS_CERTIFICADO"),

    /**
     * puerto del proceso facturacion
     */
    PROCESS_SOCKET_FACT_PORT("PROCESS_SOCKET_FACT_PORT"),
    /**
     * direccion del servidor
     */
    PROCESS_SOCKET_FACT_SERVER("PROCESS_SOCKET_FACT_SERVER"),

    /**
     * 
     */
    DESC_TARIF_COMPATIBLE("DESC_TARIF_COMPATIBLE"),

    /**
     * indica si felix está activo
     */
    ALEA_FELIX("ALEA_FELIX"),
    /**
     * identificador alea Felix
     */
    ALEA_FELIX_TOKEN("ALEA_FELIX_TOKEN"),
    /**
     * url conexión a felix
     */
    ALEA_FELIX_URL("ALEA_FELIX_URL"),

    /**
     * Si existe se interpreta que variso esquemas usan el mismo felix. Alea Share felix
     */
    ALEA_FELIX_SHARE("ALEA_FELIX_SHARE"),

    ALEA_FELIX_PERFIL("ALEA_FELIX_PERFIL"),

    /**
     * Si existe, interpreta en el alta cliente felix si el campo nserie llega vacío lo genere siguiendo el formato FFFFFFFFFFF00000
     */
    ALEA_FELIX_GEN_SERIAL("ALEA_FELIX_GEN_SERIAL"),

    /**
     * Si existe y el usuario tiene permiso de callcenter muestra un alias definido en gossan y filtra las plantillas seleccionables (solo alta).
     */
    ALEA_FELIX_ALIAS("ALEA_FELIX_ALIAS"),

    /**
     * plantilla para el envio de factuas al cliente a través del proceso de sistema.
     */
    PLANTILLA_ENVIO_PROCESO_FACTURAS("PLANTILLA_ENVIO_PROCESO_FACTURAS"),

    /**
     * nombre proceso
     */
    BI_START_PROCESS_NAME("BI_START_PROCESS_NAME_"),

    /**
     * arrancar proceso.
     */
    BI_START_PROCESS("BI_START_PROCESS_"),

    MAIL_FROM_CLIENTE("MAIL_FROM_CLIENTE"),

    /**
     * Cuenta contable por defecto para la creación de conceptoss.
     */
    CTA_CONTABLE_DEFECTO("CTA_CONTABLE_DEFECTO"),

    /**
     * configuración de query string conexión mysql radiuss
     */
    RADIUS_QUERY_STRING("RADIUS_QUERY_STRING"),

    /**
     * SI su valor no es vacío indica que están activas las notificaciones al asignado.
     */
    ACTIVAR_NOTIF_INCIDENCIA("ACTIVAR_NOTIF_INCIDENCIA"),

    INCIDENCIA_TEMPLATE_SERIVCETONIC("INCIDENCIA_TEMPLATE_SERIVCETONIC"),

    INCIDENCIA_MAIL_SERIVCETONIC("INCIDENCIA_MAIL_SERIVCETONIC"),

    FORMATO_FECHA_EFMAIL("FORMATO_FECHA_EFMAIL"),

    LOCALE_FECHA_EFMAIL("LOCALE_FECHA_EFMAIL"),

    // ENVIO DE CORREO CLIENTE
    APP_CLIENTE_MAIL_HOST("app.cliente.email.host"),

    APP_CLIENTE_MAIL_PORT("app.cliente.email.port"),

    APP_CLIENTE_MAIL_PROTOCOLO("app.cliente.email.protocolo"),

    APP_CLIENTE_MAIL_USR("app.cliente.email.usr"),

    APP_CLIENTE_MAIL_PASS("app.cliente.email.pass"),

    APP_CLIENTE_MAIL_FROM("app.cliente.email.from"),

    APP_CLIENTE_MAIL_FROM_ERROR("app.cliente.email.from.error"),

    APP_CLIENTE_MAIL_FROM_NAME("app.cliente.email.from.name"),

    APP_CLIENTE_MAIL_REPLY("app.cliente.email.reply"),

    APP_CLIENTE_MAIL_DEFAULT_ENCODING("app.cliente.email.default.encoding"),

    APP_CLIENTE_MAIL_KEY_PROPERTIES("app.cliente.email.propeties_key_"),

    APP_CLIENTE_MAIL_VALUE_PROPERTIES("app.cliente.email.propeties_value_"),

    TEMPLATE_MAIL_ENVIO_INDIVIDUAL_FACTURA("TEMPLATE_MAIL_ENV_INDIVIDUDAL_FACTURA"),

    TEMPLATE_MAIL_ENVIO_ALARMA("TEMPLATE_MAIL_ENV_ALARMA"),

    TEMPLATE_MAIL_ENVIO_BUSCADOR("TEMPLATE_MAIL_ENV_BUSCADOR"),

    TEMPLATE_MAIL_ENVIO_NOTIFICACION("TEMPLATE_MAIL_ENV_NOTIFICACION"),

    TEMPLATE_MAIL_ENVIO_GESTOR_DOCUMENTAL("TEMPLATE_MAIL_ENVIO_GESTOR_DOCUMENTAL"),

    /**
     * Al generar un abonado le establece como fecha de emisión el día actual
     */
    FECHA_ABONO("FECHA_ABONO"),

    CLI_OPERACION_KEY("CLI_OPERACION_KEY_"),

    CLI_OPERACION_VALUE("CLI_OPERACION_VALUE_"),

    ABN_OPERACION_KEY("ABN_OPERACION_KEY_"),

    ABN_OPERACION_VALUE("ABN_OPERACION_VALUE_"),

    URL_CENTINELA("URL_CENTINELA"),

    /* AIEDBA Avanzar Incidencias En Bloque Automatizadas */
    AIEBA_TRABAJO_ACTUAL("AIEBA_TRABAJO_ACTUAL_"),

    AIEBA_TRABAJO_SIGUIENTE("AIEBA_TRABAJO_SIGUIENTE_"),

    AIEBA_NDIAS("AIEBA_NDIAS_"),

    AIEBA_BLOQUEO("AIEBA_BLOQUEO_"),

    CLEAR_PASS_URL("CLEAR_PASS_URL"),

    CLEAR_PASS_PUERTO("CLEAR_PASS_PUERTO"),

    CLEAR_PASS_USU("CLEAR_PASS_USU"),

    CLEAR_PASS_PASS("CLEAR_PASS_PASS"),

    CLEAR_PASS_ELIMINAR_ENDPOINT("CLEAR_PASS_ELIMINAR_ENDPOINT"),

    // Si existe y no hay notificaciones, al modificar una incidencia envia el parte de trabajo indicado en esta propiedad
    ENVIO_EMAIL_INCIDENCIA("ENVIO_EMAIL_INCIDENCIA"),

    ENVIO_EMAIL_INCIDENCIA_ASUNTO_TIPO("ENVIO_EMAIL_INCIDENCIA_ASUNTO_TIPO"),

    // indica al sistema que escribe el seguimiento de los informes en bbdd.
    ACTIVAR_LOG_INFORMES("ACTIVAR_LOG_INFORMES"),

    GOOGLE_API_SC_KEY("GOOGLE_API_SC_KEY"),

    GOOGLE_API_SC_MAIL("GOOGLE_API_SC_MAIL"),

    GOOGLE_API_SC_APP_NAME("GOOGLE_API_SC_APP_NAME"),

    LOG_ENVIO_MAIL("LOG_ENVIO_MAIL"), // url directorio donde se almacenan los log de envío de correo.

    // por defecto al editar un abonado lo hace en modo histórico.
    EDITAR_ABONADO_CON_HISTORICO("EDITAR_ABONADO_CON_HISTORICO"),

    // bloquea la fecha del pago manual y obliga a que sea la fecha actual.
    GC_BLQ_FEC_PAGO_MANUAL("GC_BLQ_FEC_PAGO_MANUAL"),

    ASUNTO_RECUPERAR_PASS("ASUNTO_RECUPERAR_PASS"),

    PLANTILLA_RECUPERAR_PASS("PLANTILLA_RECUPERAR_PASS"),

    ESENDEX_USER("ESENDEX_USER"),

    ESENDEX_PASS("ESENDEX_PASS"),

    ESENDEX_URL_ENVIO("ESENDEX_URL_ENVIO"),

    ESENDEX_ACCOUNT("ESENDEX_ACCOUNT"),

    POLARIS_PAQINTET("POLARIS_PAQINTET"),

    MOSTAR_OBSERVACIONES_CLIENTES("MOSTAR_OBSERVACIONES_CLIENTES"),

    MOSTAR_DESCUENTOS_TARIFARIOS_ABONADO("MOSTAR_DESCUENTOS_TARIFARIOS_ABONADO"),

    MOSTAR_CAMPO_GRP_IMPRESION_EN_SERVICIOS_DEL_CLIENTE("MOSTAR_CAMPO_GRP_IMPRESION_EN_SERVICIOS_DEL_CLIENTE"),

    // genera un cargo extra al abonado cuando esta activo esta operacion y el usuario selecciona un producto que genera cargo extra.
    GEN_CARGO_EXTRA_AB_ARTICULO("GEN_CARGO_EXTRA_AB_ARTICULO"),

    // almacen del que se retira el artículo para mantener el stock
    GEN_CARGO_EXTRA_AB_ARTICULO_ALMACEN("GEN_CARGO_EXTRA_AB_ARTICULO_ALMACEN"),

    // activa el buscador de articulos en los cargos extras, asigna el concepto del artículo
    CARGOS_EXTRA_ACTIVAR_BUSCADOR_ARTICULO("CARGOS_EXTRA_ACTIVAR_BUSCADOR_ARTICULO"),

    // indica si al hacer un pago manual se imprime la factura como factura (1) o recibo. (2)
    PAGO_MANUAL_E_IMPRESION("PAGO_MANUAL_E_IMPRESION"),
    // ,
    //
    // // muestra el generador de iban en el alta de clientes.
    // MOSTRAR_GEN_IBAN("MOSTRAR_GEN_IBAN")
    // si el cliente no tiene nada en cat cliente se imprime el recibo aquí indicado
    INFORME_RECIBO("INFORME_RECIBO"),

    DEF_BUSCADOR_CLIENTES_DIR("DEF_BUSCADOR_CLIENTES_DIR"),

    /**
     * indica que al reailzar la baja se cree una alarma para la provisión, el valor será el código de la provisión a utilizar.
     */
    ALARMA_PROVISION_BAJA("ALARMA_PROVISION_BAJA"),

    ARTICULO_ACTIVAR_VAL_UNICO_MARCA_MODELO("ARTICULO_ACTIVAR_VAL_UNICO_MARCA_MODELO"),

    /**
     * Configuración y envio de GNOKIISMSD_SMS
     */
    // GNOKIISMSD_SMS_USER("GNOKIISMSD_SMS_USER"),
    // GNOKIISMSD_SMS_PASSWD("GNOKIISMSD_SMS_PASSWD"),

    GNOKIISMSD_SMS_URL("GNOKIISMSD_SMS_URL"),

    /**
     * Configuración y envio de GAMMU
     */
    GAMMU_SMS_URL("GAMMU_SMS_URL"),

    GAMMU_CREATOR_ID("GAMMU_CREATOR_ID"),

    // validación alta incidencia con tecnico asigando
    INC_VAL_ASIGNACION_TECNICO("INC_VAL_ASIGNACION_TECNICO"),

    // valida que se informe el campo acción correctiva
    INC_VAL_OBL_ACCION_CORRECTIVA("INC_VAL_OBL_ACCION_CORRECTIVA"),

    // muestra los técnicos en un campo de selección
    INC_VER_TECNICO_MODO_SELECT("INC_VER_TECNICO_MODO_SELECT"),

    // copia el usuario en el esquema del que hace login.
    USUARIO_APP_DATA("USUARIO_APP_DATA"),

    // en la edición del cliente no validará el telefono.
    CLIENTE_NO_VALIDAR_TELEFONO("CLIENTE_NO_VALIDAR_TELEFONO"),

    EDITAR_ABONADO_MOSTRAR_SECCIONES("EDITAR_ABONADO_MOSTRAR_SECCIONES"),

    SERVICIOS_CLIENTES_ABRIR_SECCIONES("SERVICIOS_CLIENTES_ABRIR_SECCIONES"),

    // La fecha de baja de un abonado tiene que ser igual o superior al mes en curso
    FECHA_BAJA_MINMES("FECHA_BAJA_MINMES"),

    // lo usamos en gosbilling para saber si esta configurado, es un parametro obl para gosresources
    FACTURAE_TIPO_PERSONA("facturae.emisor.tipo_persona"),

    // limite de resultados de los buscadores
    BUSCADOR_LIMITE_RESULTADOS("BUSCADOR_LIMITE_RESULTADOS"),

    // no utiliza los comodines por defecto en las búsquedas, relentiza mucho la query
    BUSCADOR_NO_USAR_COMODIN("BUSCADOR_NO_USAR_COMODIN"),

    // evita qe se valide al dar de alta el abonado el txt_terminal como telefono en RA_LLaMADAS y la fec de instalación.
    SALTAR_VALIDACION_LLAMADAS_TERMINAL("SALTAR_VALIDACION_LLAMADAS_TERMINAL"),

    INC_VAL_FEC_CITA("INC_VAL_FEC_CITA"),

    /**
     * cliente timeout,
     */
    HTTP_CLIENT_TIMEOUT("HTTP_CLIENT_TIMEOUT"),

    PR_PROVISION_SERVICIOS("PR_PROVISION_SERVICIOS"),

    CONN_SFVIEW("CONN_SFVIEW"),

    ACTIVAR_ENVIO_MAIL_FORMA_PAGO("ACTIVAR_ENVIO_MAIL_FORMA_PAGO"),

    // indica las secciones que se muestran desplegadas en el cliente.
    EDITAR_CLIENTE_MOSTRAR_SECCIONES("EDITAR_CLIENTE_MOSTRAR_SECCIONES"),

    MOSTRAR_PARTE_TRABAJO("MOSTRAR_PARTE_TRABAJO"),

    // muestra una columna con los atributos
    EXCEL_CLIENTE_MOSTRAR_ATRIBUTOS("EXCEL_CLIENTE_MOSTRAR_ATRIBUTOS"),

    // muestra una columna con los paquetes
    EXCEL_CLIENTE_MOSTRAR_PAQUETES("EXCEL_CLIENTE_MOSTRAR_PAQUETES"),

    // MOSTRAR una conluman con los articulos.
    EXCEL_ABONADO_MOSTRAR_ARTICULOS("EXCEL_ABONADO_MOSTRAR_ARTICULOS"),

    EXCEL_ABONADO_MOSTRAR_ATRIBUTOS("EXCEL_ABONADO_MOSTRAR_ATRIBUTOS"),

    NOMBRE_OPERACION_ANULAR_BAJA("NOMBRE_OPERACION_ANULAR_BAJA"), // nombre de la operación Anular baja

    /**
     * <p>
     * Muestra en la pantalla de servicios del cliente los atributos indicados en la lista. Los atributo se separar por el carácter coma (,).
     * </p>
     * <p>
     * Para cada atributo se puede indicar el color en el que se mostrará el título y el valor. Los colores se indicarán en hexadecimal. Para separar
     * el código de atributo de los colores se utiliza el carácter almohadilla (#) y para separar los colores del título y valor punto y coma (;).
     * </p>
     * <p>
     * Ejemplos del valor del parámetro:
     * <p>
     * - Mostrar atributos sin aplicar colores = 100,200,300
     * </p>
     * <p>
     * - Mostrar atributos aplicando color rojo (FF0000) al valor del atributo 200 = 100,200#FF0000,300
     * </p>
     * <p>
     * - Mostrar atributos aplicando color rojo (FF0000) al valor y azul (0000FF) al título del atributo 200 = 100,200#0000FF;FF0000,300. ¡Atención!
     * En este caso el primer color es para el título y el segundo es para el valor.
     * </p>
     * Nota: No es posible establecer un color solo para el título.
     * </p>
     */
    MOSTRAR_ATRIBUTOS_CLIENTES("MOSTRAR_ATRIBUTOS_CLIENTES"),

    /**
     * <p>
     * Muestra en la pantalla de servicios del cliente los atributos indicados en la lista. Los atributo se separar por el carácter coma (,).
     * </p>
     * <p>
     * Para cada atributo se puede indicar el color en el que se mostrará el título y el valor. Los colores se indicarán en hexadecimal. Para separar
     * el código de atributo de los colores se utiliza el carácter almohadilla (#) y para separar los colores del título y valor punto y coma (;).
     * </p>
     * <p>
     * Ejemplos del valor del parámetro:
     * <p>
     * - Mostrar atributos sin aplicar colores = 100,200,300
     * </p>
     * <p>
     * - Mostrar atributos aplicando color rojo (FF0000) al valor del atributo 200 = 100,200#FF0000,300
     * </p>
     * <p>
     * - Mostrar atributos aplicando color rojo (FF0000) al valor y azul (0000FF) al título del atributo 200 = 100,200#0000FF;FF0000,300. ¡Atención!
     * En este caso el primer color es para el título y el segundo es para el valor.
     * </p>
     * Nota: No es posible establecer un color solo para el título.
     * </p>
     */
    MOSTRAR_ATRIBUTOS_ABONADOS("MOSTRAR_ATRIBUTOS_ABONADOS"),

    // dias del año separados por comas
    CALENDARIO_FESTIVOS("CALENDARIO_FESTIVOS"),

    // Indica que la cuenta contable es obligatoria y debe ser mayor de x char
    CUENTA_CONTABLE_OBLIGATORIA("CUENTA_CONTABLE_OBLIGATORIA"),

    EDITAR_ABONADO_CCS_OBSERVACIONES_CLIENTE("EDITAR_ABONADO_CCS_OBSERVACIONES_CLIENTE"),

    // DESACTIVAR_AMORTIZACION_EN_PAGO_MANUAL
    DESACTIVAR_AMORTIZACION_EN_PAGO_MANUAL("DESACTIVAR_AMORTIZACION_EN_PAGO_MANUAL"),

    BUSCADOR_INCIDENCIAS_DIAS_FECHA_CREACION("BUSCADOR_INCIDENCIAS_DIAS_FECHA_CREACION"),

    BUSCADOR_INCIDENCIAS_INCI_ESTADO("BUSCADOR_INCIDENCIAS_INCI_ESTADO"),

    NUM_ATRIBUTOS_ARTICULOS_DEF("NUM_ATRIBUTOS_ARTICULOS_DEF"),

    ALEA_ONT("ALEA_ONT"),

    ALEA_ONOFF("ALEA_ONOFF"),

    IPTV_CONN("IPTV_CONN"),

    CLI_POT_CAT_CLIENTE("CLI_POT_CAT_CLIENTE"),

    CLI_POT_GRP_IMPRESION("CLI_POT_GRP_IMPRESION"),

    CLI_POT_FORMA_PAGO("CLI_POT_FORMA_PAGO"),

    CLI_POT_CAT_IMPOSTIVA("CLI_POT_CAT_IMPOSTIVA"),

    CLI_POT_CAT_IMPRESION("CLI_POT_CAT_IMPRESION"),

    CLI_POT_CICLO("CLI_POT_CICLO"),

    // conexion sqlServer
    GRANOLLERS_SQL_SERVER("GRANOLLERS_SQL_SERVER"),

    GRANOLLERS_SQL_SERVER_USER("GRANOLLERS_SQL_SERVER_USER"),

    GRANOLLERS_SQL_SERVER_PASSWORD("GRANOLLERS_SQL_SERVER_PASSWORD"),

    // si existe muestra la relacion entre paquete y grp impresion, alta/Editar Paquete y filtro en la selección de paq abonado
    PAQUETE_GRP_IMPRESION_ACTIVO("PAQUETE_GRP_IMPRESION_ACTIVO"),

    PAQUETE_RESTRICCION_CAMBIO_MISMO_PRODUCTO("PAQUETE_RESTRICCION_CAMBIO_MISMO_PRODUCTO"),

    // activa el filtro por categoría del cliente en la edición del abonado
    PAQUETE_CAT_CLIENTE_ACTIVO("PAQUETE_CAT_CLIENTE_ACTIVO"),

    // indicar unidades en los servicios opcionales
    INDICAR_UNIDADES_ABONADO_SERV_OPC("INDICAR_UNIDADES_ABONADO_SERV_OPC"),

    // muestra los descuentos.
    ABONADO_SERVICIO_MOSTRAR_DESCUENTOS("ABONADO_SERVICIO_MOSTRAR_DESCUENTOS"),

    OCULTAR_ABONADO_SERV_OPC_NOVIGENTE("OCULTAR_ABONADO_SERV_OPC_NOVIGENTE"),

    // si existe, los campos pais, provincia, localidad y calle pasan a ser editables.
    CREAR_PARAMETROS_DIRECCION("CREAR_PARAMETROS_DIRECCION"),

    ACTIVAR_CALLE_CALLEJERO_DIRECCION("ACTIVAR_CALLE_CALLEJERO_DIRECCION"),

    // Indica la forma en la que se podrá obtener el código de los clientes
    // AUTOMATICO = Sólo será posible de forma automatico
    // MANUAL = Sólo será posible de forma manual
    // Si no establecemos nada se permitirá de ambas formas
    MODO_CODIGO_CLIENTE("MODO_CODIGO_CLIENTE"),

    /*
     * Parámetros configuración de la incidencia que se crear en el cliente potencial
     */
    CLIENTE_POTENCIAL_INCIDENCIA_ESTADO("CLIENTE_POTENCIAL_INCIDENCIA_ESTADO"),

    CLIENTE_POTENCIAL_INCIDENCIA_ASIGNACION("CLIENTE_POTENCIAL_INCIDENCIA_ASIGNACION"),

    CLIENTE_POTENCIAL_INCIDENCIA_TRABAJO("CLIENTE_POTENCIAL_INCIDENCIA_TRABAJO"),

    CLIENTE_POTENCIAL_INCIDENCIA_PRIORIDAD("CLIENTE_POTENCIAL_INCIDENCIA_PRIORIDAD"),

    CLIENTE_POTENCIAL_INCIDENCIA_TIPO("CLIENTE_POTENCIAL_INCIDENCIA_TIPO"),

    /*
     * Parámetros configuración de la incidencia ALTA DE CLIENTE NOTIF COMERCIAL que se crear en el cliente potencial
     */
    CLIENTE_POTENCIAL_INCIDENCIA_ESTADO_COMERCIAL("CLIENTE_POTENCIAL_INCIDENCIA_ESTADO_COMERCIAL"),

    CLIENTE_POTENCIAL_INCIDENCIA_ASIGNACION_COMERCIAL("CLIENTE_POTENCIAL_INCIDENCIA_ASIGNACION_COMERCIAL"),

    CLIENTE_POTENCIAL_INCIDENCIA_TRABAJO_COMERCIAL("CLIENTE_POTENCIAL_INCIDENCIA_TRABAJO_COMERCIAL"),

    CLIENTE_POTENCIAL_INCIDENCIA_PRIORIDAD_COMERCIAL("CLIENTE_POTENCIAL_INCIDENCIA_PRIORIDAD_COMERCIAL"),

    CLIENTE_POTENCIAL_INCIDENCIA_TIPO_COMERCIAL("CLIENTE_POTENCIAL_INCIDENCIA_TIPO_COMERCIAL"),

    // Cadena de texto con el nombre del estado que indica que existe servicio en una dirección dada
    CLIENTE_POTENCIAL_ESTADO_SERVICIABILIDAD_OK("CLIENTE_POTENCIAL_ESTADO_SERVICIABILIDAD_OK"),

    CLIENTE_POTENCIAL_CREAR_ABONADOS("CLIENTE_POTENCIAL_CREAR_ABONADOS"),

    // parametros sage
    INTEGRACION_SAGE_URL_SERVICE("INTEGRACION_SAGE_URL_SERVICE"),

    INTEGRACION_SAGE_KEY("INTEGRACION_SAGE_KEY"),

    // Por defecto tendrá el valor RFER
    INTEGRACION_SAGE_SOCIETAT("INTEGRACION_SAGE_SOCIETAT"),

    ASIGNADOR_ARTICULOS_CLIENTES_CLIENTE_DEFAULT("ASIGNADOR_ARTICULOS_CLIENTES_CLIENTE_DEFAULT"),

    ASIGNADOR_ARTICULOS_CLIENTES_ALMACEN_DEFAULT("ASIGNADOR_ARTICULOS_CLIENTES_ALMACEN_DEFAULT"),

    ASOCIAR_ID_ABONADO_ARTICULO_MODO_REDUCIDO("ASOCIAR_ID_ABONADO_ARTICULO_MODO_REDUCIDO"),

    LLEIDANET_SMS_URL("LLEIDANET_SMS_URL"),

    LLEIDANET_USER("LLEIDANET_USER"),

    LLEIDANET_PASS("LLEIDANET_PASS"),

    LLEIDANET_CMAIL("LLEIDANET_CMAIL"),

    LLEIDANET_CTIPO("LLEIDANET_CTIPO"),

    LLEIDANET_CLANG("LLEIDANET_CLANG"),

    LLEIDANET_CID("LLEIDANET_CID"),

    LLEIDANET_CNAME("LLEIDANET_CNAME"),

    LLEIDANET_SRC("LLEIDANET_SRC"),

    IMPAGO_NOTIF_SMS_TRABAJO("IMPAGO_NOTIF_SMS_TRABAJO"),

    IMPAGO_NOTIF_MAIL_TRABAJO("IMPAGO_NOTIF_MAIL_TRABAJO"),

    IMPAGO_NOTIF_MAIL_SUBJECT_TRABAJO("IMPAGO_NOTIF_MAIL_SUBJECT_TRABAJO"),

    IMPAGO_NOTIF_MAIL_FNAME_TRABAJO("IMPAGO_NOTIF_MAIL_FNAME_TRABAJO"),

    IMPAGO_NOTIF_MAIL_ECERTIFICADO("IMPAGO_NOTIF_MAIL_ECERTIFICADO"),

    IMPAGO_NOTIF_MAIL_FROM("IMPAGO_NOTIF_MAIL_FROM"),

    // tecnicos asociados a la incidencia de aviso de impago.
    IMPAGO_AVISO_TECNICOS("IMPAGO_AVISO_TECNICOS"),

    IMPAGO_MAIL_NOTIF_ERROR("IMPAGO_MAIL_NOTIF_ERROR"),

    CO_GENDEBITO_AGRP_CLI("CO_GENDEBITO_AGRP_CLI"),

    CO_GENDEBITO_TIPODOCUM_8("CO_GENDEBITO_TIPODOCUM_8"),

    ASISTENES_PRESUBJECT("ASISTENES_PRESUBJECT"),

    // SMS txtlocal
    TXTLOCAL_SMS_USER("TXTLOCAL_SMS_USER"),

    TXTLOCAL_SMS_PASSWD("TXTLOCAL_SMS_PASSWD"),

    TXTLOCAL_SMS_URL_ENVIO("TXTLOCAL_SMS_URL_ENVIO"),

    TXTLOCAL_SMS_URL_CONSULTA("TXTLOCAL_SMS_URL_CONSULTA"),

    TXTLOCAL_SMS_REMITENTE("TXTLOCAL_SMS_REMITENTE"),

    TXTLOCAL_SMS_APIKEY("TXTLOCAL_SMS_APIKEY"),

    TXTLOCAL_SMS_TEST("TXTLOCAL_SMS_TEST"),

    // SEAFILE
    SEAFILE_URL("SEAFILE_URL"),

    SEAFILE_TOKEN("SEAFILE_TOKEN"),

    SEAFILE_PACKAGE("SEAFILE_PACKAGE"),

    SEAFILE_PACKAGE_SERVICE("SEAFILE_PACKAGE_SERVICE_"),

    SEAFILE_PACKAGE_SERVICE_NAME("SEAFILE_PACKAGE_SERVICE_NAME_"),

    IMPAGO_FILTRAR_FORMA_PAGO("IMPAGO_FILTRAR_FORMA_PAGO"),

    // SMS Xtratelecom
    XTRATELECOM_SMS_USER("XTRATELECOM_SMS_USER"),

    XTRATELECOM_SMS_PASSWD("XTRATELECOM_SMS_PASSWD"),

    XTRATELECOM_SMS_URL_ENVIO("XTRATELECOM_SMS_URL_ENVIO"),

    XTRATELECOM_SMS_URL_CONSULTA("XTRATELECOM_SMS_URL_CONSULTA"),

    XTRATELECOM_SMS_REMITENTE("XTRATELECOM_SMS_REMITENTE"),

    XTRATELECOM_SMS_MAIL("XTRATELECOM_SMS_MAIL"),

    // SMS Almansa
    ALMANSA_SMS_USER("ALMANSA_SMS_USER"),

    ALMANSA_SMS_PASSWD("ALMANSA_SMS_PASSWD"),

    ALMANSA_SMS_URL_ENVIO("ALMANSA_SMS_URL_ENVIO"),

    ALMANSA_SMS_URL_CONSULTA("ALMANSA_SMS_URL_CONSULTA"),

    ALMANSA_SMS_REMITENTE("ALMANSA_SMS_REMITENTE"),

    // SMS AireNetworks
    AIRENETWORKS_SMS_USER("AIRENETWORKS_SMS_USER"),

    AIRENETWORKS_SMS_PASSWD("AIRENETWORKS_SMS_PASSWD"),

    AIRENETWORKS_SMS_URL_ENVIO("AIRENETWORKS_SMS_URL_ENVIO"),

    AIRENETWORKS_SMS_URL_CONSULTA("AIRENETWORKS_SMS_URL_CONSULTA"),

    // SMS SmsUp
    SMSUP_SMS_APIKEY("SMSUP_SMS_APIKEY"),

    SMSUP_SMS_NOMBRE_PROVEEDOR("SMSUP_SMS_NOMBRE_PROVEEDOR"),

    SMSUP_SMS_URL_ENVIO("SMSUP_SMS_URL_ENVIO"),

    SMSUP_SMS_URL_CONSULTA("SMSUP_SMS_URL_CONSULTA"),

    // Permite establecer un valor mayor que 1
    CLIENTE_NUM_DIASVENC_LIBRE("CLIENTE_NUM_DIASVENC_LIBRE"),

    // Almacena el código asociado a la categoría de cliente residencial en granollers
    GRANOLLERS_COD_CATCLIENTE_RESIDENCIAL("GRANOLLERS_COD_CATCLIENTE_RESIDENCIAL"),

    GRANOLLERS_COD_CICLO_DEFAULT("GRANOLLERS_COD_CICLO_DEFAULT"),

    GRANOLLERS_COD_GRP_IMPRESION_DEFAULT("GRANOLLERS_COD_GRP_IMPRESION_DEFAULT"),

    GRANOLLERS_COD_CAT_IMPOSITIVA_DEFAULT("GRANOLLERS_COD_CAT_IMPOSITIVA_DEFAULT"),

    FIX_OBSERVACIONES_SEPA("FIX_OBSERVACIONES_SEPA"),

    ALARMA_AREA_CLIENTE_SUBJECT("ALARMA_AREA_CLIENTE_SUBJECT"),

    ALARMA_AREA_CLIENTE_BODY("ALARMA_AREA_CLIENTE_BODY"),

    ALARMA_AREA_CLIENTE_TEMPLATE("ALARMA_AREA_CLIENTE_TEMPLATE"),

    // Dirección de correo electrónico a la que se enviará todas las incidencias
    INCIDENCIA_ENVIO_MAIL_DEFECTO("INCIDENCIA_ENVIO_MAIL_DEFECTO"),

    GOSSERVICES_API("GOSSERVICES_API"),

    GOSSERVICES_TOKEN("GOSSERVICES_TOKEN"),

    AIRE_CAT_CLIENTE("AIRE_CAT_CLIENTE"),

    AIRE_MOVIL_WSDL("AIRE_MOVIL_WSDL"),

    AIRE_FIJO_TIPO_DOC("AIRE_FIJO_TIPO_DOC_"),

    AIRE_FIJO_PBX("AIRE_FIJO_PBX"),

    // codigo de ciclo para el alta del abonado
    AIRE_CICLO_ABONADO("AIRE_CICLO_ABONADO"),

    MIKROTIK_WL_COD_ARTICULO("MIKROTIK_WL_COD_ARTICULO"),

    MIKROTIK_WL_MOSTRAR_ACCESO("MIKROTIK_WL_MOSTRAR_ACCESO"),

    // indica que se trabaja con la MAC de un atributo concreto o varios o todos como usuario y pass nif del cliente. Wintnova
    MIKROTIK_WL_MAC("MIKROTIK_WL_MAC"),

    CONFIRMAR_VENTA_URL_LLEIDANET("CONFIRMAR_VENTA_URL_LLEIDANET"),

    CONFIRMAR_VENTA_TOKEN_LLEIDANET("CONFIRMAR_VENTA_TOKEN_LLEIDANET"),

    GS_GRANOLLERS_VENTAS_CONTRATO("GS_GRANOLLERS_VENTAS_CONTRATO"),

    // CONFIRMAR_VENTA_CONTRATO_LLEIDANET("CONFIRMAR_VENTA_CONTRATO_LLEIDANET"),

    // permite dar de alta suspensiones seleccionando meses
    SUSPENSIONES_POR_MESES("SUSPENSIONES_POR_MESES"),

    // indica el nombre del perfil de conexión
    NOMBRE_PERFIL("NOMBRE_PERFIL"),

    SMS_BUSCADOR_ADD_ABONADO("SMS_BUSCADOR_ADD_ABONADO"),

    CARTERA_CONCEPTO_DEVOLUCION("CARTERA_CONCEPTO_DEVOLUCION"),

    CARTERA_CONCEPTO_DESC_DEVOLUCION("CARTERA_CONCEPTO_DESC_DEVOLUCION"),

    DIRECTORIO_CARGA_CDR("DIRECTORIO_CARGA_CDR"),

    JAR_FILE_CARGA_CDR("JAR_FILE_CARGA_CDR"),

    ALMANSA_REST_SERVICE_TELEFONIA("ALMANSA_REST_SERVICE_TELEFONIA"),

    // habilita la carga de datos en servicios del cliente
    INTEGRACION_CALIX("INTEGRACION_CALIX"),

    INTEGRACION_PROVISION_ARTICULOS("INTEGRACION_PROVISION_ARTICULOS"),

    GS_KWS_URL("GS_KWS_URL"),

    GS_KWS_GEN_USER_PASS("GS_KWS_GEN_USER_PASS"),

    BUSINESS_GOOGLE_MAPS_KEY("BUSINESS_GOOGLE_MAPS_KEY"),

    CHECK_POINT_MAIL("CHECK_POINT_MAIL"),

    M340_NOMBRE_DECLARANTE("M340_NOMBRE_DECLARANTE"),

    M340_NIF_DECLARANTE("M340_NIF_DECLARANTE"),

    SII_URL_CERT("SII_URL_CERT"),

    // SII_PASS_CERT("SII_PASS_CERT"),

    SII_PATH("SII_PATH"),

    /**
     * End point que se usará para realizar las facturas.
     * 
     * Los valores posibles corresponde a los valores del enumerado es.gossan.it.aeat.sii.AEATServiceBuilder.EndPoint: [PRODUCT, TEST}
     * 
     * Valor por defecto PRODUCT
     */
    SII_END_POINT("SII_END_POINT"),

    M340_PERSONA_CONTACTO("M340_PERSONA_CONTACTO"),

    M340_TELEFONO_CONTACTO("M340_TELEFONO_CONTACTO"),

    M340_CODIGO_AUTO_LIQUIDACION("M340_CODIGO_AUTO_LIQUIDACION"),

    M340_PATH_FILES("M340_PATH_FILES"),

    KRILL_EXTERNAL_URL("KRILL_EXTERNAL_URL"),

    KRILL_URL("KRILL_URL"),

    KRILL_USER("KRILL_USER"),

    KRILL_PASS("KRILL_PASS"),

    KRILL_PROFILE("KRILL_PROFILE"),

    KRILL_DEBUG("KRILL_DEBUG"),

    PASO_COBRO_AL_FACTURAR("PASO_COBRO_AL_FACTURAR"),

    PASO_COBRO_MODIFICA_TIPDOCUM("PASO_COBRO_MODIFICA_TIPDOCUM"),

    LEGACY_LLAMADAS("LEGACY_LLAMADAS"),

    TVPLUS_URL("TVPLUS_URL"),

    TVPLUS_USR("TVPLUS_USR"),

    TVPLUS_PWD("TVPLUS_PWD"),

    TVPLUS_PKGS("TVPLUS_PKGS"),

    TVPLUSEXTRA_USR("TVPLUSEXTRA_USR"),

    TVPLUSEXTRA_PWD("TVPLUSEXTRA_PWD"),

    BE_PWD("BE_PWD"),

    BE_URL("BE_URL"),

    BE_USR("BE_USR"),

    ACTIVAR_SINC_MANUAL("ACTIVAR_SINC_MANUAL"),

    INFORME_JUSTIFICANTE_PAGO("INFORME_JUSTIFICANTE_PAGO"),

    DEVOLUCION_FI_CONCEPTO("DEVOLUCION_FI_CONCEPTO"),

    DEVOLUCION_FI_CONCEPTO_DESC("DEVOLUCION_FI_CONCEPTO_DESC"),

    DEVOLUCION_FI_IMPORTE("DEVOLUCION_FI_IMPORTE"),

    DEVOLUCION_FI_FPAGO("DEVOLUCION_FI_FPAGO"),

    LEGACY_SEPA_N19("LEGACY_SEPA_N19"),

    ALEA_ONT_EXT("ALEA_ONT_EXT"),

    RA_CHECK_INGORE_CARRIRES("RA_CHECK_INGORE_CARRIRES"),

    RA_CHECK_CORRECTION_DATE("RA_CHECK_CORRECTION_DATE"),

    RA_CHECK_INGORE_CARRIRES_WKENDS("RA_CHECK_INGORE_CARRIRES_WKENDS"),

    RA_CHECK_RATIO_MIN("RA_CHECK_RATIO_MIN"),

    RA_CHECK_IGNORE_ALL("RA_CHECK_IGNORE_ALL"),

    RA_CHECK_MIN_NUM_LLAMADA_PERIODO("RA_CHECK_MIN_NUM_LLAMADA_PERIODO"),

    RA_CHECK_DIAS_MES_CURSO("RA_CHECK_DIAS_MES_CURSO"),

    // id Mas Movil, si existe está activo
    GS_MM_RESELLER_ID("GS_MM_RESELLER_ID"),

    GEN_USUARIO_AREA_CLIENTE("GEN_USUARIO_AREA_CLIENTE"),

    FIRMAR_CONTRATO("FIRMAR_CONTRATO"),

    FIRMAR_CONTRATO_WACOM("FIRMAR_CONTRATO_WACOM"),

    FIRMAR_CONTRATO_ENVIAR_POR_MAIL_POR_DEFECTO("FIRMAR_CONTRATO_ENVIAR_POR_MAIL_POR_DEFECTO"),

    FIRMAR_CONTRATO_ALMACENAR_POR_DEFECTO("FIRMAR_CONTRATO_ALMACENAR_POR_DEFECTO"),

    // Tipo de documento que se establecerá en la gestión documental
    FIRMAR_CONTRATO_ALMACENAR_TIPO_DOCUMENTO("FIRMAR_CONTRATO_ALMACENAR_TIPO_DOCUMENTO"),

    FIRMAR_CONTRATO_CERTIFICADO_PATH("FIRMAR_CONTRATO_CERTIFICADO_PATH"),

    FIRMAR_CONTRATO_CERTIFICADO_PASS("FIRMAR_CONTRATO_CERTIFICADO_PASS"),

    FIRMAR_CONTRATO_SELECCIONAR_ABONADOS("FIRMAR_CONTRATO_SELECCIONAR_ABONADOS"),

    LEGACY_ABONADO_VALIDAR_TXT_TERMINAL("LEGACY_ABONADO_VALIDAR_TXT_TERMINAL"),

    /**
     * Url de conexión a la V1 del API de Paymefy
     * 
     * @deprecated Cuando Parlem deje de usar la versión legacy de Paymefy se puede eliminar
     */
    @Deprecated
    PAYMEFY_V1_URL("PAYMEFY_V1_URL"),

    /**
     * @deprecated Cuando Parlem deje de usar la versión legacy de Paymefy se puede eliminar
     */
    @Deprecated
    // Si existe en el proceso de devolución informa a paymefy de la devolución y en los pagos manuales modifica el estado de la devolución
    PAYMEFY_GOSBILLING("PAYMEFY_GOSBILLING"),

    /**
     * @deprecated Cuando Parlem deje de usar la versión legacy de Paymefy se puede eliminar
     */
    @Deprecated
    // El valor indicado en el parámetro corresponderá al CUSTOMER_ID
    PAYMEFY("PAYMEFY"),

    FACTURA_INMEDIATA_PERMITIR_CREAR_FACTURAS_NEGATIVAS("FACTURA_INMEDIATA_PERMITIR_CREAR_FACTURAS_NEGATIVAS"),

    FACTURA_INMEDIATA_FORMA_PAGO_DEFECTO("FACTURA_INMEDIATA_FORMA_PAGO_DEFECTO"),

    GOSSAN_MQ_URL("GOSSAN_MQ_URL"),

    GOSSAN_MQ_USERNAME("GOSSAN_MQ_USERNAME"),

    GOSSAN_MQ_PASSWD("GOSSAN_MQ_PASSWD"),

    /**
     * @deprecated Cuando Parlem deje de usar la versión legacy de Paymefy se puede eliminar
     */
    @Deprecated
    PARLEM_NUM_FACTINTERNO_NOTIFICACION_PAYMEFY("PARLEM_NUM_FACTINTERNO_NOTIFICACION_PAYMEFY"),

    INTRANET_URL("INTRANET_URL"),

    INTRANET_TOKEN("INTRANET_TOKEN"),

    INTRANET_DATASOURCE("INTRANET_DATASOURCE"),

    LLEIDA_NET_URL("LLEIDA_NET_URL"),

    LLEIDA_NET_USER("LLEIDA_NET_USER"),

    LLEIDA_NET_PASSWORD("LLEIDA_NET_PASSWORD"),

    BI_FACTURA_CLIENTE_DIAS_PREVIOS_FIN_CICLO_SE_PERMITE_FACTURARLO("BI_FACTURA_CLIENTE_DIAS_PREVIOS_FIN_CICLO_SE_PERMITE_FACTURARLO"),

    NUMERO_DIAS_LIMITE_MOSTRAR_PERIODOS_COMBO("NUMERO_DIAS_LIMITE_MOSTRAR_PERIODOS_COMBO"),

    MASMOVIL_URL("MASMOVIL_URL"),

    MASMOVIL_USR("MASMOVIL_USR"),

    MASMOVIL_PWD("MASMOVIL_PWD"),

    MASMOVIL_DOMAIN("MASMOVIL_DOMAIN"),

    MASMOVIL_EXTERNAL_CLIENT_URL("MASMOVIL_EXTERNAL_CLIENT_URL"),

    MASMOVIL_EXTERNAL_CLIENT_USR("MASMOVIL_EXTERNAL_CLIENT_USR"),

    MASMOVIL_EXTERNAL_CLIENT_PWD("MASMOVIL_EXTERNAL_CLIENT_PWD"),

    MASMOVIL_EXTERNAL_CLIENT_BRAND_ID("MASMOVIL_EXTERNAL_CLIENT_BRAND_ID"),

    /**
     * Fichero PFX/P12
     */
    MASMOVIL_EXTERNAL_CLIENT_CERTIFICATE_PKCS12_PATHNAME("MASMOVIL_EXTERNAL_CLIENT_CERTIFICATE_PKCS12_PATHNAME"),

    MASMOVIL_EXTERNAL_CLIENT_CERTIFICATE_PKCS12_PWD("MASMOVIL_EXTERNAL_CLIENT_CERTIFICATE_PKCS12_PWD"),

    /**
     * Fichero CRT
     */
    MASMOVIL_EXTERNAL_CLIENT_CERTIFICATE_CA_PATHNAME("MASMOVIL_EXTERNAL_CLIENT_CERTIFICATE_CA_PATHNAME"),

    GOLIX_URL("GOLIX_URL"),

    GOLIX_USERNAME("GOLIX_USERNAME"),

    GOLIX_PASSWD("GOLIX_PASSWD"),

    GOLIX_PERFIL("GOLIX_PERFIL"),

    ABONADO_COMERCIAL_OBLIGATORIO("ABONADO_COMERCIAL_OBLIGATORIO"),

    COD_CONCEPTO_ATENEA_CAMBIO_SIM("COD_CONCEPTO_ATENEA_CAMBIO_SIM"),

    // Si no se estable este parámetro se considera que la funcionalidad no está habilitada
    // Se permite más de un correo separado por coma (,) o punto y coma (;)
    NOTIFICACION_PAGO_MAILS("NOTIFICACION_PAGO_MAILS"),

    NOTIFICACION_PAGO_ASUNTO("NOTIFICACION_PAGO_ASUNTO"),

    NOTIFICACION_PAGO_URL_CLIENTE_GOSSAN("NOTIFICACION_PAGO_URL_CLIENTE_GOSSAN"),

    // Se permitie más de un código de trabajo separado por coma (,) o punto y coma (;)
    NOTIFICACION_PAGO_COD_TRABAJOS_INCIDENCIA_NOTIFICAR("NOTIFICACION_PAGO_COD_TRABAJOS_INCIDENCIA_NOTIFICAR"),

    // Se permitie más de un código de trabajo separado por coma (,) o punto y coma (;)
    PAGO_DEUDA_CERRAR_INCIDENCIA_EN_COD_TRABAJOS("PAGO_DEUDA_CERRAR_INCIDENCIA_EN_COD_TRABAJOS"),

    ATENEA_AUTH_URL("ATENEA_AUTH_URL"),

    ATENEA_AUTH_USR("ATENEA_AUTH_USR"),

    ATENEA_AUTH_PWD("ATENEA_AUTH_PWD"),

    ATENEA_AUTH_CLI("ATENEA_AUTH_CLI"),

    ATENEA_AUTH_SCOPE("ATENEA_AUTH_SCOPE"),

    ATENEA_SRV_URL("ATENEA_SRV_URL"),

    ATENEA_AUTH_CLI_SECRET("ATENEA_AUTH_CLI_SECRET"),

    PTV_URL("PTV_URL"),

    PTV_HTTP_USR("PTV_HTTP_USR"),

    PTV_HTTP_PWD("PTV_HTTP_PWD"),

    PTV_USR("PTV_USR"),

    PTV_PWD("PTV_PWD"),

    PTV_TOKEN("PTV_TOKEN"),

    PTV_CONTRATO("PTV_CONTRATO"),

    PTV_REST_MOVIL_URL("PTV_REST_MOVIL_URL"),

    PTV_REST_MOVIL_USR("PTV_REST_MOVIL_USR"),

    PTV_REST_MOVIL_PWD("PTV_REST_MOVIL_PWD"),

    PTV_REST_MOVIL_TOKEN("PTV_REST_MOVIL_TOKEN"),

    PTV_REST_MOVIL_CONTRATO_PROVISIONAL("PTV_REST_MOVIL_CONTRATO_PROVISIONAL"),

    PTV_REST_MOVIL_CONTRATO_OFICIAL("PTV_REST_MOVIL_CONTRATO_OFICIAL"),

    PTV_FTTH_URL("PTV_FTTH_URL"),

    PTV_FTTH_USR("PTV_FTTH_USR"),

    PTV_FTTH_PWD("PTV_FTTH_PWD"),

    PTV_FTTH_TOKEN("PTV_FTTH_TOKEN"),

    ACTIVE_LUCENE_SEARCH_INCIDENCE("ACTIVE_LUCENE_SEARCH_INCIDENCE"),

    LUCENE_INCIDENCIA_URL("LUCENE_INCIDENCIA_URL"),

    ATRIBUTOS_ATENEA("ATRIBUTOS_ATENEA"),

    CC_CLIENTE_SECUENCE("CC_CLIENTE_SECUENCE"),

    DISABLE_OPLOG("DISABLE_OPLOG"),

    SERVICIOS_CLIENTES_NO_CARGAR_HIJOS("SERVICIOS_CLIENTES_NO_CARGAR_HIJOS"),

    CO_GENDEBITO_NO_UE_ACCOUNT("CO_GENDEBITO_NO_UE_ACCOUNT"),

    CREATE_MESSAGE_PASO_A_COBROS_ALL_TIPO_DOCUMENTO("CREATE_MESSAGE_PASO_A_COBROS_ALL_TIPO_DOCUMENTO"),

    CREATE_MESSAGE_PAGO_ALL_CODIGO_PROCESO_PAGO("CREATE_MESSAGE_PAGO_ALL_CODIGO_PROCESO_PAGO"),

    CAMBIO_ABONADO_CLIENTE_EN_MIGRA_ATENEA_MAIL("CAMBIO_ABONADO_CLIENTE_EN_MIGRA_ATENEA_MAIL"),

    CAMBIO_ABONADO_CLIENTE_EN_MIGRA_ATENEA_SUBJECT("CAMBIO_ABONADO_CLIENTE_EN_MIGRA_ATENEA_SUBJECT"),

    CAMBIO_ABONADO_CLIENTE_EN_MIGRA_ATENEA_MESSAGE("CAMBIO_ABONADO_CLIENTE_EN_MIGRA_ATENEA_MESSAGE"),

    FUNC_ACTIVE_ATENEA_CHANGE("FUNC_ACTIVE_ATENEA_CHANGE"),

    BAJA_ABONADO_CON_HIJOS("BAJA_ABONADO_CON_HIJOS"),

    NOTIFICACION_TIMEOUT_ATENEA_MAIL("NOTIFICACION_TIMEOUT_ATENEA_MAIL"),

    NOTIFICACION_TIMEOUT_ATENEA_SUBJECT("NOTIFICACION_TIMEOUT_ATENEA_SUBJECT"),

    // Ejemplo de posible valor: 2|Cuenta 2:3|Cuenta 3:...:N|Cuenta N
    LANZADOR_FACTURA_CLIENTE_CUENTAS_FACTURABLES("LANZADOR_FACTURA_CLIENTE_CUENTAS_FACTURABLES"),

    DISABLE_SYNC_REPORTS("DISABLE_SYNC_REPORTS"),

    MAX_SUBSCRIBER_4_CUSTOMER("MAX_SUBSCRIBER_4_CUSTOMER"),

    LIMITADOR_DIAS_ALTA_ABONADO("LIMITADOR_DIAS_ALTA_ABONADO"),

    LIMITADOR_DIAS_BAJA_ABONADO("LIMITADOR_DIAS_BAJA_ABONADO"),

    LIMITADOR_DIAS_FAC_INMEDIATA("LIMITADOR_DIAS_FAC_INMEDIATA"),

    LIMITADOR_DIAS_HAB_ABONADO("LIMITADOR_DIAS_HAB_ABONADO"),

    ACTIVAR_LOGICA_AB_FACTURADOS("ACTIVAR_LOGICA_AB_FACTURADOS"),

    LOGICA_AB_FACTURADOS_FECHA("LOGICA_AB_FACTURADOS_FECHA"),

    /**
     * Código de la serie de factura que están afectadas por una subvención que les paga el importe neto de la factura.
     */
    SUBVENCION_COD_SERIE("SUBVENCION_COD_SERIE"),

    /*
     * Indica el método de pago que se le establecerá al pago del importe neto cuando se realice el pago del mismo en el paso a cobros
     */
    SUBVENCION_METODO_PAGO_PASO_COBRO_PAGO("SUBVENCION_METODO_PAGO_PASO_COBRO_PAGO"),

    /*
     * Cuando existe no se muestra la opcion de imprimir recibos desde facturas de cliente
     */
    NO_MOSTRAR_IMPRIMIR_RECIBOS("NO_MOSTRAR_IMPRIMIR_RECIBOS"),

    /*
     * Número que establece el límite en el resultado de búsqueda de Gossearch
     */
    GOSSEARCH_LIMITE_RESULTADOS("GOSSEARCH_LIMITE_RESULTADOS"),

    /*
     * Carga un JS externo en todas las páginas en las que se cargue la cabecera
     */
    HEADER_EXTERNAL_SCRIPT("HEADER_EXTERNAL_SCRIPT"),

    /*
     * Muestra el listado de incidencias en el Home. Si no está definidio se mostrará para mantener el funcionamiento actual
     */
    HOME_INCIDENCIAS_MOSTRAR("HOME_INCIDENCIAS_MOSTRAR"),

    /*
     * Muestra información sobre el estado del disco en la información del sistema en el Home. Si no está definidio se mostrará para mantener el
     * funcionamiento actual
     */
    HOME_INFORMACION_SISTEMA_INFO_DISCO_MOSTRAR("HOME_INFORMACION_SISTEMA_INFO_DISCO_MOSTRAR"),

    /*
     * Muestra información sobre el estado de los tables spaces en la información del sistema en el Home. Si no está definidio se mostrará para
     * mantener el funcionamiento actual
     */
    HOME_INFORMACION_SISTEMA_INFO_TABLE_SPACES_MOSTRAR("HOME_INFORMACION_SISTEMA_INFO_TABLE_SPACES_MOSTRAR"),

    /**
     * Al realizar un pago manual permite realizar un cargo adicional, permitiendo indicar un motivo.
     */
    PAGO_MANUAL_MOSTRAR_IMPORTE_COBRO_ADICIONAL("PAGO_MANUAL_MOSTRAR_IMPORTE_COBRO_ADICIONAL"),

    /**
     * Un valor del enumerado CodigoProcesoPagoEnum
     */
    BONO_SOCIAL_CODIGO_PROCESO_PAGO("BONO_SOCIAL_CODIGO_PROCESO_PAGO"),

    BONO_SOCIAL_IMPORTE("BONO_SOCIAL_IMPORTE"),

    /**
     * Parámetro TIPO 2 con TOKEN coma (,)
     * 
     * Array de valores para TIP_DOCUM a los cuales se les permitirá aplicar el bono social.
     * 
     * Por defecto tipo 5, facturas cíclicas.
     */
    BONO_SOCIAL_TIPOS_DOCUMENTOS_PERMITIDOS("BONO_SOCIAL_TIPOS_DOCUMENTOS_PERMITIDOS"),

    REPEAT_PASSWORD_WEB_VISIBLE("REPEAT_PASSWORD_WEB_VISIBLE"),

    /**
     * Establece si se mostrará en el formulario de creación y modificación de paquetes el control para establecer la tasa de autodeclaración. Este
     * parámetro se creó para habilitar está funcionalidad en Granollers
     */
    CREAR_MODIFICAR_PAQUETE_TASA_AUTODECLARACION_VISIBLE("CREAR_MODIFICAR_PAQUETE_TASA_AUTODECLARACION_VISIBLE"),

    /**
     * Establece el valor por defecto de la consulta a ejecutar para calcular el coste de un paquete asigando a un abonado. Los valores posibles
     * corresponde al de enumerado CosteTotalPaqueteContratadoConsultaEnum, actual=1, ultimoCodSec=2
     */
    COSTE_TOTAL_PAQUETE_CONTRATADO_CONSULTA("COSTE_TOTAL_PAQUETE_CONTRATADO_CONSULTA"),

    B2BROUTER_BASE_PATH("B2BROUTER_BASE_PATH"),

    B2BROUTER_API_KEY("B2BROUTER_API_KEY"),

    B2BROUTER_PROJECT("B2BROUTER_PROJECT"),

    B2BROUTER_TRANSPORT_TYPE_CODE("B2BROUTER_TRANSPORT_TYPE_CODE"),

    B2BROUTER_DOCUMENT_TYPE_CODE("B2BROUTER_DOCUMENT_TYPE_CODE"),

    /**
     * Después de hacer el envío de la factura a B2Brouter da por pagada la deuda
     */
    B2BROUTER_PAY_DEUDA("B2BROUTER_PAY_DEUDA"),

    /**
     * Delay entre cada envío de factura, por defecto 100ms
     */
    B2BROUTER_DELAY("B2BROUTER_DELAY"),

    /**
     * Estable si después de importar las facturas se tiene que realizar el envío
     */
    B2BROUTER_SEND_AFTER_IMPORT("B2BROUTER_SEND_AFTER_IMPORT"),

    /**
     * Ruta del jar que contiene las funcionalidades externas
     */
    EXTERNAL_FUNCTIONS_PATH_JAR_FILE("EXTERNAL_FUNCTIONS_PATH_JAR_FILE"),

    /**
     * Clase external para generar el recibo
     */
    EXTERNAL_FUNCTIONS_CLASS_RECIBO("EXTERNAL_FUNCTIONS_CLASS_RECIBO"),

    /**
     * Listado de códigos de series de facturación separados por el carácter indicado en la columna TOKEN y TIPO=2 que no generarán incidencia al
     * procesar las devoluciones
     */
    GESTIONDEUDA_INCIDENCIA_SERIES_FACTURACION_LISTA_NEGRA("GESTIONDEUDA_INCIDENCIA_SERIES_FACTURACION_LISTA_NEGRA"),

    /**
     * Listado de códigos de series de facturación separados por el carácter indicado en la columna TOKEN y TIPO=2 que no generarán incidencia al
     * procesar las devoluciones
     */
    GESTIONDEUDA_CARGO_DIRECTO_SERIES_FACTURACION_LISTA_NEGRA("GESTIONDEUDA_CARGO_DIRECTO_SERIES_FACTURACION_LISTA_NEGRA"),

    /**
     * Listado de códigos de series de facturación separados por el carácter indicado en la columna TOKEN y TIPO=2 que no generarán cargo extra al
     * procesar las devoluciones
     */
    GESTIONDEUDA_CARGO_EXTRA_SERIES_FACTURACION_LISTA_NEGRA("GESTIONDEUDA_CARGO_EXTRA_SERIES_FACTURACION_LISTA_NEGRA"),

    /**
     * Listado de códigos de series de facturación separados por el carácter indicado en la columna TOKEN y TIPO=2 que no generarán factura inmediata
     * al procesar las devoluciones
     */
    GESTIONDEUDA_FACTURA_INMEDIATA_SERIES_FACTURACION_LISTA_NEGRA("GESTIONDEUDA_FACTURA_INMEDIATA_SERIES_FACTURACION_LISTA_NEGRA"),

    /**
     * Listado de códigos de series de facturación separados por el carácter indicado en la columna TOKEN y TIPO=2 que no notificará a Paymefy al
     * procesar las devoluciones
     * 
     * @deprecated Cuando Parlem deje de usar la versión legacy de Paymefy se puede eliminar
     */
    @Deprecated
    GESTIONDEUDA_PAYMEFY_SERIES_FACTURACION_LISTA_NEGRA("GESTIONDEUDA_PAYMEFY_SERIES_FACTURACION_LISTA_NEGRA"),

    /**
     * Listado de códigos de series de facturación separados por el carácter indicado en la columna TOKEN y TIPO=2 que no generarán mensaje para MQ al
     * procesar las devoluciones
     */
    GESTIONDEUDA_MQ_SERIES_FACTURACION_LISTA_NEGRA("GESTIONDEUDA_MQ_SERIES_FACTURACION_LISTA_NEGRA"),

    /**
     * Listado de códigos de series de facturación separados por el carácter indicado en la columna TOKEN y TIPO=2 que no notificá a Paymefy el pago
     * de la deuda
     * 
     * @deprecated Cuando Parlem deje de usar la versión legacy de Paymefy se puede eliminar
     */
    @Deprecated
    PAGO_MANUAL_NOTIFICAR_PAYMEFY_SERIES_FACTURACION_LISTA_NEGRA("PAGO_MANUAL_NOTIFICAR_PAYMEFY_SERIES_FACTURACION_LISTA_NEGRA"),

    /**
     * <p>
     * Establece que solo se mostrará en rojo la cabecera de los abonados con fecha de baja cuando la baja sea efectiva, es decir, la fecha del
     * sistema sea mayor o igual a la fecha de baja.
     * </p>
     * <p>
     * Los posible valores son:
     * <ul>
     * <li>0: La cabecera se muestra en rojo si el abonado tiene fecha de baja.</li>
     * <li>1: La cabecera se muestra en rojo solo si la baja es efectiva.</li>
     * </ul>
     * </p>
     */
    SERVICIOS_CLIENTES_CABECERA_ABONADO_ROJO_SOLO_BAJA_EFECTIVA("SERVICIOS_CLIENTES_CABECERA_ABONADO_ROJO_SOLO_BAJA_EFECTIVA"),

    /**
     * Parámetro TIPO 2 con TOKEN coma (,)
     * 
     * Array de valores de COD_PRODUCTO que indican que TXT_TERMINAL debe autocompletarse si está vacío.
     * 
     * Para el caso de OnlyCable, por ejemplo se autocompleta en casos 2 y 3.
     */
    TXT_TERMINAL_AUTOCOMPLETABLE_POR_COD_PRODUCTO("TXT_TERMINAL_AUTOCOMPLETABLE_POR_COD_PRODUCTO"),

    ;

    private String key;

    private FinalParamGSEnum(String name) {
        key = name;
    }

    public String getKey() {
        return key;
    }

}
