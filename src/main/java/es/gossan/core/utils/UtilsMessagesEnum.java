package es.gossan.core.utils;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.bean.LocaleManagerBean;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;

public enum UtilsMessagesEnum implements IUtilsMessages {
    instance;

    private static final String ERROR = "error_";
    private static final String MSG = "msg_";
    private static final String MESSAGE_FILE = "es.gossan.gosbilling.language.messages";
    private static final String ERROR_FILE = "es.gossan.gosbilling.language.error";

    private Map<String, ResourceBundle> cacheRBLocale;
    private String defaultLang;

    private UtilsMessagesEnum() {
        cacheRBLocale = new HashMap<>();
        int locale = 0;
        try {
            locale = Integer.parseInt(GosSystemEnum.instance.value(GosSystemEnum.LANGUAGE_DEF));
        } catch (NumberFormatException nfe) {
            locale = 0;
        }
        for (Map.Entry<Integer, Locale> entry : LocaleManagerBean.countries.entrySet()) {
            cacheRBLocale.put(MSG + entry.getValue().getLanguage(), ResourceBundle.getBundle(MESSAGE_FILE, entry.getValue()));
            cacheRBLocale.put(ERROR + entry.getValue().getLanguage(), ResourceBundle.getBundle(ERROR_FILE, entry.getValue()));
            if (entry.getKey().intValue() == locale) {
                defaultLang = entry.getValue().getLanguage();
            }
        }
    }

    /**
     * Messages. Devuelve el valor de la clave. Usa el locale de la vista actual.
     * 
     * @param key
     *            clave del archivo.
     * @return mensaje del archivo de propiedades.
     */
    public String getMessage(String key) {
        return getText(obtenerResourceBundle(MSG), key);
    }

    /**
     * Messages. Devuelve el valor de la clave. Usa el locale de la vista actual.
     * 
     * Formatea el texto del properties con los parametros informados.
     * 
     * @param key
     *            clave del archivo.
     * @return mensaje del archivo de propiedades.
     */
    public String getMessage(String key, String... params) {
        return MessageFormat.format(getText(obtenerResourceBundle(MSG), key), (Object[]) params);
    }

    public String getMessageLocale(String locale, String key, String... params) {
        return MessageFormat.format(getText(obtenerResourceBundle(MSG, locale), key), (Object[]) params);
    }

    /**
     * Error. Devuelve el valor de la clave. messages. Usa el locale de la vista actual.
     * 
     * @param key
     *            clave del archivo.
     * @return mensaje del archivo de propiedades.
     */
    public String getError(String key, String... params) {
        if (params != null && params.length > 0) {
            return MessageFormat.format(getText(obtenerResourceBundle(ERROR), key), (Object[]) params);
        } else {
            return getText(obtenerResourceBundle(ERROR), key);
        }
    }

    public final boolean containsKeyMessage(String key) {
        return this.containsKey(obtenerResourceBundle(MSG), key);
    }

    public final boolean containsKeyError(String key) {
        return this.containsKey(obtenerResourceBundle(ERROR), key);
    }

    /**
     * busca el elemento en el resource, si la clave no es valida devuelve null. Usa el locale de la vista actual.
     * 
     * @param rb
     *            archivo
     * @param key
     *            indice del properties
     * @return texto
     */
    public final String getText(ResourceBundle rb, String key) {
        if (!StringUtils.isBlank(key)) {
            return rb.getString(key);
        } else {
            return null;
        }
    }

    private final boolean containsKey(ResourceBundle rb, String key) {
        return rb.containsKey(key);
    }

    /**
     * @param prefijo
     * @return
     */
    private ResourceBundle obtenerResourceBundle(String prefijo) {
        return obtenerResourceBundle(prefijo, (String) JSFUtils.instance.getSessionAttribute(AttributeEnum.LANG.name()));
    }

    private ResourceBundle obtenerResourceBundle(String prefijo, String locale) {
        ResourceBundle rb = null;
        if (!StringUtils.isBlank(locale)) {
            if (StringUtils.equalsIgnoreCase("ES_ES", locale)) {
                locale = "es";
            }
            if (StringUtils.equalsIgnoreCase("en_en", locale)) {
                locale = "en";
            }
            if (StringUtils.equalsIgnoreCase("ca_es", locale)) {
                locale = "ca";
            }
            rb = cacheRBLocale.get(prefijo + locale);
        }

        if (rb == null) {
            // Cargar el por defecto.
            rb = cacheRBLocale.get(prefijo + defaultLang);
        }
        return rb;
    }
}
