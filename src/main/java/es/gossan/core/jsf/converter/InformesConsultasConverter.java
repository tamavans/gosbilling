package es.gossan.core.jsf.converter;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

import org.apache.commons.lang3.StringUtils;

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
