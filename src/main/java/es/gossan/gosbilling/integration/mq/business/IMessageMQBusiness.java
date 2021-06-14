package es.gossan.gosbilling.integration.mq.business;

import java.util.List;
import java.util.Map;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.ErrorDTO;
import es.gossan.gosbilling.integration.mq.dto.MessageMQDTO;
import es.gossan.gosbilling.integration.mq.mapper.MessageMQMapper;

public interface IMessageMQBusiness extends IBasicBusiness<MessageMQDTO, MessageMQMapper> {

    ErrorDTO executeFromQuery(String endPoint, List<Map<String, String>> data) throws BusinessException, RuleException;

    ErrorDTO executeFromQuery(int timeout, String endPoint, List<Map<String, String>> data) throws BusinessException, RuleException;

}
