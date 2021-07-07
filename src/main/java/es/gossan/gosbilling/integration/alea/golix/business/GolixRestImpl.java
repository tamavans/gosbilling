package es.gossan.gosbilling.integration.alea.golix.business;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.integration.alea.golix.connector.GolixConnector;
import es.gossan.it.golix.client.ApiException;
import es.gossan.it.golix.client.api.ControlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi;
import es.gossan.it.golix.client.api.ControllerRestOrquestadorApi;
import es.gossan.it.golix.client.model.CadenaId;

public class GolixRestImpl implements Serializable, IGolixBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -2149444470616155093L;

    private GolixConnector golixConnector;
    private ControllerRestOrquestadorApi controllerRestOrquestadorApi;
    private ControlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi;

    public void init() {
        if (golixConnector != null) {
            controllerRestOrquestadorApi.getApiClient().setApiKey(golixConnector.getToken());
            controllerRestOrquestadorApi.getApiClient().setBasePath(golixConnector.urlContextService());
            controllerRestOrquestadorApi.getApiClient().setVerifyingSsl(false);

            controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi.getApiClient().setApiKey(golixConnector.getToken());
            controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi.getApiClient()
                    .setBasePath(golixConnector.urlContextService());
            controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi.getApiClient().setVerifyingSsl(false);
        }
    }

    @Override
    public List<String> templates() throws BusinessException {
        try {
            if (golixConnector != null) {
                return controllerRestOrquestadorApi.templatesUsingGET1();
            }

            return Collections.emptyList();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<String> sugiereProvincia(String provincia) throws BusinessException {
        try {
            if (golixConnector != null) {
                return controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi.sugiereProvinciaUsingGET(provincia);
            }

            return Collections.emptyList();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<String> sugierePoblacion(String provincia, String poblacion) throws BusinessException {
        try {
            if (golixConnector != null) {
                return controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi.sugierePoblacionUsingGET(provincia,
                        poblacion);
            }

            return Collections.emptyList();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<String> sugiereTipoVia(String provincia, String poblacion) throws BusinessException {
        try {
            if (golixConnector != null) {
                return controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi.sugiereTipoviaUsingGET(provincia,
                        poblacion);
            }

            return Collections.emptyList();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<String> sugiereCalleFull(String provincia, String poblacion, String tipoVia, String calle) throws BusinessException {
        try {
            if (golixConnector != null) {
                return controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi.sugiereCalleFullUsingGET(provincia,
                        poblacion, tipoVia, calle);
            }

            return Collections.emptyList();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<String> sugiereNumeros(String provincia, String poblacion, String tipoVia, String calle) throws BusinessException {
        try {
            if (golixConnector != null) {
                return controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi.sugiereNumerosUsingGET(provincia,
                        poblacion, tipoVia, calle);
            }

            return Collections.emptyList();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<CadenaId> sugiereUnidad(String provincia, String poblacion, String tipoVia, String calle, String numero) throws BusinessException {
        try {
            if (golixConnector != null) {
                return controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi.sugiereUnidadUsingGET(provincia,
                        poblacion, tipoVia, calle, numero);
            }

            return Collections.emptyList();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    public void setGolixConnector(GolixConnector golixConnector) {
        this.golixConnector = golixConnector;
    }

    public void setControllerRestOrquestadorApi(ControllerRestOrquestadorApi controllerRestOrquestadorApi) {
        this.controllerRestOrquestadorApi = controllerRestOrquestadorApi;
    }

    public void setControlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi(
            ControlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi) {
        this.controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi = controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi;
    }
}
