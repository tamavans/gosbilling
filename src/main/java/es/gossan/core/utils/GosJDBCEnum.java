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
public enum GosJDBCEnum {
    instance;

    private final String CONFIG_FILE = "es.gossan.gosbilling.db.jdbc";
    private ResourceBundle gosSystemProperties = null;
    private Logger logger = Logger.getLogger(GosJDBCEnum.class);

    // LOGICA
    private GosJDBCEnum() {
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
