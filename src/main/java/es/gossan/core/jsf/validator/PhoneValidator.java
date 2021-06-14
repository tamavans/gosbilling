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
