package es.gossan.core.utils;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

public enum CSVLine {

    reader;

    private char COMILLA_SIMPLE = '\'';
    private char COMILLA_DOBLE = '"';

    public String[] match(String line, Character tokenSep) {
        return match(line, tokenSep, 10);
    }

    public String[] match(String line, Character tokenSep, int size) {

        if (StringUtils.isBlank(line)) {
            return null;
        }

        if (tokenSep == null) {
            return new String[] { line };
        }

        List<String> list = new ArrayList<>(size);
        StringBuilder token = new StringBuilder();
        int estado = 0;
        for (char c : line.toCharArray()) {
            if (estado == 0 && tokenSep.equals(c)) {
                list.add(token.toString());
                token = new StringBuilder();
            } else {
                if (COMILLA_SIMPLE == c) {
                    if (estado == 0 && token.length() == 0) {
                        estado = 1;
                    } else {
                        if (estado == 1) {
                            estado = 0;
                        } else {
                            token.append(c);
                        }
                    }
                } else {
                    if (COMILLA_DOBLE == c) {
                        if (estado == 0 && token.length() == 0) {
                            estado = 2;
                        } else {
                            if (estado == 2) {
                                estado = 0;
                            } else {
                                token.append(c);
                            }
                        }
                    } else {
                        token.append(c);
                    }
                }
            }
        }
        list.add(token.toString());

        return list.toArray(new String[list.size()]);
    }

}
