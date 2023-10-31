package es.gossan.gosbilling.integracion.paymefy.business;

import org.apache.http.HttpResponse;

import com.fasterxml.jackson.core.type.TypeReference;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.ErrorDTO;
import es.gossan.core.utils.HTTPUtils.METHOD;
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
        HttpResponse response = null;

        response = sendRequest(METHOD.POST, "/paymefy/invoice/update", dto);

        return readResponseOtherEntity(response, new TypeReference<ErrorDTO>() {
        });
    }

    public ErrorDTO invoice(InvoiceRequestDTO dto) throws BusinessException, RuleException {
        HttpResponse response = null;

        response = sendRequest(METHOD.POST, "/paymefy/invoice", dto);

        return readResponseOtherEntity(response, new TypeReference<ErrorDTO>() {
        });
    }
}
