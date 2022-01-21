package es.gossan.gosbilling.integration.ptv.movil.business;

import java.io.Serializable;
import java.util.Optional;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.integration.ptv.movil.connector.PTVMovilConnector;
import es.gossan.it.telecom.ptv.rest.movil.client.ApiException;
import es.gossan.it.telecom.ptv.rest.movil.client.api.LineasMovilesApi;
import es.gossan.it.telecom.ptv.rest.movil.client.model.Linea;
import es.gossan.it.telecom.ptv.rest.movil.client.model.LineasAdvancedFindBody;
import es.gossan.it.telecom.ptv.rest.movil.client.model.LineasGetBonusPtvBody;
import es.gossan.it.telecom.ptv.rest.movil.client.model.LineasGetBonusPtvResponse;

public class PTVMovilRestImpl implements Serializable, PTVMovilBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 7153267554154601784L;

    private PTVMovilConnector pTVMovilConnector;
    private LineasMovilesApi lineasMovilesApi;

    @Override
    public void init() {
        if (pTVMovilConnector != null) {
            lineasMovilesApi.getApiClient().setBasePath(pTVMovilConnector.getUrl()).setDebugging(true).setVerifyingSsl(false);
        }
    }

    @Override
    public Optional<LineasGetBonusPtvResponse> getBonusPtv() throws BusinessException {
        try {
            if (pTVMovilConnector != null) {
                LineasGetBonusPtvBody lineasGetBonusPtvBody = new LineasGetBonusPtvBody();

                lineasGetBonusPtvBody.setContratoOficial(pTVMovilConnector.getContratoOficial());
                lineasGetBonusPtvBody.setTercero(pTVMovilConnector.getCredential().getCod());

                LineasGetBonusPtvResponse lineasGetBonusPtvResponse = lineasMovilesApi.getBonusPtv(lineasGetBonusPtvBody, pTVMovilConnector.getUser(),
                        pTVMovilConnector.getToken(), pTVMovilConnector.getPasswd());

                if (lineasGetBonusPtvResponse != null) {
                    return Optional.of(lineasGetBonusPtvResponse);
                }
            }

            return Optional.empty();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public Optional<Linea> advancedFind(String telefono) throws BusinessException {
        try {
            if (pTVMovilConnector != null) {
                LineasAdvancedFindBody lineasAdvancedFindBody = new LineasAdvancedFindBody();

                lineasAdvancedFindBody.setTercero(pTVMovilConnector.getCredential().getCod());
                lineasAdvancedFindBody.setTelefono(telefono);

                Linea linea = lineasMovilesApi.advancedFind(lineasAdvancedFindBody, pTVMovilConnector.getPasswd(), pTVMovilConnector.getUser(),
                        pTVMovilConnector.getToken());

                if (linea != null) {
                    return Optional.of(linea);
                }
            }

            return Optional.empty();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    public void setLineasMovilesApi(LineasMovilesApi lineasMovilesApi) {
        this.lineasMovilesApi = lineasMovilesApi;
    }

    public void setpTVMovilConnector(PTVMovilConnector pTVMovilConnector) {
        this.pTVMovilConnector = pTVMovilConnector;
    }
}
