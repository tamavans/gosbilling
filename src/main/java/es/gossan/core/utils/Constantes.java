package es.gossan.core.utils;

public final class Constantes {

    private Constantes() {

    }

    public static final String GOSSAN = "Gossan";

    public static final int ACTIVE = 1;
    public static final int INACTIVE = 0;

    public static final long SUSPENSION_ABONADO = -999l;

    public static final long SERVICIO_BONIFICACION_ONLY = 31l;

    public static final long ATRIBUTO_HARD_LINKED = 8000000l;
    public static final long ATRIBUTO_CLIENTE_POTENCIAL = 8000001l;
    public static final long ATRIBUTO_FEC_FIRMA_CONTRATO = 8000002l;
    public static final long ATRIBUTO_LUGAR_FIRMA_CONTRATO = 8000003l;
    public static final long ATRIBUTO_COMERCIAL_CLIENTE = 8000004l;
    public static final long ATRIBUTO_LOCALE_CLIENTE = 8000005l;
    public static final long ATRIBUTO_SAGE_CODCLIENTE = 8000006l;
    public static final long ATRIBUTO_SAGE_NCONTRATO = 8000007l;

    public static final long ATRIBUTO_TV_PLUS_ID = 8000010l;

    public static final long ATRIBUTO_CODIGO_OFICINA_CONTABLE = 9000000l;
    public static final long ATRIBUTO_CODIGO_ORGANO_GESTOR = 9000001l;
    public static final long ATRIBUTO_CODIGO_UNIDAD_TRAMITADORA = 9000002l;
    public static final long ATRIBUTO_NOMBRE_OFICINA_CONTABLE = 9000003l;
    public static final long ATRIBUTO_NOMBRE_ORGANO_GESTOR = 9000004l;
    public static final long ATRIBUTO_NOMBRE_UNIDAD_TRAMITADORA = 9000005l;

    public static final long ATRIBUTO_MASMOVIL_PASSWD = 9000200l;

    public static final long ATRIBUTO_AIRE_TITULAR = 9000300l;
    public static final long ATRIBUTO_AIRE_DNI = 9000301l;
    public static final long ATRIBUTO_AIRE_DIRECCION = 9000302l;

    public static final long ATRIBUTO_INTEGRACION_MITROKIT_USU = 9000100l;
    public static final long ATRIBUTO_INTEGRACION_MITROKIT_CONN = 9000101l;
    public static final long ATRIBUTO_INTEGRACION_MAS_MOVIL_PASS = 9000200l;
    public static final long ATRIBUTO_MASMOVIL_CONTRATO_PORTABILIDAD = 9000201l;
    public static final long ATRIBUTO_MASMOVIL_PORTABILIDAD_EN_CURSO = 9000202l;

    public static final long ATRIBUTO_INTEGRACION_RADIUS_USER = 9000400l;
    public static final long ATRIBUTO_INTEGRACION_RADIUS_PASS = 9000401l;

    public static final long ATRIBUTO_INTEGRACION_ZAPI_CUSTOMER_ID = 9000220l;
    public static final long ATRIBUTO_INTEGRACION_ZAPI_USER = 9000221l;
    public static final long ATRIBUTO_INTEGRACION_ZAPI_PASSWD = 9000222l;
    public static final long ATRIBUTO_INTEGRACION_ZAPI_SET_TOP_BOX = 9000223l;

    public static final long ATRIBUTO_MOVIL_ICCID = 9000203l;
    public static final long ATRIBUTO_MOVIL_ICCID_DONANTE = 9000204l;
    public static final long ATRIBUTO_MOVIL_PREPAGO = 9000205l;
    public static final long ATRIBUTO_MOVIL_OPERADOR_DONANTE = 9000206l;
    public static final long ATRIBUTO_MOVIL_FEC_PORTABILIDAD = 9000207l;
    public static final long ATRIBUTO_MOVIL_OTRO_TITULAR = 9000208l;
    public static final long ATRIBUTO_MOVIL_TITULAR_NOMBRE = 9000209l;
    public static final long ATRIBUTO_MOVIL_TITULAR_PRIMER_APELLIDO = 9000210l;
    public static final long ATRIBUTO_MOVIL_TITULAR_SEGUNDO_APELLIDO = 9000211l;
    public static final long ATRIBUTO_MOVIL_TITULAR_NACIONALIDAD = 9000215l;
    public static final long ATRIBUTO_MOVIL_TITULAR_FISCAL_TIPO = 9000212l;
    public static final long ATRIBUTO_MOVIL_TITULAR_FISCAL_ID = 9000213l;
    public static final long ATRIBUTO_MOVIL_ESTADO_PROCESO = 9000214l;
    public static final long ATRIBUTO_MOVIL_ORDEN_ID = 9000219l;

