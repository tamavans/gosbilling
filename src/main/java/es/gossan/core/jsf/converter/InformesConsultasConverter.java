package es.gossan.core.jsf.converter;

import org.apache.commons.lang3.StringUtils;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

@FacesConverter("es.gossan.converter.informe.converter")
public class InformesConsultasConverter implements Converter {

    public static final String TOKEN_STRING = "__STRING__";

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        return value;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        String result = "";

        if (value instanceof String) {
            result = StringUtils.replace((String) value, TOKEN_STRING, StringUtils.EMPTY);
        }
        return result;
    }

}
