package es.gossan.core.jsf.converter;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.GregorianCalendar;

import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.dto.PenalizacionAbonadoCCDTO;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

@FacesConverter("es.gossan.converter.abonado.penalizacion")
public class PenalizacionAbonadoConverter implements Converter {

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        return null;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        StringBuilder svalue = null;
        SimpleDateFormat sdf = new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT);

        if (value != null) {
            if (value instanceof PenalizacionAbonadoCCDTO) {
                PenalizacionAbonadoCCDTO o = (PenalizacionAbonadoCCDTO) value;
                svalue = new StringBuilder();

                svalue.append(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_TXT_PERMANENCIA)).append(": ");
                GregorianCalendar gc = new GregorianCalendar();
                gc.setTime(o.getFecDesde());
                if (o.getPenalizacion().getIndTipo().intValue() == 0) {
                    // a los día se le resta uno xq son días completos desde el día de inicio.
                    gc.add(GregorianCalendar.DAY_OF_YEAR, o.getPenalizacion().getNumDuracion().intValue() - 1);
                } else {
                    gc.add(GregorianCalendar.MONTH, o.getPenalizacion().getNumDuracion().intValue());
                }
                svalue.append("<span class=\"alert-txt\">");
                svalue.append(sdf.format(gc.getTime()));
                svalue.append("</span>");

                svalue.append(" - ");
                svalue.append(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_TXT_PENALIZACION)).append(": ");

                if (o.getPenalizacion().getNumImporte() != null) {
                    svalue.append("<span class=\"alert-txt\">");
                    svalue.append(new DecimalFormat(DecimalNumberConverter.DEF_FORMATO).format(o.getPenalizacion().getNumImporte())).append("€ ");
                    svalue.append("</span>");
                }

                svalue.append(UtilsMessagesEnum.instance
                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_TIPO_IMPORTE + String.valueOf(o.getIndTipo().intValue())));

            }
        }
        return svalue != null ? svalue.toString() : null;
    }

}
