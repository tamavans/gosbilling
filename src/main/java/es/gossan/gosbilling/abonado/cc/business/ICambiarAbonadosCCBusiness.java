package es.gossan.gosbilling.abonado.cc.business;

import java.io.Serializable;
import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;

public interface ICambiarAbonadosCCBusiness extends Serializable {

    /**
     * @param dto
     *            <ul>
     *            <li>id - Identificador de abonado a cambiar de cliente</li>
     *            <li>cliente.id - Identificador de cliente destino del abonado</li>
     *            </ul>
     */
    void cambiarAbonadoCliente(AbonadosCCDTO dto) throws BusinessException, RuleException;

    /**
     * @param listDto
     *            <ul>
     *            <li>item.id - Identificador de abonado a cambiar de cliente</li>
     *            <li>item.cliente.id - Identificador de cliente al que se cambiará el abonado</li>
     *            </ul>
     */
    void cambiarAbonadoCliente(List<AbonadosCCDTO> listDto) throws BusinessException, RuleException;
}
