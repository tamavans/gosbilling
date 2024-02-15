package es.gossan.gosbilling.jsf.converter;

import java.text.DecimalFormat;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.ConverterException;
import jakarta.faces.convert.FacesConverter;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;

@FacesConverter("es.gossan.converter.numero.direccion")
public class NumeroDirConverter implements Converter {

    private String espaciom = "qwertyuiopasdfghjklñzxcvbnmQWERTYUIOPASDFGHJKLÑZXCVBNM";

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if (!StringUtils.isBlank(value)) {
            try {
                Integer.parseInt(StringUtils.replace(value, "-", StringUtils.EMPTY));
            } catch (Exception ex) {
                value = StringUtils.remove(value, " ");
                if (StringUtils.contains(espaciom, value.charAt(value.length() - 1))) {
                    try {
                        Integer.parseInt(StringUtils.replace(StringUtils.substring(value, 0, value.length() - 1), "-", StringUtils.EMPTY));
                    } catch (Exception exs) {
                        String label = (String) component.getAttributes().get("label");
                        if (StringUtils.isBlank(label)) {
                            label = component.getId();
                        }
                        throw new ConverterException(new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CONVERSOR_VALIDAR_NUM_DIR, label)), exs);
                    }
                } else {
                    String label = (String) component.getAttributes().get("label");
                    if (StringUtils.isBlank(label)) {
                        label = component.getId();
                    }
                    throw new ConverterException(new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CONVERSOR_VALIDAR_NUM_DIR, label)), ex);
                }
            }
        }
        return value;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        String sval = "";
        if (value instanceof Number) {
            DecimalFormat df = new DecimalFormat("000");
            sval = df.format(value);
        } else {
            try {
                Integer.parseInt(String.valueOf(value));
                DecimalFormat df = new DecimalFormat("000");
                sval = df.format(Integer.parseInt(String.valueOf(value)));
            } catch (Exception ex) {
                sval = String.valueOf(value);
            }
        }
        return sval;
    }

}
