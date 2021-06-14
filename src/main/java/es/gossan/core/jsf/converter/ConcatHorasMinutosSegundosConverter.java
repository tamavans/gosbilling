package es.gossan.core.jsf.converter;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

import org.apache.commons.lang3.StringUtils;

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
