package es.gossan.gosbilling.validaciones.cc.abonado;

import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.validaciones.cc.ValidarEntidades;

public class ValidarAbonadoImpl implements ValidarEntidades<AbonadosCCDTO> {

    @Override
    public void validar(AbonadosCCDTO dto) throws RuleException {
        // No hacemos nada
    }
}
