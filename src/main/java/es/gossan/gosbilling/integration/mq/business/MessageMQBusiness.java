package es.gossan.gosbilling.integration.mq.business;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpHeaders;
import org.apache.hc.core5.http.Method;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.ErrorDTO;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.gosbilling.integration.mq.connector.GossanMQConnector;
import es.gossan.gosbilling.integration.mq.dto.ListenerMQDTO;
import es.gossan.gosbilling.integration.mq.dto.MessageMQDTO;
import es.gossan.gosbilling.integration.mq.dto.QueueMQDTO;
import es.gossan.gosbilling.integration.mq.mapper.MessageMQMapper;
import es.gossan.gosbilling.query.ge.dto.QueryActionsDataGEDTO;

public class MessageMQBusiness extends AdapterBasicBusiness<MessageMQDTO, MessageMQMapper> implements IMessageMQBusiness {

    private static final long serialVersionUID = -864217273572582699L;

    private transient GossanMQConnector gossanMQConnector;
    private ObjectMapper objectMapper;
    private IListenerMQBusiness listenerMQBusiness;
    private IQueueMQBusiness queueMQBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(MessageMQDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (dto == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "El mensaje es obligatorio");

        if (StringUtils.isBlank(dto.getMessage())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "El mensaje del mensaje es obligatorio");
        }

        if (dto.getDateEx() != null && dto.getDateEx().before(new Date())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "La fecha de ejecución debe ser superior a la fecha actual");
        }

        if (dto.getQueue() == null || dto.getQueue().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se indica la cola del mensaje");
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public MessageMQDTO create(MessageMQDTO dto) throws BusinessException, RuleException {

        if (isMQActive()) {
            List<QueueMQDTO> listQueue = queueMQBusiness.find(dto.getQueue());

            if (listQueue != null && !listQueue.isEmpty()) {

                List<ListenerMQDTO> listListener = listenerMQBusiness.find(new ListenerMQDTO(dto.getQueue()));

                if (listListener != null && !listListener.isEmpty()) {

                    return super.create(dto);
                }
            }
        }

        return null;
    }

    @Override
    public ErrorDTO executeFromQuery(int timeout, String endPoint, List<Map<String, String>> data) throws BusinessException, RuleException {
        if (isMQActive()) {
            try {
                QueryActionsDataGEDTO body = new QueryActionsDataGEDTO();

                body.setData(data);

                String url = new StringBuilder(gossanMQConnector.urlService()).append(endPoint).toString();

                ClassicHttpResponse response = HTTPUtils.client.send(timeout, Method.PUT, headers(), url, objectMapper.writeValueAsString(body),
                        ContentType.APPLICATION_JSON);

                HTTPUtils.client.validateResponse(response);

                return HTTPUtils.client.readResponseOtherEntity(response, objectMapper, new TypeReference<ErrorDTO>() {
                });
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }

        return null;
    }

    @Override
    public ErrorDTO executeFromQuery(String endPoint, List<Map<String, String>> data) throws BusinessException, RuleException {
        if (isMQActive()) {
            try {
                QueryActionsDataGEDTO body = new QueryActionsDataGEDTO();

                body.setData(data);

                String url = new StringBuilder(gossanMQConnector.urlService()).append(endPoint).toString();

                ClassicHttpResponse response = HTTPUtils.client.send(Method.PUT, headers(), url, objectMapper.writeValueAsString(body),
                        ContentType.APPLICATION_JSON);

                HTTPUtils.client.validateResponse(response);

                return HTTPUtils.client.readResponseOtherEntity(response, objectMapper, new TypeReference<ErrorDTO>() {
                });
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }

        return null;
    }

    private boolean isMQActive() {
        return (gossanMQConnector != null && !StringUtils.isBlank(gossanMQConnector.urlService()));
    }

    private Map<String, String> headers() {
        Map<String, String> header = new HashMap<>();
        header.put(HttpHeaders.ACCEPT, ContentType.APPLICATION_JSON.toString());
        header.put(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());
        header.put(HttpHeaders.AUTHORIZATION, gossanMQConnector.getToken());
        return header;
    }

    public void setGossanMQConnector(GossanMQConnector gossanMQConnector) {
        this.gossanMQConnector = gossanMQConnector;
    }

    public void setObjectMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void setListenerMQBusiness(IListenerMQBusiness listenerMQBusiness) {
        this.listenerMQBusiness = listenerMQBusiness;
    }

    public void setQueueMQBusiness(IQueueMQBusiness queueMQBusiness) {
        this.queueMQBusiness = queueMQBusiness;
    }

}
