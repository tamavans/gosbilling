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
import es.gossan.gosbilling.integration.intranet.connector.GossanIntranetConnector;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class GossanIntranetConnectionFactory {

    private static final Logger logger = Logger.getLogger(GossanIntranetConnectionFactory.class);

    private static final Map<ConnectionProfileEnum, GossanIntranetConnector> cache;

    static {
        cache = new TreeMap<ConnectionProfileEnum, GossanIntranetConnector>();
    }

    public GossanIntranetConnector connection() {
        GossanIntranetConnector conn = null;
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

    private GossanIntranetConnector createConnector() {
        GossanIntranetConnector conn = null;
        try {
            IParamGSBusiness paramBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);

            ParamGSDTO param = paramBusiness.obtenerParametro(FinalParamGSEnum.INTRANET_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                String url = param.getValor();
                String token = null;
                String datasource = null;

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.INTRANET_TOKEN);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    token = param.getValor();
                }
                param = paramBusiness.obtenerParametro(FinalParamGSEnum.INTRANET_DATASOURCE);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    datasource = param.getValor();
                }

                param = null;
                conn = new GossanIntranetConnector(url, token, datasource);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return conn;
    }
}
