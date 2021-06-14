
package es.gossan.gosbilling.param.gs.business;

import java.util.Map;
import java.util.Optional;

import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class CacheGSParamServiceImpl implements CacheGSParamService {

    private static final long serialVersionUID = -8973681137374042379L;

    private Map<String, ParamGSDTO> cacheParams;

    public CacheGSParamServiceImpl(Map<String, ParamGSDTO> cacheParams) {
        this.cacheParams = cacheParams;
    }

    public Optional<ParamGSDTO> getParam(String paramId) {
        if (cacheParams != null) {
            ParamGSDTO param = cacheParams.get(paramId);
            if (param != null)
                return Optional.of(of(param));
        }

        return Optional.empty();
    }

    private ParamGSDTO of(ParamGSDTO cache) {
        ParamGSDTO copyParam = new ParamGSDTO();
        copyParam.setKey(cache.getKey());
        copyParam.setTipo(cache.getItipo());
        copyParam.setToken(cache.getToken());
        copyParam.setValor(cache.getValor());
        return copyParam;
    }

}
