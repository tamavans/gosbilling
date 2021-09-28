package es.gossan.core.jsf.converter;

import java.text.DecimalFormat;
import java.text.NumberFormat;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

@FacesConverter("es.gossan.converter.trafico.datos")
public class TraficoDatos implements Converter {

    private NumberFormat df = new DecimalFormat("#,###,##0.00");

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        return value;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        double consumo = 0d;

        if (value != null) {
            if (value instanceof Double) {
                consumo = (Double) value;
            } else if (value instanceof Long) {
                consumo = ((Long) value).doubleValue();
            }
        }

        if (consumo < 1024) {
            return df.format(consumo) + " Kb";
        }

        // Calculamos los Mb
        consumo = consumo / 1024;

        if (consumo > 1024) {
            // Calculamos los Gb
            consumo = consumo / 1024;

            return df.format(consumo) + " Gb";
        } else {
            return df.format(consumo) + " Mb";
        }
    }

}
