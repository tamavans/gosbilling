/**
 * 
 */
package es.gossan.core.test.validator;

import javax.faces.validator.ValidatorException;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;

import es.gossan.core.jsf.validator.EmailValidator;

/**
 * @author jmsanchezmartagon
 * 
 */
public class TestMailValidator {

    private EmailValidator emailValidator;

    @Before
    public void initData() {
        emailValidator = new EmailValidator();
    }

    public String[] validEmailProvider() {
        return new String[] { "gossan@yahoo.com", "gossan-100@yahoo.com", "gossan.100@yahoo.com", "gossan111@gossan.com", "gossan-100@gossan.net",
                "gossan.100@gossan.com.au", "gossan@1.com", "gossan@gmail.com.com" };
    }

    public String[] invalidEmailProvider() {
        return new String[] { "gossan", "gossan@.com.my", "gossan123@gmail.a", "gossan123@.com", "gossan123@.com.com", ".gossan@gossan.com",
                "gossan()*@gmail.com", "gossan@%*.com", "gossan..2002@gmail.com", "gossan.@gmail.com", "gossan@gossan@gmail.com",
                "gossan@gmail.com.1a" };
    }

    @Test
    public void validEmailTest() {

        for (String temp : validEmailProvider()) {
            try {
                emailValidator.validate(null, null, temp);
            } catch (ValidatorException ve) {
                Assert.assertTrue(false);
            }
        }

    }

    @Test
    public void inValidEmailTest() {

        for (String temp : invalidEmailProvider()) {
            try {
                emailValidator.validate(null, null, temp);
                Assert.assertTrue(false);
            } catch (ValidatorException ve) {
                Assert.assertTrue(true);
            }
        }
    }
}