    public static final long ATRIBUTO_MOVIL_TITULAR_TIPO_CLIENTE = 9000226l;

    public static final long ATRIBUTO_MOVIL_RESTRICTIONS_OUTGOING_CALLS = 9000227l;
    public static final long ATRIBUTO_MOVIL_RESTRICTIONS_DATA = 9000228l;
    public static final long ATRIBUTO_MOVIL_RESTRICTIONS_INTERNATIONA_CALLS = 9000229l;
    public static final long ATRIBUTO_MOVIL_RESTRICTIONS_PREMIUM_INFORMATION_NUMBERS = 9000230l;
    public static final long ATRIBUTO_MOVIL_RESTRICTIONS_OUTGOING_SMS = 9000231l;
    public static final long ATRIBUTO_MOVIL_RESTRICTIONS_INCOMING_SMS = 9000232l;
    public static final long ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_INTERNATIONAL_FORDWARDING = 9000233l;
    public static final long ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_GLOBAL_ROAMING = 9000234l;
    public static final long ATRIBUTO_MOVIL_RESTRICTIONS_ZONES_ROAMING = 9000235l;
    public static final long ATRIBUTO_MOVIL_RESTRICTIONS_DATA_ROAMING = 9000236l;
    public static final long ATRIBUTO_MOVIL_RESTRICTIONS_VOICE_ROAMING = 9000243l;
    public static final long ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_PREMIUM_ENTERTAINMENT_NUMBERS = 9000244l;
    public static final long ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_PREMIUM_SMS = 9000245l;

    public static final long ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_PREMIUM_118AB = 9000266l;
    public static final long ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_PREMIUM_901_902 = 9000267l;
    public static final long ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_PREMIUM_905_907 = 9000268l;

    public static final long ATRIBUTO_MOVIL_LIMITS_SMS_BEHAVIOR = 9000237l;
    public static final long ATRIBUTO_MOVIL_LIMITS_BILLSHOCK_LIMIT = 9000238l;
    public static final long ATRIBUTO_MOVIL_LIMITS_CONSUMPTION_LIMIT = 9000239l;
    public static final long ATRIBUTO_MOVIL_LIMITS_SHARE_CONSUMPTION_LIMIT = 9000240l;

    public static final long ATRIBUTO_MOVIL_MAILBOX_LANG = 9000247l;
    public static final long ATRIBUTO_MOVIL_MAILBOX_TZ = 9000248l;

    public static final long ATRIBUTO_MOVIL_TIPO_NUMERACION = 9000241l;
    public static final long ATRIBUTO_MOVIL_TIPO_ALTA = 9000242l;
    public static final long ATRIBUTO_MOVIL_ORIGEN_ALTA = 9000246l;
    public static final long ATRIBUTO_MOVIL_MIGRATED_OFFER_ID = 9000259l;
    public static final long ATRIBUTO_MOVIL_MIGRATED_SERVICES_ID = 9000263l;
    public static final long ATRIBUTO_MOVIL_MIGRATED_FATHER_ID = 9000264l;

    public static final long ATRIBUTO_ABONADO_IUA = 9000269l;

    public static final String TIPO_ALTA_MOVIL_LINEA_NUEVA = "NUEVA";
    public static final String TIPO_ALTA_MOVIL_PORTABILIDAD = "PORTABILIDAD";
    public static final String NUMERACION_INICIO_ICCID_AVATEL = "893414";

    public static final long PRODUCTO_ATENEA_MOVIL = 200_000l;
    public static final long PRODUCTO_ATENEA_MOVIL_COMPARTIDO = 200_001l;
    public static final long PRODUCTO_ATENEA_MOVIL_BONUS = 200_002l;

    public static final long PAIS_ESP = 340l;
    public static final long PAIS_REINO_UNIDO = 440l;
    public static final long PAIS_SIN_INFORMAR = 9000000l;
    public static final long PROVINCIA_SIN_INFORMAR = 9000000l;
    public static final long LOCALIDAD_SIN_INFORMAR = 9000000l;

