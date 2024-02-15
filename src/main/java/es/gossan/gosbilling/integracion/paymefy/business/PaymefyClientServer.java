package es.gossan.gosbilling.integracion.paymefy.business;

import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.Method;

import com.fasterxml.jackson.core.type.TypeReference;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.ErrorDTO;
import es.gossan.gosbilling.integracion.GosServicesConn;
import es.gossan.services.dto.paymefy.InvoiceRequestDTO;
import es.gossan.services.dto.paymefy.InvoiceUpdateRequestDTO;

/**
 * @deprecated Cuando Parlem deje de usar la versión legacy de Paymefy se puede eliminar
 */
@Deprecated
public class PaymefyClientServer extends GosServicesConn {

    public void init() {
        super.init();
    }

    public ErrorDTO invoiceUpdate(InvoiceUpdateRequestDTO dto) throws BusinessException, RuleException {
        ClassicHttpResponse response = null;

        response = sendRequest(Method.POST, "/paymefy/invoice/update", dto);

        return readResponseOtherEntity(response, new TypeReference<ErrorDTO>() {
        });
    }

    public ErrorDTO invoice(InvoiceRequestDTO dto) throws BusinessException, RuleException {
        ClassicHttpResponse response = null;

        response = sendRequest(Method.POST, "/paymefy/invoice", dto);

        return readResponseOtherEntity(response, new TypeReference<ErrorDTO>() {
        });
    }
}
