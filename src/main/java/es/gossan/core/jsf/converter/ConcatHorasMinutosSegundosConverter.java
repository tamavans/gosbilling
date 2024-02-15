package es.gossan.core.jsf.converter;

import org.apache.commons.lang3.StringUtils;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

@FacesConverter("es.gossan.converter.concatenar.horas.minutos.segundos")
public class ConcatHorasMinutosSegundosConverter implements Converter {

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        return null;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        String result = "";

        if (value instanceof String) {
            if (!StringUtils.isBlank((String) value)) {
                String cadena = (String) value;
                result = StringUtils.substring(cadena, 0, 2) + ":";
                result += StringUtils.substring(cadena, 2, 4) + ":";
                result += StringUtils.substring(cadena, 4);
            }
        }
        return result;
    }

}