    public static final String ESTADO_PROCESO_FACTURACION = "ESTADO_PROCESO_FACTURACION";
    public static final String ESTADO_PROCESO_COBROS = "ESTADO_PROCESO_COBROS";

    public static final class AreaCliente {

        private AreaCliente() {

        }

        public static final String USUARIO_COD_CLIENTE = "0";
        public static final String USUARIO_DNI = "1";
    }

    public static final class Redondeo {

        private Redondeo() {

        }

        public static final int DOS_DECIMALES = 100;
        public static final int CUATRO_DECIMALES = 100;
    }

    public enum Prioridaes {

        ALTA(1l);

        private long id;

        private Prioridaes(long id) {
            this.id = id;
        }

        public long getId() {
            return id;
        }
    }

    public enum TrabajosImpagos {

        AVISO_IMPAGO(9000000l),

        AVISO_SUSPENSION(9000001l),

        SUSPENSION(9000002l),

        AVISO_CORTE(9000003l),

        CORTE(9000004l),

        PAGADO(9000005l);

        private long id;

        private TrabajosImpagos(long id) {
            this.id = id;
        }

        public long getId() {
            return id;
        }

    }

    public enum TiposImpagos {

        IMPAGO(9000000l),

        IMPAGO_RECUERRENTE(9000001l);

        private long id;

        private TiposImpagos(long id) {
            this.id = id;
        }

        public long getId() {
            return id;
        }

    }

    public static final class ContextObjectName {

        private ContextObjectName() {

        }

        public static final String MYBATIS_SSFACTORY = "sqlSessionFactory";
        public static final String TRANSACTION = "txm";

        public static final String CLIENTE_DAO = "indexClienteCCDAO";
        public static final String CLIENTE_BUSINESS = "clienteCCBusiness";
        public static final String ABONADO_BUSINESS = "abonadosCCBusiness";
        public static final String FACTURAS_BUSINESS = "facturaBIBusiness";
        public static final String CARTERA_BUSINESS = "carteraCOBusiness";
        public static final String COLLECTION_BUSINESS = "carteraCOBusiness";
        public static final String ALARMAS_BUSINESS = "alarmasRABusiness";

        public static final String SP_INCIDENCIAS_PASOS_BUSINESS = "incidenciasPasosSPBusiness";
        public static final String GS_PARAM_BUSINESS = "paramGSBusiness";
        public static final String GS_PARAM_DAO = "paramGSDAO";

        public static final String MAIL_BUSINESS = "mailBusiness";
        public static final String MAIL_ERROR_BUSINESS = "mailErrorBusiness";
        public static final String MAIL_CLIENTE_BUSINESS = "clienteMailBusiness";
        public static final String MAIL_ENVIO_FACTURA_BUSINESS = "envioFacturasMailBusiness";
        public static final String CONFIG_MAIL_BUSINESS = "configMailBusiness";

        public static final String SMS_FACADE = "smsFacade";

        public static final String CLEAR_PASS_BEAN = "clearPassBean";

        public static final String CLIENTE_ATRIBUTO_BUSINESS = "clienteAtributoCCBusiness";
        public static final String CLIENTE_BI_BUSINESS = "clientesBIBusiness";
        public static final String FACTURAS_CONCEPTOS_BUSINESS = "facturaConceptoBIBusiness";
        public static final String PROCESO_IMPRESION_PARAMETROS_BUSINESS = "procesoImpresionParametrosDefecto";

        public static final String LOCALE = "localeManager";
    }

    public final class ContextSHDObjectName {

        private ContextSHDObjectName() {

        }

        public static final String SHD_PARAMGS_BUSINESS = "SHDparamGSBusiness";
        public static final String SHD_SMSFACADE_BUSINESS = "SHDsmsFacade";
        public static final String SHD_ALARMASRA_BUSINESS = "SHDalarmasRABusiness";
        public static final String SHD_CLIENTEMAIL_BUSINESS = "SHDclienteMailBusiness";
        public static final String SHD_COMUNICACIONES_BUSINESS = "SHDcomunicacionesBusiness";
        public static final String SHD_GS_PARAM_BUSINESS = "SHDparamGSBusiness";
        public static final String SHD_INCIDENCIAS_BUSINESS = "SHDincidenciasPasosSPBusiness";
        public static final String SHD_FACTURAS_BUSINESS = "SHDfacturaBIBusiness";
        public static final String SHD_CLIENTE_BUSINESS = "SHDclienteCCBusiness";
        public static final String SHD_SMS_BUSINESS = "SHDsmsFacade";
        public static final String SHD_CARTERA_BUSINESS = "SHDcarteraCOBusiness";
        public static final String SHD_INTRO_CARTERA_BUSINESS = "SHDintroCarteraCOBusiness";
        public static final String SHD_MAIL_BUSINESS = "SHDclienteMailBusiness";
        public static final String SHD_NOTIFICACIONES_BUSINESS = "SHDnotificacionesSPBusiness";
        public static final String SHD_CLIENTE_ATRIBUTO_BUSINESS = "SHDclienteAtributoCCBusiness";

