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

@FacesValidator("es.gossan.validator.phone")
public class PhoneValidator implements Validator {

    private static final String TYPE_FAX = "FAX";

    @Override
    public void validate(FacesContext context, UIComponent component, Object value) throws ValidatorException {

        String phone = (String) value;

        if (!StringUtils.isBlank(phone)) {
            phone = phone.trim();
            if (StringUtils.contains(phone, "+")) {
                if ("+".equalsIgnoreCase(String.valueOf(phone.charAt(0)))) {

                    phone = phone.substring(1).replace(" ", StringUtils.EMPTY);
                } else {
                    if (component.getAttributes().containsKey(TYPE_FAX)) {
                        throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_FAX)));
                    } else {
                        throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_PHONE)));
                    }
                }

            } else {
                phone = phone.replace(" ", StringUtils.EMPTY);
            }
            try {
                Long.parseLong(phone);
            } catch (NumberFormatException nfe) {
                if (component.getAttributes().containsKey(TYPE_FAX)) {
                    throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_FAX)), nfe);
                } else {
                    throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_PHONE)), nfe);
                }
            }
        }

    }
}
