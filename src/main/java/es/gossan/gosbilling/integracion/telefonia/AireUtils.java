package es.gossan.gosbilling.integracion.telefonia;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;

import es.gossan.services.dto.telefonia.movil.ErrorDTO;

public final class AireUtils {

    private static final Pattern PATTERN_NUMBER = Pattern.compile("(\\d+)");

    private AireUtils() {
    }

    public static String getCodError(ErrorDTO error) {
        String cod = "";

        if (error == null || error.getError() == null || !error.getError().booleanValue()) {
            return cod;
        }

        Matcher matcher = PATTERN_NUMBER.matcher(error.getMessage());
        if (matcher.find()) {
            cod = "AIRE_".concat(matcher.group());
        }

        return cod;
    }

    public static String formatoTerminal(String input) {
        Matcher matcher = PATTERN_NUMBER.matcher(input);

        if (matcher.find()) {
            return matcher.group();
        }

        return StringUtils.EMPTY;
    }
}
