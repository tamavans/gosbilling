package es.gossan.gosbilling.validaciones.cc.clientes;

import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.validaciones.cc.ValidarEntidades;

public class ValidarClientePilas extends ValidarClienteImpl implements ValidarEntidades<ClienteCCDTO> {

    @Override
    void validarFromaPago(ClienteCCDTO cliente) throws RuleException {
        // No quieren validar forma de pago
    }

}
