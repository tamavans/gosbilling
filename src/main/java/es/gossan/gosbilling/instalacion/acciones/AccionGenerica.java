package es.gossan.gosbilling.instalacion.acciones;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;

public class AccionGenerica implements AccionEntidades<AbonadosCCDTO> {

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void realizarAccion(AbonadosCCDTO dto) throws RuleException, BusinessException {
    }

}