        public static final String SHD_SYSTEM_BEAN = "SDHSystemBean";
        public static final String SHD_INFORMES_BEAN = "SHDinformesREBusiness";
        public static final String SHD_REPORTING_BUSINESS = "SHDreportingBusiness";
        public static final String SHD_PERIODOS_BUSINESS = "SHDperiodosBIBusiness";
    }

    public static final String DEFAULT_LOCALE_LANG = "es";
    public static final String DEFAULT_LOCALE_COUNTRY = "ES";
    public static final String DEFAULT_LOCALE_LANG_CAT = "CAT";

    public final class RangoComisiones {

        private RangoComisiones() {

        }

        public static final int IMPORTE = 1;
        public static final int PORCENTAJE = 2;
    }

    public final class ProcesoVerificacion {

        private ProcesoVerificacion() {

        }

        public static final int LLAMADAS = 1;
        public static final int FATURACION = 2;
    }

    public static final class Values {

        private Values() {

        }

        public static final int ACTIVE = 1;
        public static final int INACTIVE = 0;
        public static final String[] CONFIRMACION_POSITIVA = new String[] { "SÍ", "SI", "S", "Y", "YES", "true" };
    }

    public static final class Atributos {

        private Atributos() {

        }

        public static final class Telefonia {

            private Telefonia() {

            }

            public static final long MOVIL_ICCID = 9000203l;
            public static final long MOVIL_ICCID_DONANTE = 9000204l;
            public static final long MOVIL_PREPAGO = 9000205l;
            public static final long MOVIL_OPERADOR_DONANTE = 9000206l;
            public static final long MOVIL_FEC_PORTABILIDAD = 9000207l;
            public static final long MOVIL_OTRO_TITULAR = 9000208l;
            public static final long MOVIL_TITULAR_NOMBRE = 9000209l;
            public static final long MOVIL_TITULAR_PRIMER_APELLIDO = 9000210l;
            public static final long MOVIL_TITULAR_SEGUNDO_APELLIDO = 9000211l;
            public static final long MOVIL_TITULAR_NACIONALIDAD = 9000215l;
            public static final long MOVIL_TITULAR_FISCAL_TIPO = 9000212l;
            public static final long MOVIL_TITULAR_FISCAL_ID = 9000213l;
            public static final long ESTADO_PROCESO = 9000214l;
            public static final long MOVIL_ORDEN_ID = 9000219l;
            public static final long MOVIL_PROVISIONABLE = 9000225l;
            public static final long MOVIL_TITULAR_TIPO_CLIENTE = 9000226l;
            public static final long MOVIL_TIPO_NUMERACION = 9000241l;
            public static final long MOVIL_TIPO_ALTA = 9000242l;
            public static final long MOVIL_ORIGEN_ALTA = 9000246l;

            public static final long MOVIL_RESTRICTIONS_OUTGOING_CALLS = 9000227l;
            public static final long MOVIL_RESTRICTIONS_DATA = 9000228l;
            public static final long MOVIL_RESTRICTIONS_INTERNATIONA_CALLS = 9000229l;
            public static final long MOVIL_RESTRICTIONS_PREMIUM_INFORMATION_NUMBERS = 9000230l;
            public static final long MOVIL_RESTRICTIONS_OUTGOING_PREMIUM_118AB = 9000266l;
            public static final long MOVIL_RESTRICTIONS_OUTGOING_PREMIUM_901_902 = 9000267l;
            public static final long MOVIL_RESTRICTIONS_OUTGOING_PREMIUM_905_907 = 9000268l;

