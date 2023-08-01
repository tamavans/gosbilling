
package es.gossan.gosbilling.param.gs.business;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public interface CacheGSParamService extends Serializable {

    Optional<ParamGSDTO> getParam(String paramId);

    void setParam(ParamGSDTO value);

    List<ParamGSDTO> getAll();

}
