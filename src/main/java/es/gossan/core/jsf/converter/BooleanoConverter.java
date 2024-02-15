package es.gossan.core.jsf.converter;

import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

@FacesConverter("es.gossan.converter.booleano")
public class BooleanoConverter implements Converter {

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        return UtilsEnum.instance.esConfirmacionPositiva(value);
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        String label = null;

        if (value instanceof Boolean) {
            if (value.equals(Boolean.TRUE)) {
                return UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_SI);
            } else {
                return UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_NO);
            }
        }

        return label;
    }

}
