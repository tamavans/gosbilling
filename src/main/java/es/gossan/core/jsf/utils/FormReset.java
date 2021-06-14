package es.gossan.core.jsf.utils;

import java.util.Iterator;

import javax.faces.component.EditableValueHolder;
import javax.faces.component.UIComponent;
import javax.faces.component.UIForm;
import javax.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;

public enum FormReset {
    instance;

    public void cleanFields(ActionEvent event) {

        UIComponent form = findParentForm(event.getComponent());
        if (form != null) {
            clearComponentHierarchy(form);
        }
    }

    public void cleanFields(ActionEvent event, String name) {

        UIComponent form = findParentForm(event.getComponent());
        if (form != null) {
            clearComponentHierarchy(form, name);
        }
    }

    private UIComponent findParentForm(UIComponent component) {
        for (UIComponent parent = component; parent != null; parent = parent.getParent()) {
            if (parent instanceof UIForm) {
                return parent;
            }
        }
        return null;
    }

    private void clearComponentHierarchy(UIComponent pComponent) {
        if (pComponent.isRendered()) {
            if (pComponent instanceof EditableValueHolder) {
                EditableValueHolder editableValueHolder = (EditableValueHolder) pComponent;
                editableValueHolder.setSubmittedValue(null);
                editableValueHolder.setValue(null);
                editableValueHolder.setLocalValueSet(false);
                editableValueHolder.setValid(true);
            }
            for (Iterator<UIComponent> iterator = pComponent.getFacetsAndChildren(); iterator.hasNext();) {
                clearComponentHierarchy(iterator.next());
            }
        }
    }

    private void clearComponentHierarchy(UIComponent pComponent, String name) {
        if (pComponent.isRendered()) {
            if (pComponent instanceof EditableValueHolder) {
                if (StringUtils.equalsIgnoreCase(pComponent.getId(), name)) {
                    EditableValueHolder editableValueHolder = (EditableValueHolder) pComponent;

                    editableValueHolder.setSubmittedValue(null);
                    editableValueHolder.setValue(null);
                    editableValueHolder.setLocalValueSet(false);
                    editableValueHolder.setValid(true);
                }
            }
            for (Iterator<UIComponent> iterator = pComponent.getFacetsAndChildren(); iterator.hasNext();) {
                clearComponentHierarchy(iterator.next(), name);
            }
        }
    }
}
