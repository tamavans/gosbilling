package es.gossan.core.jsf.converter;

import java.text.SimpleDateFormat;

import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

@FacesConverter("es.gossan.converter.periodos.converter")
public class PeriodosConverter implements Converter {

    private SimpleDateFormat sdf = new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT);

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        return value;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        String result = "";

        if (value instanceof PeriodosBIDTO) {
            if (value != null) {
                PeriodosBIDTO item = (PeriodosBIDTO) value;
                if (item.getCodCiclo() != null && item.getFecDesde() != null && item.getFecHasta() != null) {
                    result = formatoPeriodo(item);
                }
            }
        }
        return result;
    }

    public final String formatoPeriodo(PeriodosBIDTO item) {
        return UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGOS_EXTRA_CICLOS_PERIODOS, String.valueOf(item.getCodCiclo()),
                sdf.format(item.getFecDesde()), sdf.format(item.getFecHasta()));
    }
}
