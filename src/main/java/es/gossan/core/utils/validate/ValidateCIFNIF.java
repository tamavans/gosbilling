package es.gossan.core.utils.validate;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;

/**
 * Permite validar un CIF, NIF o NIE
 * 
 * @author jmsanchezmartagon
 * 
 */
public enum ValidateCIFNIF {
    instance;

    private final Pattern nifPattern = Pattern.compile("(\\d{1,8})([TRWAGMYFPDXBNJZSQVHLCKEtrwagmyfpdxbnjzsqvhlcke])");
    private final Pattern cifPattern = Pattern.compile("[[A-H][J-N][P-S]UVW][0-9]{7}[0-9A-J]");

    private final String CONTROL_SOLO_NUMEROS = "ABEH"; // Sólo admiten números como carácter de control
    private final String CONTROL_SOLO_LETRAS = "KPQS"; // Sólo admiten letras como carácter de control
    private final String CONTROL_NUMERO_A_LETRA = "JABCDEFGHI"; // Conversión de dígito a letra de control.

    public boolean validateCif(String cif) {
        try {
            if (!cifPattern.matcher(cif).matches()) {
                // No cumple el patrón
                return false;
            }

            int parA = 0;
            for (int i = 2; i < 8; i += 2) {
                final int digito = Character.digit(cif.charAt(i), 10);
                if (digito < 0) {
                    return false;
                }
                parA += digito;
            }

            int nonB = 0;
            for (int i = 1; i < 9; i += 2) {
                final int digito = Character.digit(cif.charAt(i), 10);
                if (digito < 0) {
                    return false;
                }
                int nn = 2 * digito;
                if (nn > 9) {
                    nn = 1 + (nn - 10);
                }
                nonB += nn;
            }

            final int parcialC = parA + nonB;
            final int digitoE = parcialC % 10;
            final int digitoD = (digitoE > 0) ? (10 - digitoE) : 0;
            final char letraIni = cif.charAt(0);
            final char caracterFin = cif.charAt(8);

            final boolean esControlValido =
                    // ¿el carácter de control es válido como letra?
                    (CONTROL_SOLO_NUMEROS.indexOf(letraIni) < 0 && CONTROL_NUMERO_A_LETRA.charAt(digitoD) == caracterFin) ||
                    // ¿el carácter de control es válido como dígito?
                            (CONTROL_SOLO_LETRAS.indexOf(letraIni) < 0 && digitoD == Character.digit(caracterFin, 10));
            return esControlValido;

        } catch (Exception e) {
            return false;
        }
    }

    public boolean validarNIF(String nif) {
        boolean correcto = false;
        nif = formatNifIfHasCharAtInit(nif);
        if (!StringUtils.isBlank(nif)) {
            Matcher matcher = nifPattern.matcher(nif);
            if (matcher.matches()) {
                String letra = matcher.group(2);
                String letras = "TRWAGMYFPDXBNJZSQVHLCKE";
                int index = Integer.parseInt(matcher.group(1));
                index = index % 23;
                String reference = letras.substring(index, index + 1);

                if (reference.equalsIgnoreCase(letra)) {
                    correcto = true;
                } else {
                    correcto = false;
                }
            } else {
                correcto = false;
            }
        }
        return correcto;
    }

    private String formatNifIfHasCharAtInit(String nif) {
        // Si empieza por M (extranjeros sin NIE), sustituir la letra inicial por un 0
        if (StringUtils.equals(StringUtils.substring(nif.toUpperCase(), 0, 1), "M")) {
            return "0" + nif.substring(1);
        }
        // TO-DO caso K (menores) case L (residentes en el extranjero)
        // no se consiguen ejemplos de NIF para probar el algoritmo
        return nif;
    }

    public boolean validarNIE(String nif) {
        if (!StringUtils.isBlank(nif)) {
            // si es NIE, eliminar la x,y,z inicial para tratarlo como nif
            String pletra = StringUtils.substring(nif.toUpperCase(), 0, 1);
            if (StringUtils.equals(pletra, "X")) {
                return validarNIF("0" + nif.substring(1));
            }
            if (StringUtils.equals(pletra, "Y")) {
                return validarNIF("1" + nif.substring(1));
            }
            if (StringUtils.equals(pletra, "Z")) {
                return validarNIF("2" + nif.substring(1));
            }
            return false;
        } else {
            return false;
        }
    }
}
