package es.gossan.core.spring.factory;

import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.SessionProfileEnum;
import es.gossan.gosbilling.integration.ptv.movil.connector.PTVMovilConnector;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class PTVMovilConnectionFactory {

    private static final Logger logger = Logger.getLogger(PTVMovilConnectionFactory.class);

    private class ResourceCache {
        private static final long MAX_CACHE_ALIVE = 1000l * 60l * 10l; // 10 Minutos
        private Object value;
        private long alive;

        public ResourceCache(Object value) {
            this.value = value;
            this.alive = System.currentTimeMillis() + MAX_CACHE_ALIVE;
        }

        public Object getValue() {
            if (System.currentTimeMillis() <= alive) {
                return value;
            } else {
                return null;
            }
        }
    }

    private static final Map<SessionProfileEnum, ResourceCache> cache;

    static {
        cache = new TreeMap<>();
    }

    public PTVMovilConnector connection() {
        PTVMovilConnector ptvRestConnector = null;
        GosUser user = JSFUtils.instance.getUser();
        ResourceCache resourceCache = cache.get(user.getSessionProfile());

        if (resourceCache != null) {
            ptvRestConnector = (PTVMovilConnector) resourceCache.getValue();
        }

        if (ptvRestConnector == null) {
            ptvRestConnector = createConnector();

            if (ptvRestConnector != null)
                cache.put(user.getSessionProfile(), new ResourceCache(ptvRestConnector));
        }

        return ptvRestConnector;
    }

    private PTVMovilConnector createConnector() {
        PTVMovilConnector ptvRestConnector = null;
        try {
            IParamGSBusiness paramBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);

            ParamGSDTO param = paramBusiness.obtenerParametro(FinalParamGSEnum.PTV_REST_MOVIL_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                String url = param.getValor();
                String username = null;
                String passwd = null;
                String token = null;
                String contratoProvisional = null;
                String contratoOficial = null;

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.PTV_REST_MOVIL_USR);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    username = param.getValor();
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.PTV_REST_MOVIL_USR);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    passwd = param.getValor();
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.PTV_REST_MOVIL_TOKEN);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    token = param.getValor();
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.PTV_REST_MOVIL_CONTRATO_PROVISIONAL);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    contratoProvisional = param.getValor();
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.PTV_REST_MOVIL_CONTRATO_OFICIAL);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    contratoOficial = param.getValor();
                }

                ptvRestConnector = new PTVMovilConnector(url, username, passwd, token, contratoProvisional, contratoOficial);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return ptvRestConnector;
    }
}