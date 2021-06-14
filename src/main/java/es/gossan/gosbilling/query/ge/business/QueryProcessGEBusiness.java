package es.gossan.gosbilling.query.ge.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.query.ge.dto.QueryProcessGEDTO;
import es.gossan.gosbilling.query.ge.mapper.QueryProcessGEMapper;

public class QueryProcessGEBusiness extends AdapterBasicBusiness<QueryProcessGEDTO, QueryProcessGEMapper> implements IQueryProcessGEBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -8944876887301435401L;

    @Override
    public void init() {
    }
}