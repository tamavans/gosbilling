package es.gossan.gosbilling.validaciones.cc.clientes;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.validaciones.cc.ValidarEntidades;

public class ValidarClientePolaris extends ValidarClienteImpl implements ValidarEntidades<ClienteCCDTO> {

    @Override
    public void validar(ClienteCCDTO cliente) throws RuleException {
        if (!StringUtils.equals("0", cliente.getNumDiasvenc())) {
            Long valor = null;
            try {
                valor = super.getDao().validarPLOTPolaris(cliente);
                if (valor != null && valor.longValue() > 0) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_POLARIS_PLOT_UNICA));
                }
            } catch (Exception e) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_POLARIS_PLOT_UNICA),
                        new BusinessException(UtilsEnum.instance.toStringObject(cliente), e)); // para q envie el mail.
            }
        }
    }

}
