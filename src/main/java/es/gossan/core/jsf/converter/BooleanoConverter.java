package es.gossan.core.jsf.converter;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;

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
