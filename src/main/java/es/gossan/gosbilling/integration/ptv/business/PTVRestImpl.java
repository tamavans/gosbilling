package es.gossan.gosbilling.integration.ptv.business;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.integration.ptv.connector.PTVConnector;
import es.gossan.it.telecom.ptv.PTVService;
import es.gossan.it.telecom.ptv.model.GetBonosRequest;
import es.gossan.it.telecom.ptv.model.GetBonosResponse;
import es.gossan.it.telecom.ptv.model.GetTarifasRequest;
import es.gossan.it.telecom.ptv.model.GetTarifasResponse;

public class PTVRestImpl implements Serializable, PTVBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 7153267554154601784L;

    private PTVConnector pTVConnector;
    private PTVService pTVService;

    @Override
    public void init() {
        if (pTVConnector != null) {
            pTVService.setUrl(pTVConnector.getUrl());
            pTVService.setHttpUsername(pTVConnector.getHttpUsername());
            pTVService.setHttpPasswork(pTVConnector.getHttpPassword());
        }
    }

    @Override
    public Optional<List<GetTarifasResponse>> getTarifas() throws BusinessException {
        try {
            if (pTVConnector != null) {
                GetTarifasRequest getTarifasRequest = new GetTarifasRequest();

                getTarifasRequest.setIdcliente(pTVConnector.getCredential().getCustomerId());
                getTarifasRequest.setToken(pTVConnector.getAuth().getToken());
                getTarifasRequest.setUsuario(pTVConnector.getAuth().getUser());
                getTarifasRequest.setContrato(pTVConnector.getCredential().getContract());

                return pTVService.getTarifas(getTarifasRequest);
            }

            return Optional.empty();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public Optional<List<GetBonosResponse>> getBonos() throws BusinessException {
        try {
            if (pTVConnector != null) {
                GetBonosRequest getBonosRequest = new GetBonosRequest();

                getBonosRequest.setToken(pTVConnector.getAuth().getToken());
                getBonosRequest.setUsuario(pTVConnector.getAuth().getUser());
                getBonosRequest.setBono("COSTE");

                return pTVService.getBonos(getBonosRequest);
            }

            return Optional.empty();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    public void setpTVConnector(PTVConnector pTVConnector) {
        this.pTVConnector = pTVConnector;
    }

    public void setpTVService(PTVService pTVService) {
        this.pTVService = pTVService;
    }
}
