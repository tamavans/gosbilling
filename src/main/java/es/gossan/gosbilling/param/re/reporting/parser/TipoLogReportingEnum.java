package es.gossan.gosbilling.param.re.reporting.parser;

public enum TipoLogReportingEnum {
    INFORME(0), QUERY(1);

    private int value;

    private TipoLogReportingEnum(int value) {
        this.value = value;
    }

    public int getValue() {
        return this.value;
    }

    public static TipoLogReportingEnum inverse(Integer value) {
        if (value != null) {
            for (TipoLogReportingEnum item : TipoLogReportingEnum.values()) {
                if (item.getValue() == value.intValue()) {
                    return item;
                }
            }
        }
        return null;
    }
}
