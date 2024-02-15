package es.gossan.core.jsf.validator;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.Validator;
import jakarta.faces.validator.ValidatorException;

@FacesValidator("es.gossan.validator.decimal")
public class DecimalValidator implements Validator {

    @Override
    public void validate(FacesContext context, UIComponent component, Object value) throws ValidatorException {
        String num = ((String) value);
        if (!StringUtils.isBlank(num)) {
            if (StringUtils.contains(num, ".")) {
                throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.DECIMAL_CONVERTER_ERROR)));
            }
            try {
                Double.parseDouble(num.replaceAll(",", "."));
            } catch (Exception e) {
                throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.DECIMAL_CONVERTER_ERROR)));
            }
        }
    }

}
