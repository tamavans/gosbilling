package es.gossan.core.spring.factory;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.apache.log4j.Logger;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.SessionProfileEnum;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.CacheGSParamService;
import es.gossan.gosbilling.param.gs.business.CacheGSParamServiceImpl;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.gs.mapper.ParamGSMapper;

public class CacheGSParamFactory {

    private static final Logger logger = Logger.getLogger(CacheGSParamFactory.class);

    private static final Map<SessionProfileEnum, CacheGSParamService> cacheParametersByProfile;

    static {
        cacheParametersByProfile = new TreeMap<>();
    }

    public CacheGSParamService instanceCacheOfSession() {
        CacheGSParamService cache = null;
        GosUser user = JSFUtils.instance.getUser();
        if (user != null) {
            SessionProfileEnum profile = user.getSessionProfile();
            cache = cacheParametersByProfile.get(profile);
            if (cache == null) {
                cache = new CacheGSParamServiceImpl(load());
                cacheParametersByProfile.put(profile, cache);
            }

        }
        return cache;
    }

    private Map<String, ParamGSDTO> load() {
        TreeMap<String, ParamGSDTO> map = new TreeMap<>();
        ParamGSMapper dao = ContextLoader.getCurrentWebApplicationContext().getBean(Constantes.ContextObjectName.GS_PARAM_DAO, ParamGSMapper.class);
        try {
            List<ParamGSDTO> list = dao.getAll();
            for (ParamGSDTO item : list)
                map.put(item.getKey(), item);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        return map;
    }

    public void refresh() {
        GosUser gosUser = JSFUtils.instance.getUser();
        if (gosUser != null) {
            cacheParametersByProfile.remove(gosUser.getSessionProfile());
            cacheParametersByProfile.put(gosUser.getSessionProfile(), new CacheGSParamServiceImpl(load()));
        }
    }

}
