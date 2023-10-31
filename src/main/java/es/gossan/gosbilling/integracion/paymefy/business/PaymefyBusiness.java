package es.gossan.gosbilling.integracion.paymefy.business;

import java.io.Serializable;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.ErrorDTO;
import es.gossan.services.dto.paymefy.InvoiceRequestDTO;
import es.gossan.services.dto.paymefy.InvoiceUpdateRequestDTO;

/**
 * @deprecated Cuando Parlem deje de usar la versión legacy de Paymefy se puede eliminar
 */
@Deprecated
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaymefyBusiness implements IPaymefyBusiness, Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -6880931243255433312L;
    // private static final Logger logger = Logger.getLogger(PaymefyBusiness.class);

    private PaymefyClientServer paymefyClientServer;

    public ErrorDTO invoiceUpdate(InvoiceUpdateRequestDTO dto) throws BusinessException, RuleException {
        return paymefyClientServer.invoiceUpdate(dto);
    }

    public ErrorDTO invoice(InvoiceRequestDTO dto) throws BusinessException, RuleException {
        return paymefyClientServer.invoice(dto);
    }

    public final PaymefyClientServer getPaymefyClientServer() {
        return paymefyClientServer;
    }

    public final void setPaymefyClientServer(PaymefyClientServer paymefyClientServer) {
        this.paymefyClientServer = paymefyClientServer;
    }
}
