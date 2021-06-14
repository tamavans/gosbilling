package es.gossan.gosbilling.integration.mq.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.integration.mq.dto.ListenerMQDTO;
import es.gossan.gosbilling.integration.mq.mapper.ListenerMQMapper;

public class ListenerMQBusiness extends AdapterBasicBusiness<ListenerMQDTO, ListenerMQMapper> implements IListenerMQBusiness {

    private static final long serialVersionUID = 4607204298055946150L;

    @Override
    public void init() {
    }

}
