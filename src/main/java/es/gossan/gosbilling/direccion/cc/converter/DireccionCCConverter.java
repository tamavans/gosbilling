package es.gossan.gosbilling.direccion.cc.converter;

import org.apache.commons.lang3.StringUtils;

import es.gossan.gosbilling.direccion.cc.business.DireccionCCBusiness;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

@FacesConverter("es.gossan.converter.DireccionCC")
public class DireccionCCConverter implements Converter {

    private static final String END_TOKEN_CALLE = ",";

    private boolean mosrtarSoloCalle = false;

    public DireccionCCConverter() {
    }

    public DireccionCCConverter(boolean mostrarSoloCalle) {
        this.mosrtarSoloCalle = mostrarSoloCalle;
    }

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        // TODO Pendiente de implementar
        return null;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        String result = "";
        DireccionCCDTO dto = null;
        if (value instanceof DireccionCCDTO) {
            dto = (DireccionCCDTO) value;
            if (dto.getLocalidad() != null && dto.getLocalidad().getId() != null && dto.getLocalidad().getId().longValue() > 0) {

                result = generarCalle(dto);

                if (!mosrtarSoloCalle) {
                    if (!StringUtils.isBlank(dto.getCodPostal())) {
                        result += " \n" + dto.getCodPostal().trim();
                    }

                    if (!StringUtils.isBlank(dto.getLocalidad().getName())) {
                        result += " " + dto.getLocalidad().getName().trim();
                    }

                    if (dto.getLocalidad().getProvinciaGEDTO() != null && !StringUtils.isBlank(dto.getLocalidad().getProvinciaGEDTO().getName())) {
                        result += " (" + dto.getLocalidad().getProvinciaGEDTO().getName().trim() + ")";
                    }
                }

            }
        } else {
            result = value.toString();
        }
        return result;
    }

    /**
     * @param result
     * @param dto
     * @return
     */
    public static final String generarCalle(DireccionCCDTO dto) {
        String result = "";

        if (dto.getTipoCalle() != null && !StringUtils.isBlank(dto.getTipoCalle().getName())) {
            result += dto.getTipoCalle().getName() + " ";
        }

        return result + DireccionCCBusiness.generaCalle(dto);
        }

    public static final String generarNumero(DireccionCCDTO dto) {
        return DireccionCCBusiness.generaNumero(dto);
            }

        }
