package es.gossan.gosbilling.almacen.cc.converter;

import org.apache.commons.lang3.StringUtils;

import es.gossan.gosbilling.almacen.cc.dto.IVStocksAtributosCCDTO;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

@FacesConverter("es.gossan.converter.IVStocksAtributosCCDTO")
public class IVStocksAtributosConverter implements Converter {

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        IVStocksAtributosCCDTO vIVStocksAtributosCCDTO = null;

        if (!StringUtils.isBlank(value)) {

            String[] vElementos = value.trim().split("#");

            if (vElementos != null) {
                vIVStocksAtributosCCDTO = new IVStocksAtributosCCDTO();

                switch (vElementos.length) {
                    case 1:
                        vIVStocksAtributosCCDTO.setTxtAtributo(vElementos[0].trim());
                        break;
                    default:
                        vIVStocksAtributosCCDTO = null;
                        break;
                }

            }
        }
        return vIVStocksAtributosCCDTO;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        IVStocksAtributosCCDTO vIVStocksAtributosCCDTO = null;
        String hash = null;
        if (value != null && value instanceof IVStocksAtributosCCDTO) {
            vIVStocksAtributosCCDTO = (IVStocksAtributosCCDTO) value;
            if (!StringUtils.isBlank(vIVStocksAtributosCCDTO.getTxtAtributo())) {
                hash = vIVStocksAtributosCCDTO.getTxtAtributo();
            }
        }
        return hash;
    }

}
