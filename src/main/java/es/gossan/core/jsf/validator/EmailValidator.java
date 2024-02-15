/**
 * 
 */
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

/**
 * @author jmsanchezmartagon
 * 
 */
@FacesValidator("es.gossan.validator.email")
public class EmailValidator implements Validator {

    public static String MAIL_TOKEN_COMA = ",";
    public static String MAIL_TOKEN_PTCOMA = ";";

    // private static final String EMAIL_PATTERN = "^[_A-Za-z0-9-]+(\\.[_A-Za-z0-9-]+)*@[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";

    public static final EmailValidator getInstance() {
        return new EmailValidator();
    }

    @Override
    public void validate(FacesContext context, UIComponent component, Object value) throws ValidatorException {
        String[] mails = null;

        if (value != null && value instanceof String && !StringUtils.isBlank((String) value)) {
            mails = StringUtils.split(StringUtils.replace((String) value, MAIL_TOKEN_COMA, MAIL_TOKEN_PTCOMA), MAIL_TOKEN_PTCOMA);
            if (mails != null && mails.length > 0) {
                for (String email : mails) {
                    if (!validarMail(StringUtils.trim(email))) {
                        throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_MAIL, email)));
                    }
                }
            }
        }
    }

    /*
     * @Override public void validate(FacesContext context, UIComponent component, Object value) throws ValidatorException { String[] mails = null;
     * 
     * if (value != null && value instanceof String && !StringUtils.isBlank((String) value)) { mails = ((String) value).split(";"); if (mails != null
     * && mails.length > 0) { for (String email : mails) { Matcher matcher = Pattern.compile(EMAIL_PATTERN).matcher(StringUtils.trim(email)); if
     * (!matcher.matches()) { throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
     * UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_MAIL, email))); } } } } }
     */
    public boolean validarMail(String mail) {
        return org.apache.commons.validator.routines.EmailValidator.getInstance().isValid(StringUtils.trim(mail));
    }

}