            public static final long MOVIL_RESTRICTIONS_OUTGOING_SMS = 9000231l;
            public static final long MOVIL_RESTRICTIONS_INCOMING_SMS = 9000232l;
            public static final long MOVIL_RESTRICTIONS_DISABLE_INTERNATIONAL_FORDWARDING = 9000233l;
            public static final long MOVIL_RESTRICTIONS_DISABLE_GLOBAL_ROAMING = 9000234l;
            public static final long MOVIL_RESTRICTIONS_ZONES_ROAMING = 9000235l;
            public static final long MOVIL_RESTRICTIONS_DATA_ROAMING = 9000236l;
            public static final long MOVIL_RESTRICTIONS_VOICE_ROAMING = 9000243l;
            public static final long MOVIL_RESTRICTIONS_DISABLE_PREMIUM_ENTERTAINMENT_NUMBERS = 9000244l;
            public static final long MOVIL_RESTRICTIONS_DISABLE_PREMIUM_SMS = 9000245l;

            public static final long ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_PREMIUM_118AB = 9000266l;
            public static final long ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_PREMIUM_901_902 = 9000267l;
            public static final long ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_PREMIUM_905_907 = 9000268l;

            public static final long MOVIL_LIMITS_SMS_BEHAVIOR = 9000237l;
            public static final long MOVIL_LIMITS_BILLSHOCK_LIMIT = 9000238l;
            public static final long MOVIL_LIMITS_CONSUMPTION_LIMIT = 9000239l;
            public static final long MOVIL_LIMITS_SHARE_CONSUMPTION_LIMIT = 9000240l;

            public static final long MOVIL_MAILBOX_LANG = 9000247l;
            public static final long MOVIL_MAILBOX_TZ = 9000248l;
            public static final long MOVIL_MIGRATED_OFFER_ID = 9000259l;
            public static final long MOVIL_MIGRATED_SERVICES_ID = 9000263l;
            public static final long MOVIL_MIGRATED_FATHER_ID = 9000264l;

            public static final class Finetwork {

                private Finetwork() {

                }

                public static final long MOVIL_CUSTOMER_EXTERNAL_ID = 9000254l;
                public static final long MOVIL_TIENDA = 9000258l;
            }

            public static final class Ptv {

                private Ptv() {

                }

                public static final long MOVIL_CUSTOMER_EXTERNAL_ID = 9000253l;
                public static final long FIJO_CUSTOMER_EXTERNAL_ID = 9000251l;
                public static final long FIJO_CONTRATO_OFICIAL = 9000252l;
            }

            public static final class Opencable {

                private Opencable() {

                }

                public static final long MOVIL_CUSTOMER_EXTERNAL_ID = 9000255l;
            }

            public static final class Masmovil {

                private Masmovil() {

                }

                public static final long MOVIL_CUSTOMER_EXTERNAL_ID = 9000218l;
            }
        }
    }

    public static final class Mail {

        private Mail() {

        }

        public static final class Config {

            private Config() {

            }

            public static final String ASUNTO = "asunto";
            public static final String ASUNTO_DEFAULT = "Asunto por defecto Envio de factura";
            public static final String HOST = "host";
            public static final String PORT = "port";
            public static final String USER = "user";
            public static final String PASS = "pass";
            public static final String PROTOCOLO = "protocol";
            public static final String STMP = "stmp";
            public static final String DEFAULT_ENCODING = "defaultEncoding";
            public static final String TEMPLATE = "template";
            public static final String FROM_NAME = "fromName";
            public static final String FROM = "from";
            public static final String REPLY = "reply";
            public static final String REPLY_NAME = "replyName";

            public static final class Facturas {

                private Facturas() {

                }

                public static final String ORIGEN_PETICION = "origenPeticion";
            }
        }

        public static final class Body {

            private Body() {

            }

            public static final class Facturas {

                private Facturas() {

                }

                public static final String EMPRESA = "empresa"; // Parámetro de gs_param NOMBRE_EMPRESA
                public static final String MES_ANIO = "mesanio";
                public static final String MES_ANIO_TXT = "mesaniotxt";
                public static final String FACTURA = "factura";
                public static final String COD_CLIENTE = "codcliente";
                public static final String ADOBE_LOGO = "adobe_logo";
            }

            public static final class Incidencias {

                private Incidencias() {

                }

