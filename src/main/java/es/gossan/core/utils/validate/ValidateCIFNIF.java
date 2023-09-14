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

    private static final String CONTROL_SOLO_NUMEROS = "ABEH"; // Sólo admiten números como carácter de control
    private static final String CONTROL_SOLO_LETRAS = "KPQS"; // Sólo admiten letras como carácter de control
    private static final String CONTROL_NUMERO_A_LETRA = "JABCDEFGHI"; // Conversión de dígito a letra de control.

    public boolean validateCIF(String cif) {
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

            return
            // ¿el carácter de control es válido como letra?
            (CONTROL_SOLO_NUMEROS.indexOf(letraIni) < 0 && CONTROL_NUMERO_A_LETRA.charAt(digitoD) == caracterFin) ||
            // ¿el carácter de control es válido como dígito?
                    (CONTROL_SOLO_LETRAS.indexOf(letraIni) < 0 && digitoD == Character.digit(caracterFin, 10));
        } catch (Exception e) {
            return false;
        }
    }

    public boolean validateNIF(String nif) {
        boolean correcto = false;

        if (StringUtils.isBlank(nif)) {
            return false;
        }

        if (nif.length() != 9) {
            return false;
        }

        if ("KLM".indexOf(StringUtils.substring(nif.toUpperCase(), 0, 1)) > -1) {
            int dosPrimerosDigitos = Integer.parseInt(nif.substring(1, 3));

            // Los dos primeros dígitos se limita de 01 a 56 ambos incluidos.
            if (dosPrimerosDigitos < 1 || dosPrimerosDigitos > 56) {
                return false;
            }

            // En el caso de los NIF K, L y M no se transforma la letra, de cara al cálculo del dígito de control es como si transformara en un 0
            nif = "0" + nif.substring(1);
        }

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

        return correcto;
    }

    public boolean validateNIE(String nif) {
        if (!StringUtils.isBlank(nif)) {
            // si es NIE, eliminar la x,y,z inicial para tratarlo como nif
            String pletra = StringUtils.substring(nif.toUpperCase(), 0, 1);
            if (StringUtils.equals(pletra, "X")) {
                return validateNIF("0" + nif.substring(1));
            }
            if (StringUtils.equals(pletra, "Y")) {
                return validateNIF("1" + nif.substring(1));
            }
            if (StringUtils.equals(pletra, "Z")) {
                return validateNIF("2" + nif.substring(1));
            }
            return false;
        } else {
            return false;
        }
    }
}
