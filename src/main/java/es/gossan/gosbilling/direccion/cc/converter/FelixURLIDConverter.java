package es.gossan.gosbilling.direccion.cc.converter;

import org.apache.commons.lang3.StringUtils;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

@FacesConverter("es.gossan.felix.url.substring")
public class FelixURLIDConverter implements Converter {

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        return null;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        String result = null;
        if (value != null && value instanceof String) {
            String s = (String) value;
            if (!StringUtils.isBlank(s)) {
                result = (s).substring(s.lastIndexOf("/") + 1);
            }
        }
        return result;
    }

}
