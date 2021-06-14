package es.gossan.gosbilling.integration.intranet.business;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.entity.ContentType;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.core.utils.HTTPUtils.METHOD;
import es.gossan.gosbilling.integration.intranet.connector.GossanIntranetConnector;
import es.gossan.gosbilling.integration.intranet.dto.UserIntranetDTO;

public class UserIntranetBusiness implements IUserIntranetBusiness {

    private GossanIntranetConnector gossanIntranetConnector;

    private ObjectMapper mapper;

    public void init() {
        mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @Override
    public Boolean isActive() {
        return gossanIntranetConnector != null && !StringUtils.isBlank(gossanIntranetConnector.urlService());
    }

    @Override
    public void create(String username) throws BusinessException, RuleException {
        HttpResponse response = null;
        UserIntranetDTO userIntranet = null;

        try {
            userIntranet = new UserIntranetDTO(username);
            userIntranet.setDatasource(gossanIntranetConnector.datasourceService());

            StringBuilder urlServicice = new StringBuilder(gossanIntranetConnector.urlService()).append("/user");

            response = HTTPUtils.client.send(METHOD.POST, gossanIntranetConnector.header(), urlServicice.toString(),
                    this.mapper.writeValueAsString(userIntranet), ContentType.APPLICATION_JSON);

        } catch (Exception e) {
            throw new BusinessException(e.getMessage(), e);
        }

        HTTPUtils.client.readResponseEmpty(response);
    }

    @Override
    public void modidfy(String oldUsername, String username) throws BusinessException, RuleException {
        HttpResponse response = null;
        UserIntranetDTO userIntranet = null;

        try {
            userIntranet = new UserIntranetDTO(username);
            userIntranet.setDatasource(gossanIntranetConnector.datasourceService());

            StringBuilder urlServicice = new StringBuilder(gossanIntranetConnector.urlService()).append("/user/").append(oldUsername);

            response = HTTPUtils.client.send(METHOD.PUT, gossanIntranetConnector.header(), urlServicice.toString(),
                    this.mapper.writeValueAsString(userIntranet), ContentType.APPLICATION_JSON);

        } catch (Exception e) {
            throw new BusinessException(e.getMessage(), e);
        }

        HTTPUtils.client.readResponseEmpty(response);
    }

    @Override
    public void delete(String username) throws BusinessException, RuleException {
        HttpResponse response = null;

        try {
            StringBuilder urlServicice = new StringBuilder(gossanIntranetConnector.urlService()).append("/user/").append(username);

            response = HTTPUtils.client.send(METHOD.DELETE, gossanIntranetConnector.header(), urlServicice.toString(), null,
                    ContentType.APPLICATION_JSON);

        } catch (Exception e) {
            throw new BusinessException(e.getMessage(), e);
        }

        HTTPUtils.client.readResponseEmpty(response);
    }

    @Override
    public UserIntranetDTO find(String username) throws BusinessException, RuleException {
        HttpResponse response = null;

        try {
            StringBuilder urlServicice = new StringBuilder(gossanIntranetConnector.urlService()).append("/user/").append(username);

            response = HTTPUtils.client.send(METHOD.GET, gossanIntranetConnector.header(), urlServicice.toString(), null,
                    ContentType.APPLICATION_JSON);

        } catch (Exception e) {
            throw new BusinessException(e.getMessage(), e);
        }

        return HTTPUtils.client.readJsonResponse(response, this.mapper, new TypeReference<UserIntranetDTO>() {
        });
    }

    public GossanIntranetConnector getGossanIntranetConnector() {
        return gossanIntranetConnector;
    }

    public void setGossanIntranetConnector(GossanIntranetConnector gossanIntranetConnector) {
        this.gossanIntranetConnector = gossanIntranetConnector;
    }
}
