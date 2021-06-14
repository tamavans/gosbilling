package es.gossan.gosbilling.integration.mq.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.gosbilling.integration.mq.dto.QueueMQDTO;
import es.gossan.gosbilling.integration.mq.mapper.QueueMQMapper;

public interface IQueueMQBusiness extends IBasicBusiness<QueueMQDTO, QueueMQMapper> {

}
