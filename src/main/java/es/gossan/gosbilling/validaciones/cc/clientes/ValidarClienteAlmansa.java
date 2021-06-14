package es.gossan.gosbilling.validaciones.cc.clientes;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;

public class ValidarClienteAlmansa extends ValidarClienteImpl {

    // será obligatorio usar el getDAo por probleams de dependencias circular;
    @Override
    public void validar(ClienteCCDTO dto) throws RuleException, BusinessException {
        super.validar(dto);

        if (StringUtils.isBlank(dto.getTxtPasswordWeb())) {
            dto.setTxtPasswordWeb(UtilsEnum.instance.generarCadenaAleatoria(8));
        }

        if (dto.getId() != null && StringUtils.isBlank(dto.getTxtUsuarioWeb())) {
            dto.setTxtUsuarioWeb(dto.getTxtIndfiscal());
        }
    }

    @Override
    public void validarUsuarioWeb(ClienteCCDTO dto) throws RuleException, BusinessException {
        // NO quieren validarlo

    }

}
