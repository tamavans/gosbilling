package es.gossan.core.jsf.converter;

import java.text.DecimalFormat;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

@FacesConverter("es.gossan.converter.horas.minutos.segundos.con.unidades")
public class HorasMinutosSegundosConverterConUnidades implements Converter {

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

            result = df.format(seg % 60) + "s";
            result = df.format(Math.floor(seg / 60) % 60) + "m " + result;
            result = df.format(Math.floor(seg / 3600)) + "h " + result;
        } else if (value instanceof Long) {
            Long seg = (Long) value;

            result = df.format(seg % 60) + "s ";
            result = df.format(Math.floor(seg / 60) % 60) + "m " + result;
            result = df.format(Math.floor(seg / 3600)) + "h " + result;
        }

        return result;
    }
}
