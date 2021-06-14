package es.gossan.gosbilling.instalacion.acciones.clientes;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.instalacion.acciones.TipoAccionEnum;

public class GranollersAccionBajaAbonado extends BasicAccionBajaAbonado {

    public GranollersAccionBajaAbonado() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void realizarAccion(AbonadosCCDTO dto) throws RuleException, BusinessException {
        super.realizarAccion(dto);
        super.realizarAccionGenerica(dto, TipoAccionEnum.BAJA);
    }
}
