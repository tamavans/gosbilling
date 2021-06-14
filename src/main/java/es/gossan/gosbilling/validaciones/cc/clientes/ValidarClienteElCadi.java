package es.gossan.gosbilling.validaciones.cc.clientes;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.validaciones.cc.ValidarEntidades;

public class ValidarClienteElCadi extends ValidarClienteImpl implements ValidarEntidades<ClienteCCDTO> {

    @Override
    public void validar(ClienteCCDTO cliente) throws RuleException, BusinessException {
        super.validar(cliente);

        if (StringUtils.isBlank(cliente.getTxtPasswordWeb())) {
            cliente.setTxtPasswordWeb(UtilsEnum.instance.generarCadenaAleatoria(12));
        }

        if (cliente.getId() != null && StringUtils.isBlank(cliente.getTxtUsuarioWeb())) {
            cliente.setTxtUsuarioWeb(String.valueOf(cliente.getId()));
        }
    }

}
