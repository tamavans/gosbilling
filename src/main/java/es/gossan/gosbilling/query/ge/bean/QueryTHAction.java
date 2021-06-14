package es.gossan.gosbilling.query.ge.bean;

import es.gossan.gosbilling.query.ge.dto.QueryGEDTO;
import es.gossan.gosbilling.query.ge.dto.QueryInfoDTO;

public interface QueryTHAction {

    void processResult(QueryGEDTO info, QueryInfoDTO dto, int estado);

    void stopAction();
}
