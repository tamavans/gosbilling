/**
 * 
 */
package es.gossan.temp;

import org.apache.commons.lang3.StringUtils;

/**
 * @author jmsanchezmartagon
 * 
 */
public class GenerateDTO {

    private static final String JAVA_TYPE_STRING = "String";
    private static final String JAVA_TYPE_DATE = "Date";
    private static final String JAVA_TYPE_LONG = "Long";
    private static final String DDBB_TYPE_VARCHAR = "VARCHAR2";
    private static final String DDBB_TYPE_DATE = "DATE";
    private static final String DDBB_TYPE_NUMBER = "NUMBER";

    public enum labels {
        COD_ALARMA, COD_CLIENTE, COD_PERIODO, BOOL_EJECUTADO, FEC_EJECUCION, NUM_CADUCIDAD, IMP_ALARMA, TXT_DIRMAIL, TXT_SUBJECT, FEC_INTRO, BOOL_CORTE_SOFTSITCH, NUM_INTENTOS_SNMP, COD_TIP_ALARMA, COD_PREAVISO24, COD_PREAVISO48, COD_PREAVISO72, FEC_AVISO, TXT_TEXTO
    }

    public static String[] types = new String[] { DDBB_TYPE_NUMBER, DDBB_TYPE_NUMBER, DDBB_TYPE_NUMBER, DDBB_TYPE_NUMBER, DDBB_TYPE_DATE,
            DDBB_TYPE_NUMBER, DDBB_TYPE_NUMBER, DDBB_TYPE_VARCHAR, DDBB_TYPE_VARCHAR, DDBB_TYPE_DATE, DDBB_TYPE_NUMBER, DDBB_TYPE_NUMBER,
            DDBB_TYPE_NUMBER, DDBB_TYPE_NUMBER, DDBB_TYPE_NUMBER, DDBB_TYPE_NUMBER, DDBB_TYPE_DATE, DDBB_TYPE_VARCHAR };

    /**
     * @param args
     */
    public static void main(String[] args) {

        int index = 0;
        for (labels e : labels.values()) {
            String name = e.name();
            name = name.toLowerCase();
            String namefinal = "";
            int j = 0;
            for (String item : name.split("_")) {

                if (j != 0) {
                    namefinal += StringUtils.capitalize(item);
                } else {
                    namefinal += item;
                }
                j++;
            }
            System.out.println("private "
                    + ((StringUtils.contains(DDBB_TYPE_NUMBER, types[index])) ? JAVA_TYPE_LONG
                            : (StringUtils.contains(DDBB_TYPE_DATE, types[index]) ? JAVA_TYPE_DATE : JAVA_TYPE_STRING)) + " " + namefinal + ";");
            index++;
        }

    }
}