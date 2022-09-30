package es.gossan.core.jsf.utils;

/**
 * Contiene el nombre de los atributos de la request
 * 
 * @author jmsanchezmartagon
 * 
 */
public enum AttributeEnum {
    /**
     * Contiene el nombre del usuario logado en el sistema.
     */
    USER_NAME,
    /**
     * contiene el logo a mostrar para el usuario.
     */
    USER_LOGO,
    /**
     * Referencia al identificador de usuario. Sera de tipo String.
     */
    ID_USER,
    /**
     * identifica al elemento seleccionado.
     */
    ELEMENT,
    /**
     * identifica al proveedor elemento seleccionado.
     */
    PROV_ELEMENT,

    /**
     * identificacion de almacen seleccionado
     */
    ALM_ELEMENT,
    /**
     * identifica el tipo de orden;
     */
    TIPO_ORDEN_ALMACEN,
    /**
     * Identificador de articulo
     */
    ID_ARTICULO,
    /**
     * identificador de almacen
     */
    ID_ALMACEN,
    /**
     * Almacena el tipo seleccionado
     */
    TIPO,
    /**
     * Codigo del cliente
     */
    COD_CLIENTE,
    /**
     * Codigo identificador del paquete felix
     */
    COD_PAQUETE,
    /**
     * Indica que se trata de una operación de alta
     */
    ALTA,
    /**
     * identificador a cargar en la pantalla
     */
    ID,
    /**
     * idnetificador de secuencia
     */
    COD_SEC,
    /**
     * codigo identificador de la factura.
     */
    NUM_FACT,
    /**
     * Codigo abonado
     */
    COD_ABONADO,
    /**
     * tipo de factura: simulada o real
     */
    TIPO_FACTURA,

    /**
     * tipo de factura: simulada o real
     */
    LECTURA,

    QUERY,
    /**
     * Caja
     */
    CAJA,

    /**
     * indica el wizar a cargar para la sección de marquetin
     */
    COD_OPERACION,
    /**
     * parametro para indicar que cargue el buscador sin mostrar el mini y sin realizar búsqueda.
     */
    EMPTY,

    /**
     * indica que tras la operación debe volver a la pantalla del buscador.
     */
    BACK_SEARCH,

    BACK_HOME,

    /**
     * indica que tras la operación debe volver a la pantalla del cliente.
     */
    BACK_CLIENTE,

    MODO_JERARQUIA,

    NAME,

    /**
     * indica el idioma precargado en la aplicaicón
     */
    LANG,

    /**
     * nombre de la variable que almacena en el contexto de la aplicación el String para el grupo de impresion.
     */
    GRUPO_IMPRESION_TAG,

    /**
     * nombre de la variable que almacena en el contexto de la aplicación el String para el grupo de impresion.
     */
    NUM_DIAS_VENC_TAG,

    /**
     * informa que se ha producido un error en alea y evita la carga
     */
    ERROR_ALEA,

    KEY,

    /**
     * Indicador para el buscador de plantes tarifarios para no mostrar los carrier.
     */
    CARRIER,

    PARTE_TRABAJO,

    COD_ASISTENTE,

    /**
     * En la edición de abonado se utiliza para saber donde hay que redirigir después de guardar
     */
    GO,

    COD_PROVISION,

    TELEFONO,

    NOMBRE_PERFIL,

    SN,

    ICCID,

    TECH,

    COD_DIRECCION,

    // nombre del informe
    INFORME,

    // Mostrar avisos genericos.
    ERROR_MSG,

    COD_DOMINIO,

    COD_LOCALIDAD,

    SUCCESS,

    COD_INTROCARTERA,

    NUM_FACTINTERNO,

    HEADER_EXTERNAL_SCRIPT,

    ART,

    ;
}
