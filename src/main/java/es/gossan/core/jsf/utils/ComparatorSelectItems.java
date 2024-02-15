package es.gossan.core.jsf.utils;

import java.util.Comparator;

import org.apache.commons.lang3.StringUtils;

import jakarta.faces.model.SelectItem;

public enum ComparatorSelectItems implements Comparator<SelectItem> {
    instance;

    @Override
    public int compare(SelectItem o1, SelectItem o2) {
        if (o1 == null && o2 != null) {
            return -1;
        }

        if (o1 != null && o2 == null) {
            return 1;
        }

        if (o1 == null && o2 == null) {
            return 0;
        }

        if (StringUtils.isBlank(o1.getLabel()) && !StringUtils.isBlank(o2.getLabel())) {
            return -1;
        }
        if (!StringUtils.isBlank(o1.getLabel()) && StringUtils.isBlank(o2.getLabel())) {
            return 1;
        }

        if (StringUtils.isBlank(o1.getLabel()) && StringUtils.isBlank(o2.getLabel())) {
            return 0;
        }
        return StringUtils.trim(o1.getLabel()).compareTo(StringUtils.trim(o2.getLabel()));
    }

}
