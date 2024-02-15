package es.gossan.core.jsf.converter;

import java.text.DecimalFormat;
import java.text.NumberFormat;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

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
            return df.format(consumo) + " KB";
        } else {
            // Calculamos los MB
            consumo = consumo / 1024;

            if (consumo < 1024) {
                return df.format(consumo) + " MB";
            } else {
                // Calculamos los GB
                consumo = consumo / 1024;

                return df.format(consumo) + " GB";
            }
        }
    }

}
