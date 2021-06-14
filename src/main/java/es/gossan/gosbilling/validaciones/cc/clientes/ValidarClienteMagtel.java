package es.gossan.gosbilling.validaciones.cc.clientes;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.bean.TipoIdentificacionEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.validaciones.cc.ValidarEntidades;

public class ValidarClienteMagtel extends ValidarClienteImpl implements ValidarEntidades<ClienteCCDTO> {

    @Override
    public void validar(ClienteCCDTO cliente) throws RuleException, BusinessException {
        super.validar(cliente);

        if (cliente != null) {

            if (cliente.getNacionalidad() == null || cliente.getNacionalidad().getId() == null) {
                // Es obligatorio indicar una nacionalidad
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_GENERICO_NACIONALIDAD));
            }

            if (cliente.getNacionalidad().getId().intValue() == 340) { // ESPAÑA
                if (TipoIdentificacionEnum.CIF.getValue() != cliente.getTipoIdentificador().getId().longValue()
                        && TipoIdentificacionEnum.DNI.getValue() != cliente.getTipoIdentificador().getId().longValue()
                        && TipoIdentificacionEnum.DNI_SIN_VALIDAR.getValue() != cliente.getTipoIdentificador().getId().longValue()
                        && TipoIdentificacionEnum.NIF.getValue() != cliente.getTipoIdentificador().getId().longValue()) {
                    // El identificador fiscal no es correcto para la nacionalidad seleccionada
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_GENERICO_NACIONALIDAD_IDFISCAL));
                }
            } else {// extranjero
                if (TipoIdentificacionEnum.CIF.getValue() == cliente.getTipoIdentificador().getId().longValue()
                        || TipoIdentificacionEnum.DNI.getValue() == cliente.getTipoIdentificador().getId().longValue()
                        || TipoIdentificacionEnum.DNI_SIN_VALIDAR.getValue() == cliente.getTipoIdentificador().getId().longValue()
                        || TipoIdentificacionEnum.NIF.getValue() == cliente.getTipoIdentificador().getId().longValue()) {
                    // El identificador fiscal no es correcto para la nacionalidad seleccionada
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_GENERICO_NACIONALIDAD_IDFISCAL));
                }
            }

        }

    }

}
