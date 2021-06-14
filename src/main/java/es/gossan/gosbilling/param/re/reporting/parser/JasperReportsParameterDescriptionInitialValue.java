package es.gossan.gosbilling.param.re.reporting.parser;

public class JasperReportsParameterDescriptionInitialValue {

    private Integer value = null;
    private String label = null;

    public final Integer getValue() {
        return value;
    }

    public final String getLabel() {
        return label;
    }

    public final void setValue(Integer value) {
        this.value = value;
    }

    public final void setLabel(String label) {
        this.label = label;
    }
}
