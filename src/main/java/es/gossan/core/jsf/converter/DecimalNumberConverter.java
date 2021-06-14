package es.gossan.core.jsf.converter;

import java.text.DecimalFormat;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;
import javax.faces.convert.FacesConverter;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;

@FacesConverter("es.gossan.converter.dos.decimales")
public class DecimalNumberConverter implements Converter {

    public static final String DEF_FORMATO = "#0.00";

    private String formato = DEF_FORMATO;

    @Override
    public final Object getAsObject(FacesContext context, UIComponent component, String value) {
        String label = (String) component.getAttributes().get("label");
        if (!StringUtils.isBlank(value)) {
            if (value.indexOf(".") >= 0) {
                throw new ConverterException(new FacesMessage(FacesMessage.SEVERITY_ERROR, (label != null ? label : ""),
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.DECIMAL_CONVERTER_ERROR)));
            }
            try {
                return new Double(value.replaceAll(",", "."));
            } catch (Exception ex) {
                throw new ConverterException(new FacesMessage(FacesMessage.SEVERITY_ERROR, (label != null ? label : ""),
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.DECIMAL_CONVERTER_ERROR)));
            }
        }

        return null;
    }

    @Override
    public final String getAsString(FacesContext context, UIComponent component, Object value) {
        DecimalFormat df = new DecimalFormat(formato);
        return (value != null) ? df.format(value) : "";
    }

    /**
     * @param formato
     *            the formato to set
     */
    protected void setFormato(String formato) {
        this.formato = formato;
    }

}
