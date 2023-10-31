package es.gossan.gosbilling.integracion.paymefy.business;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.ErrorDTO;
import es.gossan.services.dto.paymefy.InvoiceRequestDTO;
import es.gossan.services.dto.paymefy.InvoiceUpdateRequestDTO;

/**
 * @deprecated Cuando Parlem deje de usar la versión legacy de Paymefy se puede eliminar
 */
@Deprecated
public interface IPaymefyBusiness {
    public ErrorDTO invoiceUpdate(InvoiceUpdateRequestDTO dto) throws BusinessException, RuleException;

    public ErrorDTO invoice(InvoiceRequestDTO dto) throws BusinessException, RuleException;
}
