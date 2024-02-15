package es.gossan.gosbilling.direccion.cc.converter;

import es.gossan.services.dto.telefonia.fijo.AltaLineaFijaAireDTO;
import es.gossan.services.dto.telefonia.fijo.ConsultaPortabilidadDTO;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

@FacesConverter("es.gossan.converter.aire.portabilidad.fijo.DireccionConv")
public class AIREPortabilidadFijoDireccionCCConverter implements Converter {

    private static final String END_TOKEN_CALLE = ",";

    public AIREPortabilidadFijoDireccionCCConverter() {
    }

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        return null;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        String result = "";
        if (value instanceof ConsultaPortabilidadDTO) {
            ConsultaPortabilidadDTO dto = null;
            dto = (ConsultaPortabilidadDTO) value;
            result += dto.getDireccion();
            result += " <br />" + dto.getCodigoPostal() + END_TOKEN_CALLE + " " + dto.getPoblacion();
        } else {
            if (value instanceof AltaLineaFijaAireDTO) {
                AltaLineaFijaAireDTO dto = (AltaLineaFijaAireDTO) value;
                result += dto.getDireccion();
                result += END_TOKEN_CALLE + dto.getCp() + END_TOKEN_CALLE + " " + dto.getPoblacion();
            } else {
                result = value.toString();
            }
        }
        return result;
    }

}
