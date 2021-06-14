package es.gossan.core.jsf.converter;

import java.text.DecimalFormat;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

@FacesConverter("es.gossan.converter.horas.minutos.segundos")
public class HorasMinutosSegundosConverter implements Converter {

    private DecimalFormat df = new DecimalFormat("00");

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        return value;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        String result = "";

        if (value instanceof Double) {
            if (value != null) {
                Double seg = (Double) value;

                result = ":" + df.format(seg % 60);
                result = ":" + df.format(Math.floor(seg / 60) % 60) + result;
                result = df.format(Math.floor(seg / 3600)) + result;

            }
        } else {

            if (value instanceof Long) {
                if (value != null) {
                    Long seg = (Long) value;

                    result = ":" + df.format(seg % 60);
                    result = ":" + df.format(Math.floor(seg / 60) % 60) + result;
                    result = df.format(Math.floor(seg / 3600)) + result;

                }
            }
        }
        return result;
    }

}
