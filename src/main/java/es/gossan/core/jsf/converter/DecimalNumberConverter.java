package es.gossan.core.jsf.converter;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.ConverterException;
import jakarta.faces.convert.FacesConverter;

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
                return Double.parseDouble(value.replace(",", "."));
            } catch (Exception ex) {
                throw new ConverterException(new FacesMessage(FacesMessage.SEVERITY_ERROR, (label != null ? label : ""),
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.DECIMAL_CONVERTER_ERROR)));
            }
        }

        return null;
    }

    @Override
    public final String getAsString(FacesContext context, UIComponent component, Object value) {
        DecimalFormatSymbols decimalFormatSymbols = DecimalFormatSymbols.getInstance();
        decimalFormatSymbols.setDecimalSeparator(','); // Garantizamos que el carácter delimitador decimal es la coma, indistintamente de la
                                                       // configuración del locale de la máquina.
        DecimalFormat df = new DecimalFormat(formato, decimalFormatSymbols);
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
