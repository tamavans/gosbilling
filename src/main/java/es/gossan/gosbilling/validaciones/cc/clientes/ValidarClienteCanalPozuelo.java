package es.gossan.gosbilling.validaciones.cc.clientes;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.validaciones.cc.ValidarEntidades;

public class ValidarClienteCanalPozuelo extends ValidarClienteImpl implements ValidarEntidades<ClienteCCDTO> {

    @Override
    public void validar(ClienteCCDTO cliente) throws RuleException, BusinessException {
        if (cliente != null) {
            // Validación num dias vencimiento
            if (StringUtils.isBlank(cliente.getNumDiasvenc())) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_GENERICO_NDVENC));
            }

            validarUsuarioWeb(cliente);
        }

    }

}
