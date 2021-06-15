package es.gossan.gosbilling.integration.ptv.ftth.business;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.integration.ptv.ftth.connector.PTVFtthConnector;
import es.gossan.it.telecom.ptv.ftth.client.api.SubscripcionesApi;
import es.gossan.it.telecom.ptv.ftth.client.model.RequestGetRates;
import es.gossan.it.telecom.ptv.ftth.client.model.ResponseGetRates;

public class PTVFtthRestImpl implements Serializable, PTVFtthBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 1606247229670957010L;

    private PTVFtthConnector pTVFtthConnector;
    private SubscripcionesApi subscripcionesApi;

    @Override
    public void init() {
        if (pTVFtthConnector != null) {
            subscripcionesApi.getApiClient().setBasePath(pTVFtthConnector.getUrl());
        }
    }

    @Override
    public Optional<List<ResponseGetRates>> getRates() throws BusinessException {
        try {
            if (pTVFtthConnector != null) {
                RequestGetRates requestGetRate = new RequestGetRates();
                requestGetRate.setContract(pTVFtthConnector.getContrato());
                return Optional.of(subscripcionesApi.getRates(requestGetRate, pTVFtthConnector.getAuth()));
            }

            return Optional.empty();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    public void setpTVFtthConnector(PTVFtthConnector pTVFtthConnector) {
        this.pTVFtthConnector = pTVFtthConnector;
    }

    public void setSubscripcionesApi(SubscripcionesApi subscripcionesApi) {
        this.subscripcionesApi = subscripcionesApi;
    }

}
