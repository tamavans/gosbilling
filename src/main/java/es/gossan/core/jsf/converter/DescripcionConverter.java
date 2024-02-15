package es.gossan.core.jsf.converter;

import org.apache.commons.lang3.StringUtils;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

@FacesConverter("es.gossan.converter.descripciones")
public class DescripcionConverter implements Converter {

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        return value;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        String svalue = null;

        if (value != null) {
            if (value instanceof String) {
                svalue = (String) value;
                if (!StringUtils.isBlank(svalue)) {
                    if (svalue.length() > 100) {
                        svalue = new StringBuilder(svalue.substring(0, 100)).append("...").toString();
                    }
                }
            }
        }
        return svalue;
    }

}
