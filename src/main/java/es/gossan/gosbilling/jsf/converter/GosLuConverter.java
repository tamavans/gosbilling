package es.gossan.gosbilling.jsf.converter;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

import org.apache.commons.lang3.StringUtils;

import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.lucene.dto.GosLuceneDataDTO;

@FacesConverter("es.gossan.converter.goslucen")
public class GosLuConverter implements Converter {

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        GosLuceneDataDTO data = null;
        if (!StringUtils.isBlank(value)) {
            String[] elementos = value.trim().split("#");

            if (elementos != null) { // almenos codigo y nombre
                data = new GosLuceneDataDTO();
                data.setCliente(new ClienteCCDTO());

                switch (elementos.length) {
                    case 4:
                        data.getCliente().setTxtLastApellido(elementos[3].trim());
                    case 3:
                        data.getCliente().setTxtApellido(elementos[2].trim());
                    case 2:
                        data.getCliente().setId(Long.parseLong(elementos[0].trim()));
                        data.getCliente().setTxtNombre(elementos[1].trim());
                        break;
                    default:
                        data = null;
                }

            }
        }
        return data;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        GosLuceneDataDTO data = null;
        String cadena = "";
        if (value != null && value instanceof GosLuceneDataDTO) {
            data = (GosLuceneDataDTO) value;
            if (data.getCliente() != null && data.getCliente().getId() != null && !StringUtils.isBlank(data.getCliente().getTxtNombre())) {
                cadena = String.valueOf(data.getCliente().getId()) + "#" + data.getCliente().getTxtNombre();
                if (!StringUtils.isBlank(data.getCliente().getTxtApellido())) {
                    cadena += "#" + data.getCliente().getTxtApellido();
                }
                if (!StringUtils.isBlank(data.getCliente().getTxtLastApellido())) {
                    cadena += "#" + data.getCliente().getTxtLastApellido();
                }
            }
        }
        return cadena;
    }

}
