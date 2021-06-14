package es.gossan.core.jsf.validator;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;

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
