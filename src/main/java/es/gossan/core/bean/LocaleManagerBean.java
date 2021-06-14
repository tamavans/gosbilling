package es.gossan.core.bean;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.UtilsMessagesEnum;

/**
 * Modifica el locale de la aplicación.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class LocaleManagerBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 8430271934350787819L;

    public static final String SPRING_NAME = "localeManager";
    /**
     * locale de la aplicación.
     */
    private Integer locale;
    private String localeLanguage;
    private String language;
    private TimeZone timeZone = null;

    public static final Map<Integer, Locale> countries;

    static {
        countries = new LinkedHashMap<Integer, Locale>();
        countries.put(0, new Locale("es", "ES"));
        countries.put(1, Locale.ENGLISH);
        countries.put(2, new Locale("ca", "ES"));
    }

    @Override
    public void init() {

        Locale loc = null;
        try {
            locale = Integer.parseInt(GosSystemEnum.instance.value(GosSystemEnum.LANGUAGE_DEF));
            loc = countries.get(locale);
            localeLanguage = loc.getLanguage();
            language = localeLanguage;
            timeZone = Calendar.getInstance(loc).getTimeZone();
            TimeZone.setDefault(timeZone);
            if (!StringUtils.isBlank(loc.getCountry())) {
                localeLanguage += "_" + loc.getCountry();
            }

        } catch (NumberFormatException nfe) {
            locale = 0;
        }
    }

    /**
     * Establece el locale.
     * 
     * @param event
     *            evento realizado por el usuario.
     */
    public final void loadLocale(final ActionEvent event) {
        for (Map.Entry<Integer, Locale> entry : countries.entrySet()) {

            if (entry.getKey().equals(locale)) {
                FacesContext.getCurrentInstance().getViewRoot().setLocale(entry.getValue());
                localeLanguage = entry.getValue().getLanguage();
                if (localeLanguage != null && localeLanguage.length() >= 2) {
                    language = localeLanguage.substring(0, 2).toLowerCase();
                }
                if (!StringUtils.isBlank(entry.getValue().getCountry())) {
                    localeLanguage += "_" + entry.getValue().getCountry();
                }
                timeZone = Calendar.getInstance(entry.getValue()).getTimeZone();
                TimeZone.setDefault(timeZone);
                JSFUtils.instance.setSessionAttribute(AttributeEnum.LANG.name(), localeLanguage);
                break;
            }
        }
    }

    /**
     * @return the timeZone
     */
    public TimeZone getTimeZone() {
        return timeZone;
    }

    /**
     * @param timeZone
     *            the timeZone to set
     */
    public void setTimeZone(TimeZone timeZone) {
        this.timeZone = timeZone;
    }

    public List<SelectItem> getListLocales() {
        List<SelectItem> lista = new ArrayList<SelectItem>();

        for (Map.Entry<Integer, Locale> entry : countries.entrySet()) {
            lista.add(new SelectItem(entry.getKey(),
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.LANGUAGE_BY_CODE + String.valueOf(entry.getKey()))));
        }

        return lista;
    }

    /**
     * @return the locale
     */
    public final Integer getLocale() {
        return locale;
    }

    /**
     * @param locale
     *            the locale to set
     */
    public final void setLocale(final Integer locale) {
        this.locale = locale;
    }

    /**
     * @return the localeLanguage
     */
    public String getLocaleLanguage() {
        return localeLanguage;
    }

    /**
     * @param localeLanguage
     *            the localeLanguage to set
     */
    public void setLocaleLanguage(String localeLanguage) {
        this.localeLanguage = localeLanguage;
    }

    /**
     * @return the language
     */
    public String getLanguage() {
        return language;
    }

    /**
     * @param language
     *            the language to set
     */
    public void setLanguage(String language) {
        this.language = language;
    }

}
