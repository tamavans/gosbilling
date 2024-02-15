package es.gossan.core.jsf.converter;

import jakarta.faces.convert.FacesConverter;

@FacesConverter("es.gossan.converter.cinco.decimales")
public class FineDecimalConverter extends DecimalNumberConverter {

    public static final String DEF_FORMATO_CONCEPTOS = "#0.00000";

    public FineDecimalConverter() {
        super();
        setFormato(DEF_FORMATO_CONCEPTOS);
    }
}
