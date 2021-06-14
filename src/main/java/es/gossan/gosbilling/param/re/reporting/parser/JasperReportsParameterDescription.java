package es.gossan.gosbilling.param.re.reporting.parser;

public class JasperReportsParameterDescription {

    private String label = null;
    private Boolean required = true;
    private String type = null;
    private JasperReportsParameterDescriptionInitialValue valueInitial[] = null;

    public final String getLabel() {
        return label;
    }

    public final Boolean getRequired() {
        return required;
    }

    public final String getType() {
        return type;
    }

    public final JasperReportsParameterDescriptionInitialValue[] getValueInitial() {
        return valueInitial;
    }

    public final void setLabel(String label) {
        this.label = label;
    }

    public final void setRequired(Boolean required) {
        this.required = required;
    }

    public final void setType(String type) {
        this.type = type;
    }

    public final void setValueInitial(JasperReportsParameterDescriptionInitialValue[] valueInitial) {
        this.valueInitial = valueInitial;
    }
}
