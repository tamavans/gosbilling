package es.gossan.gosbilling.cobros.co.business;

import org.apache.http.HttpResponse;
import org.apache.http.entity.ContentType;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.core.utils.HTTPUtils.METHOD;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.integration.be.connector.GossanBEConnector;

public class PasarelaPagoCOBusiness implements IPasarelaPagoCOBusiness {

    private GossanBEConnector gossanBEConnector;

    public void init() {

    }

    @Override
    public void sendPayEmailSMS(CarteraCODTO deuda) throws BusinessException, RuleException {

        HttpResponse response = null;

        try {
            StringBuilder urlServicice = new StringBuilder(gossanBEConnector.urlService()).append("/app/co/pasarela-pago/send-pay-email-sms/")
                    .append(deuda.getId());
            response = HTTPUtils.client.send(METHOD.POST, gossanBEConnector.headerWithToken(), urlServicice.toString(), null,
                    ContentType.APPLICATION_JSON);
        } catch (Exception e) {
            throw new BusinessException(e.getMessage(), e);
        }

        HTTPUtils.client.readResponseEmpty(response);
    }

    @Override
    public void sendCharge(CarteraCODTO deuda) throws BusinessException, RuleException {

        HttpResponse response = null;

        try {
            StringBuilder urlServicice = new StringBuilder(gossanBEConnector.urlService()).append("/app/co/pasarela-pago/send-charge/")
                    .append(deuda.getId());
            response = HTTPUtils.client.send(METHOD.POST, gossanBEConnector.headerWithToken(), urlServicice.toString(), null,
                    ContentType.APPLICATION_JSON);
        } catch (Exception e) {
            throw new BusinessException(e.getMessage(), e);
        }

        HTTPUtils.client.readResponseEmpty(response);
    }

    public GossanBEConnector getGossanBEConnector() {
        return gossanBEConnector;
    }

    public void setGossanBEConnector(GossanBEConnector gossanBEConnector) {
        this.gossanBEConnector = gossanBEConnector;
    }

}
