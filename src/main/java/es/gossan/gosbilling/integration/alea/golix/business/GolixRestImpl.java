package es.gossan.gosbilling.integration.alea.golix.business;

import java.io.Serializable;
import java.util.List;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.integration.alea.golix.connector.GolixConnector;
import es.gossan.it.golix.client.api.ControllerRestOrquestadorApi;

public class GolixRestImpl implements Serializable, IGolixBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -2149444470616155093L;

    private GolixConnector golixConnector;
    ControllerRestOrquestadorApi controllerRestOrquestadorApi;

    @Override
    public List<String> templates() throws BusinessException {
        try {
            controllerRestOrquestadorApi.getApiClient().setApiKey(golixConnector.getToken());
            controllerRestOrquestadorApi.getApiClient().setBasePath(golixConnector.urlContextService());

            return controllerRestOrquestadorApi.templatesUsingGET1();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    public GolixConnector getGolixConnector() {
        return golixConnector;
    }

    public void setGolixConnector(GolixConnector golixConnector) {
        this.golixConnector = golixConnector;
    }

    public ControllerRestOrquestadorApi getControllerRestOrquestadorApi() {
        return controllerRestOrquestadorApi;
    }

    public void setControllerRestOrquestadorApi(ControllerRestOrquestadorApi controllerRestOrquestadorApi) {
        this.controllerRestOrquestadorApi = controllerRestOrquestadorApi;
    }
}
