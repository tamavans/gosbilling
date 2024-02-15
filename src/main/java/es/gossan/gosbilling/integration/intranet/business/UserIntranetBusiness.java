package es.gossan.gosbilling.integration.intranet.business;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.Method;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.GosConnectionException;
import es.gossan.core.utils.GosRuleConnectionException;
import es.gossan.core.utils.HTTPUtils;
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
    public boolean isActive() {
        return gossanIntranetConnector != null && !StringUtils.isBlank(gossanIntranetConnector.urlService());
    }

    @Override
    public void create(String username) throws BusinessException, RuleException {
        try {
            if (isActive() && !StringUtils.isBlank(username)) {
                ClassicHttpResponse response = null;
                UserIntranetDTO userIntranet = null;

                userIntranet = new UserIntranetDTO(username);
                userIntranet.setDatasource(gossanIntranetConnector.datasourceService());

                StringBuilder urlServicice = new StringBuilder(gossanIntranetConnector.urlService()).append("/user");

                response = HTTPUtils.client.send(Method.POST, gossanIntranetConnector.header(), urlServicice.toString(),
                        this.mapper.writeValueAsString(userIntranet), ContentType.APPLICATION_JSON);

                HTTPUtils.client.validateResponse(response);
            }
        } catch (GosConnectionException | JsonProcessingException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (GosRuleConnectionException e) {
            throw new RuleException(e.getMessage(), e);
        }
    }

    @Override
    public void modidfy(String oldUsername, String newUsername) throws BusinessException, RuleException {
        try {
            if (isActive() && !StringUtils.equals(oldUsername, newUsername)) {

                if (StringUtils.isNotBlank(oldUsername) && StringUtils.isNotBlank(newUsername)) {
                    // si existe --> mejor buscar en el sistema.
                    doUpdate(oldUsername, newUsername);
                } else {
                    if (StringUtils.isNotBlank(oldUsername) && StringUtils.isBlank(newUsername)) {
                        delete(newUsername);
                    } else {
                        if (StringUtils.isNotBlank(newUsername)) {
                            create(newUsername);
                        }
                    }
                }
            }
        } catch (GosConnectionException | JsonProcessingException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (GosRuleConnectionException e) {
            throw new RuleException(e.getMessage(), e);
        }
    }

    private void doUpdate(String oldUsername, String newUsername) throws JsonProcessingException, GosConnectionException, GosRuleConnectionException {
        ClassicHttpResponse response = null;
        UserIntranetDTO userIntranet = null;

        userIntranet = new UserIntranetDTO(newUsername);
        userIntranet.setDatasource(gossanIntranetConnector.datasourceService());

        StringBuilder urlServicice = new StringBuilder(gossanIntranetConnector.urlService()).append("/user/").append(oldUsername);

        response = HTTPUtils.client.send(Method.PUT, gossanIntranetConnector.header(), urlServicice.toString(),
                this.mapper.writeValueAsString(userIntranet), ContentType.APPLICATION_JSON);

        HTTPUtils.client.validateResponse(response);
    }

    @Override
    public void delete(String username) throws BusinessException, RuleException {
        try {
            if (isActive() && StringUtils.isNotBlank(username)) {
                ClassicHttpResponse response = null;

                StringBuilder urlServicice = new StringBuilder(gossanIntranetConnector.urlService()).append("/user/").append(username);

                response = HTTPUtils.client.send(Method.DELETE, gossanIntranetConnector.header(), urlServicice.toString(), null,
                        ContentType.APPLICATION_JSON);

                HTTPUtils.client.validateResponse(response);
            }
        } catch (GosConnectionException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (GosRuleConnectionException e) {
            throw new RuleException(e.getMessage(), e);
        }
    }

    @Override
    public UserIntranetDTO find(String username) throws BusinessException, RuleException {
        ClassicHttpResponse response = null;

        try {
            if (isActive() && StringUtils.isNotBlank(username)) {
                StringBuilder urlServicice = new StringBuilder(gossanIntranetConnector.urlService()).append("/user/").append(username);

                response = HTTPUtils.client.send(Method.GET, gossanIntranetConnector.header(), urlServicice.toString(), null,
                        ContentType.APPLICATION_JSON);

                HTTPUtils.client.validateResponse(response);

                return HTTPUtils.client.readResponseOtherEntity(response, this.mapper, new TypeReference<UserIntranetDTO>() {
                });
            } else {
                return null;
            }
        } catch (GosConnectionException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (GosRuleConnectionException e) {
            throw new RuleException(e.getMessage(), e);
        }
    }

    public GossanIntranetConnector getGossanIntranetConnector() {
        return gossanIntranetConnector;
    }

    public void setGossanIntranetConnector(GossanIntranetConnector gossanIntranetConnector) {
        this.gossanIntranetConnector = gossanIntranetConnector;
    }
}
