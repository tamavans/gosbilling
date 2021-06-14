package es.gossan.gosbilling.cobros.co.business;

import java.io.Serializable;

import org.apache.http.HttpResponse;
import org.apache.http.entity.ContentType;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.core.utils.HTTPUtils.METHOD;
import es.gossan.gosbilling.cobros.co.dto.CobroCODTO;
import es.gossan.gosbilling.integration.be.connector.GossanBEConnector;

public class CobrosCOBusinessImpl implements CobrosCOBusiness, Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -5566721231154535130L;
    private GossanBEConnector gossanBEConnector;
    private ObjectMapper mapper;

    public void init() {
        mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @Override
    public void chargesCreditCard(CobroCODTO cobro) throws BusinessException, RuleException {
        HttpResponse response = null;

        try {
            StringBuilder urlServicice = new StringBuilder(gossanBEConnector.urlService()).append("/app/co/cobros/cargos-en-tarjeta");
            response = HTTPUtils.client.send(METHOD.POST, gossanBEConnector.headerWithToken(), urlServicice.toString(),
                    this.mapper.writeValueAsString(cobro), ContentType.APPLICATION_JSON);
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
