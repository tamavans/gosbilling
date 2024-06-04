package es.gossan.core.spring.factory;

import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.ConnectionProfileEnum;
import es.gossan.core.utils.Constantes;
import es.gossan.gosbilling.integration.mq.connector.GossanMQConnector;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class GossanMQConnectionFactory {

    private static final Logger logger = Logger.getLogger(GossanMQConnector.class);

    private static final Map<ConnectionProfileEnum, GossanMQConnector> cache;

    static {
        cache = new TreeMap<ConnectionProfileEnum, GossanMQConnector>();
    }

    public GossanMQConnector connection() {
        GossanMQConnector conn = null;
        GosUserDTO user = JSFUtils.instance.getUser();
        if (user != null) {
            conn = cache.get(user.getConnectionProfile());
            if (conn == null) {
                conn = createConnector();
                if (conn != null)
                    cache.put(user.getConnectionProfile(), conn);
            }
        }
        return conn;
    }

    private GossanMQConnector createConnector() {
        GossanMQConnector conn = null;
        try {
            IParamGSBusiness paramBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);

            ParamGSDTO param = paramBusiness.obtenerParametro(FinalParamGSEnum.GOSSAN_MQ_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                String url = param.getValor();
                String username = null;
                String passwd = null;

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.GOSSAN_MQ_USERNAME);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    username = param.getValor();
                }
                param = paramBusiness.obtenerParametro(FinalParamGSEnum.GOSSAN_MQ_PASSWD);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    passwd = param.getValor();
                }

                param = null;
                conn = new GossanMQConnector(url, username, passwd);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return conn;
    }
}
