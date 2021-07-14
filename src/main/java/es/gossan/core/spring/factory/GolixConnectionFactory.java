package es.gossan.core.spring.factory;

import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.SessionProfileEnum;
import es.gossan.gosbilling.integration.alea.golix.connector.GolixConnector;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class GolixConnectionFactory {

    private static final Logger logger = Logger.getLogger(GolixConnectionFactory.class);

    private static final Map<SessionProfileEnum, GolixConnector> cache;

    static {
        cache = new TreeMap<>();
    }

    public GolixConnector connection() {
        GolixConnector conn = null;
        GosUser user = JSFUtils.instance.getUser();
        if (user != null) {
            conn = cache.get(user.getSessionProfile());
            if (conn == null) {
                conn = createConnector();
                if (conn != null)
                    cache.put(user.getSessionProfile(), conn);
            }
        }
        return conn;
    }

    private GolixConnector createConnector() {
        GolixConnector conn = null;
        try {
            IParamGSBusiness paramBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);

            ParamGSDTO param = paramBusiness.obtenerParametro(FinalParamGSEnum.GOLIX_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                String url = param.getValor();
                String username = null;
                String passwd = null;
                String perfil = null;

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.GOLIX_USERNAME);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    username = param.getValor();
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.GOLIX_PASSWD);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    passwd = param.getValor();
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.GOLIX_PERFIL);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    perfil = param.getValor();
                }

                conn = new GolixConnector(url, username, passwd, perfil);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return conn;
    }

}
