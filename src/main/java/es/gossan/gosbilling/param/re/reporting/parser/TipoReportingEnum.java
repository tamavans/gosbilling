package es.gossan.gosbilling.param.re.reporting.parser;

public enum TipoReportingEnum {
    PDF(1, "application/pdf", ".pdf"), EXCEL(2, "application/vnd.ms-excel", ".xls"), CSV(3, "text/csv", ".csv");

    private int value;
    private String contentType;
    private String extension;

    private TipoReportingEnum(int value, String ctype, String extension) {
        this.value = value;
        this.contentType = ctype;
        this.extension = extension;
    }

    public int getValue() {
        return this.value;
    }

    public String getContentType() {
        return contentType;
    }

    public String getExtension() {
        return extension;
    }

    public static TipoReportingEnum inverse(Integer value) {
        if (value != null) {
            for (TipoReportingEnum item : TipoReportingEnum.values()) {
                if (item.getValue() == value.intValue()) {
                    return item;
                }
            }
        }
        return null;
    }
}
