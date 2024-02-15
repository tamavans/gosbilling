package es.gossan.gosbilling.cobros.co.business;

import java.io.Serializable;

import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.Method;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.GosConnectionException;
import es.gossan.core.utils.GosRuleConnectionException;
import es.gossan.core.utils.HTTPUtils;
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
        try {
            StringBuilder urlServicice = new StringBuilder(gossanBEConnector.urlService()).append("/app/co/cobros/cargos-en-tarjeta");

            ClassicHttpResponse response = HTTPUtils.client.send(Method.POST, gossanBEConnector.headerWithToken(), urlServicice.toString(),
                    this.mapper.writeValueAsString(cobro), ContentType.APPLICATION_JSON);

            HTTPUtils.client.validateResponse(response);
        } catch (GosConnectionException | JsonProcessingException e) {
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
