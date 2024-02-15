package es.gossan.core.test.validator;

import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.el.ValueBinding;
import jakarta.faces.event.AbortProcessingException;
import jakarta.faces.event.FacesEvent;
import jakarta.faces.event.FacesListener;
import jakarta.faces.render.Renderer;
import jakarta.faces.validator.ValidatorException;

import org.junit.Assert;

import es.gossan.core.jsf.validator.PhoneValidator;

public class TestPhoneValidator {

    private PhoneValidator phoneValidator;

    // @Before
    public void initData() {
        phoneValidator = new PhoneValidator();
    }

    public String[] validPhoneNumberProvider() {
        return new String[] { "123456789", "999 999 999", "+34 998 888 222", "   +34 998 888 222" };
    }

    public String[] invalidPhoneNumberProvider() {
        return new String[] { "+ +123456789", "999+999 999", " asdf 998 888 222" };

    }

    // @Test
    public void validPhoneNumberTest() {

        for (String temp : validPhoneNumberProvider()) {
            try {
                phoneValidator.validate(FacesContext.getCurrentInstance(), createUIComponent(), temp);
            } catch (ValidatorException ve) {
                Assert.assertTrue(false);
            }
        }

    }

    // @Test
    public void inValidPhoneNumberTest() {

        for (String temp : invalidPhoneNumberProvider()) {
            try {
                phoneValidator.validate(FacesContext.getCurrentInstance(), createUIComponent(), temp);
                Assert.assertTrue(false);
            } catch (ValidatorException ve) {
                Assert.assertTrue(true);
            }
        }
    }

    // @Test
    public void validPhoneNumberFaxTest() {

        UIComponent comp = null;
        for (String temp : validPhoneNumberProvider()) {
            try {
                comp = createUIComponent();
                comp.getAttributes().put("FAX", "YES");
                phoneValidator.validate(FacesContext.getCurrentInstance(), comp, temp);
            } catch (ValidatorException ve) {
                Assert.assertTrue(false);
            }
        }

    }

    // @Test
    public void inValidPhoneNumberFaxTest() {

        UIComponent comp = null;
        for (String temp : invalidPhoneNumberProvider()) {
            try {

                comp = createUIComponent();
                comp.getAttributes().put("FAX", "YES");
                phoneValidator.validate(FacesContext.getCurrentInstance(), comp, temp);
                Assert.assertTrue(false);
            } catch (ValidatorException ve) {
                Assert.assertTrue(true);
            }
        }
    }

    /**
     * @return
     */
    private UIComponent createUIComponent() {
        return new UIComponent() {

            private HashMap<String, Object> atributt = new HashMap<String, Object>();

            @Override
            public void setTransient(boolean newTransientValue) {

            }

            @Override
            public Object saveState(FacesContext context) {

                return null;
            }

            @Override
            public void restoreState(FacesContext context, Object state) {

            }

            @Override
            public boolean isTransient() {

                return false;
            }

            @Override
            public void setValueBinding(String name, ValueBinding binding) {

            }

            @Override
            public void setRendererType(String rendererType) {

            }

            @Override
            public void setRendered(boolean rendered) {

            }

            @Override
            public void setParent(UIComponent parent) {

            }

            @Override
            public void setId(String id) {

            }

            @Override
            protected void removeFacesListener(FacesListener listener) {

            }

            @Override
            public void queueEvent(FacesEvent event) {

            }

            @Override
            public void processValidators(FacesContext context) {

            }

            @Override
            public void processUpdates(FacesContext context) {

            }

            @Override
            public Object processSaveState(FacesContext context) {

                return null;
            }

            @Override
            public void processRestoreState(FacesContext context, Object state) {

            }

            @Override
            public void processDecodes(FacesContext context) {

            }

            @Override
            public boolean isRendered() {

                return false;
            }

            @Override
            public ValueBinding getValueBinding(String name) {

                return null;
            }

            @Override
            public boolean getRendersChildren() {

                return false;
            }

            @Override
            public String getRendererType() {

                return null;
            }

            @Override
            protected Renderer getRenderer(FacesContext context) {

                return null;
            }

            @Override
            public UIComponent getParent() {

                return null;
            }

            @Override
            public String getId() {

                return null;
            }

            @Override
            public String getFamily() {

                return null;
            }

            @Override
            public Iterator<UIComponent> getFacetsAndChildren() {

                return null;
            }

            @Override
            public Map<String, UIComponent> getFacets() {

                return null;
            }

            @Override
            public UIComponent getFacet(String name) {

                return null;
            }

            @Override
            protected FacesListener[] getFacesListeners(Class clazz) {

                return null;
            }

            @Override
            protected FacesContext getFacesContext() {

                return null;
            }

            @Override
            public String getClientId(FacesContext context) {

                return null;
            }

            @Override
            public List<UIComponent> getChildren() {

                return null;
            }

            @Override
            public int getChildCount() {

                return 0;
            }

            @Override
            public Map<String, Object> getAttributes() {

                return atributt;
            }

            @Override
            public UIComponent findComponent(String expr) {

                return null;
            }

            @Override
            public void encodeEnd(FacesContext context) throws IOException {

            }

            @Override
            public void encodeChildren(FacesContext context) throws IOException {

            }

            @Override
            public void encodeBegin(FacesContext context) throws IOException {

            }

            @Override
            public void decode(FacesContext context) {

            }

            @Override
            public void broadcast(FacesEvent event) throws AbortProcessingException {

            }

            @Override
            protected void addFacesListener(FacesListener listener) {

            }
        };
    }
}
