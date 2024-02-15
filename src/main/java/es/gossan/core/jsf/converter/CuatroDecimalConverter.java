package es.gossan.core.jsf.converter;

import jakarta.faces.convert.FacesConverter;

@FacesConverter("es.gossan.converter.cuatro.decimales")
public class CuatroDecimalConverter extends DecimalNumberConverter {

    public CuatroDecimalConverter() {
        super();
        setFormato("#0.0000");
    }
}
