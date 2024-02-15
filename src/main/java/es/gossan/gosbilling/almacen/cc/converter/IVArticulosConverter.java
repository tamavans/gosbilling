package es.gossan.gosbilling.almacen.cc.converter;

import org.apache.commons.lang3.StringUtils;

import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

@FacesConverter("es.gossan.converter.IVArticulosConverter")
public class IVArticulosConverter implements Converter {

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        IVArticulosCCDTO vArticulo = null;

        if (!StringUtils.isBlank(value)) {

            String[] vElementos = value.trim().split("#");

            if (vElementos != null) {
                vArticulo = new IVArticulosCCDTO();

                switch (vElementos.length) {
                    case 5:
                        vArticulo.setNumAtributos(Long.parseLong(vElementos[4].trim()));
                    case 4:
                        vArticulo.setTxtModelo(vElementos[3].trim());
                    case 3:
                        vArticulo.setTxtMarca(vElementos[2].trim());
                    case 2:
                        vArticulo.setName(vElementos[1].trim());
                    case 1:
                        vArticulo.setId(Long.parseLong(vElementos[0].trim()));
                        break;
                    default:
                        vArticulo = null;
                }

            }
        }
        return vArticulo;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        IVArticulosCCDTO vArticulo = null;

        String vHash = "";

        if (value != null && value instanceof IVArticulosCCDTO) {

            vArticulo = (IVArticulosCCDTO) value;

            if (vArticulo != null && vArticulo.getId() != null && !StringUtils.isBlank(vArticulo.getName())) {

                vHash = String.valueOf(vArticulo.getId()) + "#" + vArticulo.getName();

                if (!StringUtils.isBlank(vArticulo.getTxtMarca())) {
                    vHash += "#" + vArticulo.getTxtMarca();
                }

                if (!StringUtils.isBlank(vArticulo.getTxtModelo())) {
                    vHash += "#" + vArticulo.getTxtModelo();
                }

                if (vArticulo.getNumAtributos() != null) {
                    vHash += "#" + String.valueOf(vArticulo.getNumAtributos());
                }
            }
        }
        return vHash;
    }

}
