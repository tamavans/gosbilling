package es.gossan.core.utils;

public interface IUtilsMessages {

    public String getMessage(String key);

    public String getMessage(String key, String... params);

    public String getMessageLocale(String locale, String key, String... params);

    public String getError(String key, String... params);

}
