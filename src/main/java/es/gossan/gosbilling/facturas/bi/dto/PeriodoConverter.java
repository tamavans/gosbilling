package es.gossan.gosbilling.facturas.bi.dto;

import java.text.SimpleDateFormat;

import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

@FacesConverter("es.gossan.gosbilling.converter.periodo.nombre")
public class PeriodoConverter implements Converter {

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        return null;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        String name = null;
        PeriodosBIDTO periodos = null;
        if (value != null && value instanceof PeriodosBIDTO) {
            periodos = (PeriodosBIDTO) value;
            if (periodos.getCodCiclo() != null && periodos.getFecDesde() != null && periodos.getFecHasta() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT));
                name = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_CORE_GENERIC_CICLO_PERIODO,
                        String.valueOf(periodos.getCodCiclo()), sdf.format(periodos.getFecDesde()), sdf.format(periodos.getFecHasta()));
            }
        }
        return name;
    }

}
