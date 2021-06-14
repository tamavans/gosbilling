package es.gossan.gosbilling.validaciones.cc.clientes;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.validate.ValidateCCCIBAN;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;

public class ValidarClienteGranollers extends ValidarClienteImpl {

    private IFormaPagoCOBusiness formaPagoCOBusiness;

    // será obligatorio usar el getDAo por probleams de dependencias circular;
    @Override
    public void validar(ClienteCCDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getTxtPasswordWeb())) {
            dto.setTxtPasswordWeb(UtilsEnum.instance.generarCadenaAleatoria(8));
        }

        if (dto.getId() != null && StringUtils.isBlank(dto.getTxtUsuarioWeb())) {
            dto.setTxtUsuarioWeb(dto.getTxtIndfiscal());
        }

        if (!StringUtils.isBlank(dto.getTxtNumformatopago()) && (ValidateCCCIBAN.instance.validarIBAN(dto.getTxtNumformatopago())
                || ValidateCCCIBAN.instance.validarCCCC(dto.getTxtNumformatopago()))) {
            FormaPagoCODTO fp = formaPagoCOBusiness.findById(dto.getFormapago());
            if (fp.getCodN19() == null || fp.getCodN19().intValue() <= 0)
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_FORMAPAGO_IBAN));
        }

        super.validar(dto);
    }

    public IFormaPagoCOBusiness getFormaPagoCOBusiness() {
        return formaPagoCOBusiness;
    }

    public void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

}
