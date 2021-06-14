package es.gossan.core.utils.validate;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.validator.routines.checkdigit.CheckDigit;
import org.apache.commons.validator.routines.checkdigit.CheckDigitException;
import org.apache.commons.validator.routines.checkdigit.IBANCheckDigit;
import org.apache.log4j.Logger;

public enum ValidateCCCIBAN {
    instance;

    private static Logger logger = Logger.getLogger(ValidateCCCIBAN.class);
    private static final int SIZE_CCC = 20;
    private static final int PESO[] = { 1, 2, 4, 8, 5, 10, 9, 7, 3, 6 };
    private static final String ESPACIO_LETRA = "QWERTYUIOPASDFGHJKLÑZXCVBNM";

    /**
     * 20 digitos sin -
     * 
     * @return true valido, false en caso contrario.
     */
    public boolean validarCCCC(String ccc) {

        boolean valid = false;
        String entidadOficina, control, nCuenta;
        int vals1[] = new int[8];
        int vals2[] = new int[10];

        if (!StringUtils.isBlank(ccc) && ccc.length() == SIZE_CCC) {

            entidadOficina = StringUtils.substring(ccc, 0, 8);
            control = StringUtils.substring(ccc, 8, 10);
            nCuenta = StringUtils.substring(ccc, 10, 20);

            try {
                int suma1 = 0;
                for (int i = 0; i < 8; i++) {
                    vals1[i] = Integer.parseInt(entidadOficina.substring(i, i + 1)) * PESO[i + 2];
                    suma1 = suma1 + vals1[i];
                }

                int result1 = suma1 % 11;
                result1 = 11 - result1;
                if (result1 == 10) {
                    result1 = 1;
                } else if (result1 == 11) {
                    result1 = 0;
                }

                int suma2 = 0;
                for (int i = 0; i < 10; i++) {
                    vals2[i] = Integer.parseInt(nCuenta.substring(i, i + 1)) * PESO[i];
                    suma2 = suma2 + vals2[i];
                }

                int result2 = suma2 % 11;
                result2 = 11 - result2;
                if (result2 == 10) {
                    result2 = 1;
                } else if (result2 == 11) {
                    result2 = 0;
                }

                valid = (result1 == Integer.parseInt(control.substring(0, 1)) && result2 == Integer.parseInt(control.substring(1, 2)));
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
                valid = false;
            }

        }

        return valid;
    }

    /**
     * 24 digitos pais - control -ccc
     * 
     * @param iban
     * @return
     */
    public boolean validarIBAN(String iban) {
        // Minimo mayor que 4 ESXX
        if (!StringUtils.isBlank(iban) && iban.length() > 4) {
            if (StringUtils.indexOfIgnoreCase(ESPACIO_LETRA, StringUtils.substring(iban, 0, 1)) > 0
                    && StringUtils.indexOfIgnoreCase(ESPACIO_LETRA, StringUtils.substring(iban, 1, 2)) > 0) {
                CheckDigit cd = new IBANCheckDigit();
                if (cd.isValid(iban)) {
                    if (StringUtils.equalsIgnoreCase("ES", StringUtils.substring(iban, 0, 2))) {
                        return this.validarCCCC(StringUtils.substring(iban, 4));
                    } else {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public String getIBAN(String ccc) {
        if (this.validarCCCC(ccc)) {
            IBANCheckDigit ibandigit = new IBANCheckDigit();
            String val;
            try {
                val = ibandigit.calculate("ES00" + ccc);
                return "ES" + val + ccc;
            } catch (CheckDigitException e) {
                logger.error(e.getMessage(), e);
            }
        }

        return "";
    }
}
