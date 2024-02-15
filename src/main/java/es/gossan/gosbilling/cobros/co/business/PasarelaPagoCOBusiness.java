package es.gossan.gosbilling.cobros.co.business;

import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.Method;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.GosConnectionException;
import es.gossan.core.utils.GosRuleConnectionException;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.integration.be.connector.GossanBEConnector;

public class PasarelaPagoCOBusiness implements IPasarelaPagoCOBusiness {

    private GossanBEConnector gossanBEConnector;

    public void init() {
        // No hacemos nada
    }

    @Override
    public void sendPayEmailSMS(CarteraCODTO deuda) throws BusinessException, RuleException {
        try {
            StringBuilder urlServicice = new StringBuilder(gossanBEConnector.urlService()).append("/app/co/pasarela-pago/send-pay-email-sms/")
                    .append(deuda.getId());

            ClassicHttpResponse response = HTTPUtils.client.send(Method.POST, gossanBEConnector.headerWithToken(), urlServicice.toString(), null,
                    ContentType.APPLICATION_JSON);

            HTTPUtils.client.validateResponse(response);
        } catch (GosConnectionException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (GosRuleConnectionException e) {
            throw new RuleException(e.getMessage(), e);
        }
    }

    @Override
    public void sendCharge(CarteraCODTO deuda) throws BusinessException, RuleException {
        try {
            StringBuilder urlServicice = new StringBuilder(gossanBEConnector.urlService()).append("/app/co/pasarela-pago/send-charge/")
                    .append(deuda.getId());

            ClassicHttpResponse response = HTTPUtils.client.send(Method.POST, gossanBEConnector.headerWithToken(), urlServicice.toString(), null,
                    ContentType.APPLICATION_JSON);

            HTTPUtils.client.validateResponse(response);
        } catch (GosConnectionException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (GosRuleConnectionException e) {
            throw new RuleException(e.getMessage(), e);
        }
    }

    public GossanBEConnector getGossanBEConnector() {
        return gossanBEConnector;
    }

    public void setGossanBEConnector(GossanBEConnector gossanBEConnector) {
        this.gossanBEConnector = gossanBEConnector;
    }

}
