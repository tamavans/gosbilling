package es.gossan.gosbilling.integration.mq.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.integration.mq.dto.QueueMQDTO;
import es.gossan.gosbilling.integration.mq.mapper.QueueMQMapper;

public class QueueMQBusiness extends AdapterBasicBusiness<QueueMQDTO, QueueMQMapper> implements IQueueMQBusiness {

    private static final long serialVersionUID = -3738623331861750283L;

    @Override
    public void init() {
    }

}
