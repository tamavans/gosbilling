package es.gossan.core.jsf.converter;

import org.apache.commons.lang3.StringUtils;

import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

@FacesConverter("es.gossan.converter.asignaciones")
public class AsignacionesConverter implements Converter {

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        AsignacionesSPDTO o = null;
        if (!StringUtils.isBlank(value)) {
            try {
                o = new AsignacionesSPDTO(Long.parseLong(StringUtils.trim(value)));
            } catch (Exception ex) {
            }
        }
        return o;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        String svalue = null;

        if (value != null) {
            if (value instanceof AsignacionesSPDTO) {
                AsignacionesSPDTO o = (AsignacionesSPDTO) value;
                if (o.getId() != null) {
                    svalue = String.valueOf(o.getId());
                }
            }
        }
        return svalue;
    }

}
