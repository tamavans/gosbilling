package es.gossan.gosbilling.almacen.cc.converter;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

import org.apache.commons.lang3.StringUtils;

import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;

@FacesConverter("es.gossan.gosbilling.converter.articulo.nombre")
public class ArticuloNameConverter implements Converter {

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        return null;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        String digest = null;
        IVArticulosCCDTO articulo = null;

        if (value instanceof IVArticulosCCDTO) {
            articulo = (IVArticulosCCDTO) value;

            if (articulo != null) {

                if (!StringUtils.isBlank(articulo.getName())) {
                    digest = articulo.getName();
                }

                if (!StringUtils.isBlank(articulo.getTxtMarca())) {
                    if (StringUtils.isBlank(digest)) {
                        digest = articulo.getTxtMarca();
                    } else {
                        digest += " - " + articulo.getTxtMarca();
                    }
                }

                if (!StringUtils.isBlank(articulo.getTxtModelo())) {
                    if (StringUtils.isBlank(digest)) {
                        digest = articulo.getTxtModelo();
                    } else {
                        digest += " - " + articulo.getTxtModelo();
                    }
                }
            }

        }
        return digest;
    }

}
