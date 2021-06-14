package es.gossan.gosbilling.query.ge.bean;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

public enum ParserQueryEnum {
    instance;

    public List<String> getSelectFields(String query) {

        if (!StringUtils.isBlank(query) && query.trim().length() > 6) {
            query = query.trim();
            if (StringUtils.equalsIgnoreCase(query.substring(0, 6), "SELECT")) {
                // int pos = query.replaceAll("{blank}|^[FROM]$|{blank}", "#####").indexOf("#####");
                int pos = query.toUpperCase().replaceAll("(\\p{Blank}|\n)FROM(\\p{Blank}|\n)", "#####").indexOf("#####");
                if (pos > 0) {
                    String[] sfield = query.substring(6, pos).split(",");
                    List<String> values = new ArrayList<String>();
                    for (String item : sfield) {
                        if (!StringUtils.isBlank(item)) {
                            values.add(processField(item));
                        }
                    }
                    return values;
                }
            }
        }
        return null;
    }

    public boolean tieneSelect(String query) {
        if (!StringUtils.isBlank(query) && query.trim().length() > 6) {
            query = query.trim();
            return StringUtils.equalsIgnoreCase(query.substring(0, 6), "SELECT");
        }
        return false;
    }

    public boolean tieneFrom(String query) {
        if (!StringUtils.isBlank(query) && query.trim().length() > 6) {
            return query.toUpperCase().replaceAll("(\\p{Blank}|\n)FROM(\\p{Blank}|\n)", "#####").indexOf("#####") > 0;
        }
        return false;
    }

    public boolean tieneSelectAsterico(String query) {
        if (!StringUtils.isBlank(query) && query.trim().length() > 6) {
            query = query.trim();
            if (StringUtils.equalsIgnoreCase(query.substring(0, 6), "SELECT")) {
                // int pos = query.replaceAll("{blank}|^[FROM]$|{blank}", "#####").indexOf("#####");
                int pos = query.toUpperCase().replaceAll("(\\p{Blank}|\n)FROM(\\p{Blank}|\n)", "#####").indexOf("#####");
                if (pos > 0) {
                    return query.substring(6, pos).replace(" ", "").toUpperCase().indexOf("SELECT*") > 0;
                }
            }
        }
        return false;
    }

    public ClaseQueryEnum getClaseQuery(String query) {
        if (!StringUtils.isBlank(query) && query.trim().length() > 6) {
            query = query.trim();
            query = query.substring(0, 6);

            if (StringUtils.equalsIgnoreCase(query, "INSERT")) {
                return ClaseQueryEnum.INSERT;
            } else {
                if (StringUtils.equalsIgnoreCase(query, "UPDATE")) {
                    return ClaseQueryEnum.UPDATE;
                } else {
                    if (StringUtils.equalsIgnoreCase(query, "DELETE")) {
                        return ClaseQueryEnum.DELETE;
                    } else {
                        if (StringUtils.equalsIgnoreCase(query, "SELECT")) {
                            return ClaseQueryEnum.SELECT;
                        }
                    }
                }
            }
        }
        return null;
    }

    private String processField(String dirtyField) {
        int pos = dirtyField.toUpperCase().replaceAll("(\\p{Blank}|\n)AS(\\p{Blank}|\n)", "#####").indexOf("#####");
        if (pos > 0) {
            return dirtyField.substring(pos + 3).replaceAll("\"|'", "").trim();
        }
        String[] alias = dirtyField.trim().split("(\\p{Blank}|\n)");
        if ("\"".equals(alias[alias.length - 1].substring(0, 1)) || "'".equals(alias[alias.length - 1].substring(0, 1))) {
            return alias[alias.length - 1].replaceAll("\"|'", "").trim();
        }
        return alias[alias.length - 1];
    }

}