                public static final String INCIDENCIA = "incidencia";
                public static final String SOLO_INCIDENCIA = "solo_incidencia";
                public static final String CLIENTE = "cliente";
                public static final String SOLO_CLIENTE = "solo_cliente";
                public static final String NOMBRE_CLIENTE = "nombre_cliente";
                public static final String ABONADO = "abonado";
                public static final String DIRECCION = "direccion";
                public static final String ESTADO = "estado";
                public static final String TRABAJO = "trabajo";
                public static final String PRIORIDAD = "prioridad";
                public static final String RAZON = "razon";
                public static final String CITA = "cita";
                public static final String DESCRIPCION = "descripcion";
                public static final String SOLO_DESCRIPCION = "solo_descripcion";
                public static final String ACCION_CORRECTIVA = "accion_correctiva";
                public static final String SOLO_FECHA_INTRODUCCION = "solo_fecha_introduccion";
                public static final String SOLO_TXT_CATEGORIA_CLIENTE = "solo_txt_categoria_cliente";
                public static final String FACTURA = "factura";

                public static final class CartaImpago {

                    private CartaImpago() {

                    }

                    public static final String SUBJECT = "subject";
                    public static final String MES_ANIO = "mesanio";
                    public static final String FECHA_PAGO = "fechapago";
                    public static final String DEUDA_ACUMULADA = "ACUMDEUDA";
                    public static final String DEUDA_DEVUELTA = "DEUDADEV";
                    public static final String NOMBRE_CLIENTE = "name";
                }
            }

            public static final class Alarmas {

                private Alarmas() {

                }

                public static final String EMPRESA = "empresa"; // Parámetro de gs_param NOMBRE_EMPRESA
                public static final String BODY_MAIL = "body_mail";
                public static final String SUBJECT_MAIL = "subject_mail";
            }

            public static final class RecuperarPass {

                private RecuperarPass() {

                }

                public static final String COD_CLIENTE = "codcliente";
                public static final String PASSWD = "passwd";
                public static final String USER = "user";
                public static final String DATE = "date"; // Fecha actual
                public static final String COMPANY = "company"; // Parámetro de gs_param NOMBRE_EMPRESA
            }
        }
    }

    public static final class ClienteId {

        private ClienteId() {

        }

        public static final String GRANOLLERS = "Granollers";
        public static final String ESTABANELL = "estabanell";
        public static final String MONTILLA = "montilla";
        public static final String ONLY_CABLE = "OnlyCable";
        public static final String CARAVACA = "Caravaca";
        public static final String AVATEL_OMV = "avatel-omv";
    }

    // Existe una copia en common-gossan
    public static class ImpresionContratoTipo {

        private ImpresionContratoTipo() {

        }

        public static final int FORMULARIO_PDF = 1;
        public static final int INFORME = 2;
    }

    // Existe una copia en gosresources y common-gossan
    public static class ImpresionContratoParam {

        private ImpresionContratoParam() {

        }

        public static final String INFORME = "informe";
        public static final String COD_CLIENTE = "cod_cliente";
        public static final String FIRMA_IMG = "firma_img";
        public static final String FIRMA_TXT = "firma_txt";
        public static final String NAME = "name";
        public static final String USER = "user";
        public static final String ABID = "abId";
        public static final String ABSEQ = "abSeq";
        public static final String SEC = "Sec";
        public static final String COD = "Cod";
        public static final String KEY = "key";
        public static final String PDF = "pdf";
        public static final String GETPDF = "GetPDF"; // Si existe habilita la funcionalidad.
        public static final String FILEPDF = "FilePDF";
    }

    // Existe una copia en gosbilling y common-gossan
    public static class DemonioImpresionParam {

        private DemonioImpresionParam() {

        }

        public static final String INIC_GEN_IMPRESION = "InicGenImpresion"; // Si existe habilita la funcionalidad. Almacena la URL del fichero XML
                                                                            // que almacena la configuración del proceso.
        public static final String TIPO_IMPRESION = "tipoimpresion"; // Tipo de impresión seleccionado en el formulario.
        public static final String COD_PERIODO = "CodPeriodo"; // Código de periodo seleccionado en el formulario.
        public static final String T_FICHERO = "tFichero"; // Nombre del fichero indicado en el formulario.
        public static final String T_EMAIL = "tEmail"; // Dirección de correo electrónico indicado en el formulario.
        public static final String COD_FORMA_PAGO = "codFormaPago"; // Código de forma de pago seleccionada en el formulario.
        public static final String EXTRA_PARAM_PREFIX = "idGOSSAN"; // Prefijo de los parámetros extra de la consulta.
        public static final String EXTRA_PARAM_TYPE_PREFIX = "Tipo"; // Prefijo del tipo de datos de los parámetros extra de la consulta.
    }

