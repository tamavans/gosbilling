package es.gossan.gosbilling.direccion.cc.converter;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

@FacesConverter("es.gossan.converter.DetalleClienteCC")
public class DetailClienteCCConverter implements Converter<ClienteCCDTO> {

    private static final Logger logger = Logger.getLogger(DetailClienteCCConverter.class);

    @Override
    public ClienteCCDTO getAsObject(FacesContext context, UIComponent component, String value) {
        return null;
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, ClienteCCDTO cliente) {
        String resultado = StringUtils.EMPTY;

        try {
            if (cliente != null) {
                resultado += UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GOSSEARCH_CIF) + ": " + cliente.getTxtIndfiscal();

                if (cliente.getDireccion() != null && !StringUtils.isBlank(cliente.getDireccion().getTxtFormatoCalle())) {
                    resultado += " - DIR: " + cliente.getDireccion().getTxtFormatoCalle() + " ";
                    if (!StringUtils.isBlank(cliente.getDireccion().getCodPostal())) {
                        resultado += " (" + cliente.getDireccion().getCodPostal() + " )";
                    }
                    resultado += " \n";
                }

                if (!StringUtils.isBlank(cliente.getTxtNumtelf1()) || !StringUtils.isBlank(cliente.getTxtNumtelf2())) {
                    resultado += ", " + UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GOSSEARCH_TELEFONO) + ": "
                            + (StringUtils.isBlank(cliente.getTxtNumtelf1()) ? "" : cliente.getTxtNumtelf1());
                    resultado += (StringUtils.isBlank(cliente.getTxtNumtelf1()) ? "" : "; ")
                            + (StringUtils.isBlank(cliente.getTxtNumtelf2()) ? "" : cliente.getTxtNumtelf2());
                }

                if (!StringUtils.isBlank(cliente.getTxtNumfax())) {
                    resultado += ", " + UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GOSSEARCH_FAX) + ": "
                            + cliente.getTxtNumfax();
                }

                if (!StringUtils.isBlank(cliente.getTxtEmail())) {
                    resultado += ", " + UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GOSSEARCH_EMAIL) + ": "
                            + cliente.getTxtEmail();
                }

                if (!StringUtils.isBlank(cliente.getTxtObservaciones())) {
                    resultado += "\n" + UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GOSSEARCH_OBSERV) + ": ";

                    if (cliente.getTxtObservaciones().length() <= 200) {
                        resultado += cliente.getTxtObservaciones();
                    } else {
                        String txtObservacionesSubString = cliente.getTxtObservaciones().substring(0, 200);

                        if (txtObservacionesSubString.contains(" ")) {
                            resultado += txtObservacionesSubString.substring(0, txtObservacionesSubString.lastIndexOf(" ")) + "...";
                        } else {
                            resultado += txtObservacionesSubString + "...";
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);

            if (!resultado.isEmpty())
                resultado += "\n" + UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FAIL);

            resultado += UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FAIL);
        }

        return resultado;
    }
}
