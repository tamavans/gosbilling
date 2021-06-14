package es.gossan.gosbilling.param.re.reporting.parser;

//0= texto, 1 = Entero, 2= Decimal, 3 = Fecha, 4 = bool 5 = combo
public enum FieldTypeParser {
    TEXTO, ENTERO, DECIMAL, FECHA, BOOL, COMBO;

    public static final FieldTypeParser inverse(Integer value) {
        if (value != null) {
            for (FieldTypeParser item : FieldTypeParser.values()) {
                if (item.ordinal() == value.intValue()) {
                    return item;
                }
            }
        }
        return null;
    }
}