    public static class BusinessExceptionCause {

        private BusinessExceptionCause() {

        }

        public static final String PARAMETROS_INCORRECTOS = "Parámetros incorrectos";
        public static final String FALTAN_PARAMETROS = "Faltan Parámetros";
        public static final String FALTA_PARAMETRO_X = "Falta Parámetro %s";
    }

    public static class SessionAttribute {

        private SessionAttribute() {

        }

        public static final String URL_REDIRECT = "urlredirect"; // Utilizada para redireccionar a la última página activa del usuario después del
                                                                 // login por timeout de sesión
        public static final String USER_LOGGED = "user_logged"; // Una cadena con 1 indica que el usuario está identificado en el sisteam
        public static final String USER_LOGO = "user_logo"; // Contiene el logo a mostrar para el usuario.
        public static final String USER_NAME = "user_name"; // Contiene el nombre del usuario logado en el sistema.
        public static final String NOMBRE_PERFIL = "nombre_perfil";
        public static final String HEADER_EXTERNAL_SCRIPT = "header_external_script"; // Contiene la URL de script JS externo que se ejecutará al
                                                                                      // cargar las páginas
        public static final String TRACKING_ID = "tracking_id"; // Identificador de cookie
        public static final String AZURE_ACTIVE_DIRECTORY_ID_TOKEN_CLAIMS = "azure_active_directori_id_token_claims"; // Almacena la información
                                                                                                                      // relacionada con el usuario
                                                                                                                      // identificado en el directorio
                                                                                                                      // activo de Azure. Un valor
                                                                                                                      // nulo indica que no está
                                                                                                                      // autentificado el usuario.
    }

    public static class ResponseParam {

        private ResponseParam() {

        }

        public static final String REDIRECT = "redirect";
    }

    public static class AzureActiveDirectory {

        private AzureActiveDirectory() {

        }

        public static final String PASS_FAKE = "02033d191d3cd852b81e401aa85793bbe050bf19f21f701ee9109e9c8656c91f"; // Contraseña que se utilizará para
                                                                                                                   // realizar la autentication del
                                                                                                                   // usuario en Gosbilling.

        /**
         * 
         * @see https://learn.microsoft.com/en-us/azure/active-directory/develop/id-token-claims-reference
         *
         */
        public static class PayloadClaims {

            private PayloadClaims() {

            }

            public static final String PREFERRED_USERNAME = "preferred_username"; // The primary username that represents the user. It could be an
                                                                                  // email address, phone number, or a generic username without a
                                                                                  // specified
                                                                                  // format. Its value is mutable and might change over time. Since
                                                                                  // it's mutable, this value can't be used to make authorization
                                                                                  // decisions. It can be used for username hints and in
                                                                                  // human-readable UI as a username. The profile scope is required to
                                                                                  // receive this claim.
                                                                                  // Present only in v2.0 tokens.
            public static final String NAME = "name"; // The name claim provides a human-readable value that identifies the subject of the token. The
                                                      // value isn't guaranteed to be unique, it can be changed, and should be used only for display
                                                      // purposes. The profile scope is required to receive this claim.
            public static final String OID = "oid"; // The immutable identifier for an object, in this case, a user account. This ID uniquely
                                                    // identifies the user across applications - two different applications signing in the same user
                                                    // receives the
                                                    // same value in the oid claim. Microsoft Graph returns this ID as the id property for a user
                                                    // account.
                                                    // Because the oid allows multiple apps to correlate users, the profile scope is required to
                                                    // receive this claim. If a single user exists in multiple tenants, the user contains a different
                                                    // object
                                                    // ID in each tenant - they're considered different accounts, even though the user logs into each
                                                    // account with the same credentials. The oid claim is a GUID and can't be reused.
        }
    }

    public static class RequestQueryParam {

        private RequestQueryParam() {

        }

        public static final String AUTH_ERROR_DETAILS = "authErrorDetails";
    }

    public static class DateFormat {

        private DateFormat() {

        }

        public static final String SHORT = "dd/MM/yyyy";
        public static final String MMYYYY = "MM/yyyy";
        public static final String TIME = "HH:mm:ss";
        public static final String SHORT_PLUS_TIME = SHORT + " " + TIME;
    }

    public static class Excel {

        private Excel() {

        }

        public static final Long MAXIMUM_NUMBER_ROWS = 1048576l;
    }
}
