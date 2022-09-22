package es.gossan.gosbilling.integracion.masmovil;

import java.math.BigDecimal;
import java.util.Optional;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.integracion.masmovil.connector.MasmovilCommunityConnector;
import es.gossan.it.masmovil.client.api.QueryUtilApi;
import es.gossan.it.masmovil.client.model.CatalogResponse;

public class MasMovilCommunityBusiness implements IMasMovilCommunityBusiness {

    private static final long serialVersionUID = -65008000779484793L;
    private static final Logger LOGGER = LogManager.getLogger(MasMovilCommunityBusiness.class);
    private static final int CONNECTION_TIMEOUT = 60_000 * 15;

    private MasmovilCommunityConnector masmovilCommunityConnector;
    private QueryUtilApi queryUtilApi;

    public void init() {
        try {
            if (masmovilCommunityConnector != null)
                queryUtilApi.getApiClient().setBasePath(masmovilCommunityConnector.urlContextService()).setDebugging(true)
                        .setConnectTimeout(CONNECTION_TIMEOUT).setReadTimeout(CONNECTION_TIMEOUT);
        } catch (Exception ex) {
            LOGGER.error(ex.getMessage(), ex);
        }
    }

    @Override
    public Optional<CatalogResponse> getCatalogue() throws BusinessException, RuleException {
        try {
            if (masmovilCommunityConnector != null) {
                queryUtilApi.getApiClient().setApiKey(masmovilCommunityConnector.getToken());
                return Optional.of(queryUtilApi.getCatalogue(new BigDecimal(0)));
            } else
                return Optional.empty();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    public void setQueryUtilApi(QueryUtilApi queryUtilApi) {
        this.queryUtilApi = queryUtilApi;
    }

    public void setMasmovilCommunityConnector(MasmovilCommunityConnector masmovilCommunityConnector) {
        this.masmovilCommunityConnector = masmovilCommunityConnector;
    }

}
