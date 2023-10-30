/**
 * 
 */
package es.gossan.core.utils;

import java.util.ResourceBundle;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

/**
 * @author jmsanchezmartagon
 * 
 */
public enum GosSystemEnum {
    instance;

    private Logger logger = Logger.getLogger(GosSystemEnum.class);

    private ResourceBundle gosSystemProperties = null;

    private static final String CONFIG_FILE = "es.gossan.core.system.goss_app_context";

    public static final String CLI_EDIT_ACTIVE_TAB = "goss.app.context.cliente.active.tab";

    public static final String MAIL_ALERTA_ERROR = "goss.app.context.mail.alerta.error";
    public static final String CLIENTE_ID = "goss.app.context.cliente.id";
    public static final String VERSION_ID = "gos.svn.revision";
    public static final String LANGUAGE_DEF = "goss.app.context.language";
    public static final String FIELD_CLIENT_CLASIFICACION = "goss.app.context.field.customer.clasificacion";
    public static final String FIELD_CLIENT_NDVENC = "goss.app.context.field.customer.diasvenc";

    public static final String PROCESS_USER = "goss.app.context.process.system.user";
    public static final String PROCESS_PASSWD = "goss.app.context.process.system.passwd";
    public static final String PROCESS_PORT = "goss.app.context.process.system.port";
    public static final String PROCESS_SERVER = "goss.app.context.process.system.server";

    public static final String LUCENE_URL_INDEX = "goss.app.lucene.index.url";

    public static final String NUM_PERFILES_CONEXION = "goss.app.perfiles.conexion.habilitados";

    public static final String SERVICIOS_EXTERNOS = "goss.app.servicios.externos";
    public static final String NUM_DIAS_VENCIMIENTO = "goss.app.context.clientes.num.dias.vencimiento";
    public static final String MAIL_FROM = "goss.app.context.mail.from";

    public static final String LOGO_ = "goss.app.logo.";
    public static final String LOGO_DEFAULT = "goss.app.context.cliente.img";

    public static final String MODO_HISTORICO_ABONADO = "goss.app.editar.abonado.hitorico";

    public static final String HTTPS_PORT = "goss.app.context.client.https.port";

    public static final String MAIL_CLIENT_REPLY = "goss.app.cliente.email.reply";
    public static final String MAIL_CLIENT_FROM = "goss.app.cliente.email.from";
    public static final String MAIL_CLIENT_FROM_NAME = "goss.app.cliente.email.from.name";

    public static final String MAIL_CLIENT_HOST = "goss.app.cliente.email.host";
    public static final String MAIL_CLIENT_PORT = "goss.app.cliente.email.port";
    public static final String MAIL_CLIENT_USR = "goss.app.cliente.email.usr";
    public static final String MAIL_CLIENT_PASS = "goss.app.cliente.email.pass";
    public static final String MAIL_CLIENT_PROTOCOLO = "goss.app.cliente.email.protocolo";

    public static final String DEF_SEARCH_CLIENTE = "goss.app.default.value.search.fcliente";
    public static final String DEF_SEARCH_ABONADO = "goss.app.default.value.search.fabonado";
    public static final String DEF_SEARCH_DIR = "goss.app.default.value.search.fdir";
    public static final String DEF_CREATE_CLIENTE_IND_FIS = "goss.app.default.value.create.cliente.idfiscal";
    public static final String DEF_SEARCH_INCI_ESTADO = "goss.app.default.value.search.incidencia.estado";
    public static final String PF_THEME = "primefaces.style";

    public static final String AUTHENTICATION_CLASSIC_ACTIVE = "goss.app.authentication.classic.active";
    public static final String AUTHENTICATION_ADD_ACTIVE = "goss.app.authentication.aad.active";

    // LOGICA
    private GosSystemEnum() {
        gosSystemProperties = ResourceBundle.getBundle(CONFIG_FILE);
    }

    public String value(String key) {
        if (!StringUtils.isBlank(key)) {
            if (gosSystemProperties != null && gosSystemProperties.containsKey(key)) {
                return gosSystemProperties.getString(key);
            } else {
                logger.error(
                        gosSystemProperties != null ? "Propiedad del sistema no encontrada: " + key : "El sistema no ha podido iniciar el recurso");
            }
        }
        return null;
    }
}
