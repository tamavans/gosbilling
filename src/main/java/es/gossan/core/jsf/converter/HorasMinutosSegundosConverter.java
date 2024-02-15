package es.gossan.core.jsf.converter;

import java.text.DecimalFormat;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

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
            Double seg = (Double) value;

            result = ":" + df.format(seg % 60);
            result = ":" + df.format(Math.floor(seg / 60) % 60) + result;
            result = df.format(Math.floor(seg / 3600)) + result;
        } else if (value instanceof Long) {
            Long seg = (Long) value;

            result = ":" + df.format(seg % 60);
            result = ":" + df.format(Math.floor(seg / 60) % 60) + result;
            result = df.format(Math.floor(seg / 3600)) + result;
        } else if (value instanceof String) {
            result = ((String) value).substring(0, 2) + ":" + ((String) value).substring(2, 4) + ":" + ((String) value).substring(4, 6);
        }

        return result;
    }
}
