package es.gossan.core.jsf.converter;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

import org.apache.commons.lang3.StringUtils;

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
