package es.gossan.gosbilling.validaciones.cc.abonado;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.validate.ValidateCCCIBAN;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.validaciones.cc.ValidarEntidades;

public class ValidarAbonadoAlmansa implements ValidarEntidades<AbonadosCCDTO> {

    private long PAQUETE_TELEFONIA = 35;
    private long FORMA_PAGO_TRANSFERENCIA = 3;

    @Override
    public void validar(AbonadosCCDTO dto) throws RuleException {
        validarPaqueteConPlanTarifario(dto);

        if ((UtilsEnum.instance.esTelefonoFijo(dto.getTxtTerminal()) || UtilsEnum.instance.esTelefonoMovil(dto.getTxtTerminal()))
                && dto.getCliente().getFormapago().getId() != FORMA_PAGO_TRANSFERENCIA
                && (StringUtils.isBlank(dto.getCliente().getTxtNumformatopago())
                        || !ValidateCCCIBAN.instance.validarIBAN(dto.getCliente().getTxtNumformatopago()))) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_VALIDAR_ABONADO_NUM_CUENTA_OBLIGATORIO));
        }
    }

    private void validarPaqueteConPlanTarifario(AbonadosCCDTO dto) throws RuleException {
        if (dto.getPaquete() != null && dto.getPaquete().getId() != null && dto.getPaquete().getId().longValue() == PAQUETE_TELEFONIA
                && (dto.getPlanTarifario() == null || StringUtils.isBlank(dto.getPlanTarifario().getCodPlantarif()))) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_VALIDAR_ABONADO_ALMANSA_TELEFONIA));
        }
    }
}
