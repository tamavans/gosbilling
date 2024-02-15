package es.gossan.gosbilling.direccion.cc.converter;

import java.text.DecimalFormat;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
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

        if (!StringUtils.isBlank(dto.getTxtCalle())) {
            result += dto.getTxtCalle().trim();// + END_TOKEN_CALLE;
        }

        String numero = generarNumero(dto);

        return result + (StringUtils.isBlank(numero) ? "" : END_TOKEN_CALLE + numero);
    }

    public static final String generarNumero(DireccionCCDTO dto) {
        String result = "";
        String auxToken = "";

        if (!StringUtils.isBlank(dto.getTxtNumero()) && !StringUtils.equalsIgnoreCase(dto.getTxtNumero(), "0")
                && !StringUtils.equalsIgnoreCase(dto.getTxtNumero(), "000")) {
            DecimalFormat df = new DecimalFormat("000");
            auxToken = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_NUM);
            try {
                result += (!StringUtils.isBlank(auxToken) ? " " + auxToken : " ") + df.format(Integer.parseInt(dto.getTxtNumero().trim()));
            } catch (Exception ex) {
                result += (!StringUtils.isBlank(auxToken) ? " " + auxToken : " ") + dto.getTxtNumero().trim();
            }
        }

        // añadimos el campo letra para meter el forraje
        if (!StringUtils.isBlank(dto.getTxtLetra())) {
            result += " " + dto.getTxtLetra().trim();
        }

        if (!StringUtils.isBlank(dto.getTxtBloque()) && !StringUtils.equalsIgnoreCase(dto.getTxtBloque(), "0")) {
            auxToken = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_BLQ);
            result += " " + (!StringUtils.isBlank(auxToken) ? auxToken : "") + dto.getTxtBloque().trim();
        }

        if (!StringUtils.isBlank(dto.getTxtEscalera()) && !StringUtils.equalsIgnoreCase(dto.getTxtEscalera(), "0")) {
            auxToken = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_ESC);
            result += " " + (!StringUtils.isBlank(auxToken) ? auxToken : "") + dto.getTxtEscalera().trim();
        }

        if (!StringUtils.isBlank(dto.getTxtPlanta()) && !StringUtils.equalsIgnoreCase(dto.getTxtPlanta(), "0")) {
            auxToken = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PIS);
            result += " " + dto.getTxtPlanta().trim() + (!StringUtils.isBlank(auxToken) ? auxToken : "");
        }

        if (!StringUtils.isBlank(dto.getTxtPuerta()) && !StringUtils.equalsIgnoreCase(dto.getTxtPuerta(), "0")) {
            auxToken = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PUE);
            result += " " + (!StringUtils.isBlank(auxToken) ? auxToken + " " : "") + dto.getTxtPuerta().trim();
        }

        // if (!StringUtils.isBlank(result)
        // && StringUtils.equalsIgnoreCase(result.substring(result.length() - END_TOKEN_CALLE.length()), END_TOKEN_CALLE)) {
        // result = result.substring(0, result.length() - END_TOKEN_CALLE.length());
        // }
        return result;
    }

}
