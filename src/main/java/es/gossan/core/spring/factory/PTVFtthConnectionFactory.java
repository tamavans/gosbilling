package es.gossan.core.spring.factory;

import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.SessionProfileEnum;
import es.gossan.gosbilling.integration.ptv.ftth.connector.PTVFtthConnector;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class PTVFtthConnectionFactory {

    private static final Logger logger = Logger.getLogger(PTVFtthConnectionFactory.class);

    private static final Map<SessionProfileEnum, PTVFtthConnector> cache;

    static {
        cache = new TreeMap<>();
    }

    public PTVFtthConnector connection() {
        PTVFtthConnector conn = null;
        GosUser user = JSFUtils.instance.getUser();
        conn = cache.get(user.getSessionProfile());
        if (conn == null) {
            conn = createConnector();
            if (conn != null)
                cache.put(user.getSessionProfile(), conn);
        }

        return conn;
    }

    private PTVFtthConnector createConnector() {
        PTVFtthConnector conn = null;
        try {
            IParamGSBusiness paramBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);

            ParamGSDTO param = paramBusiness.obtenerParametro(FinalParamGSEnum.PTV_FTTH_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                String url = param.getValor();
                String username = null;
                String passwd = null;
                String token = null;

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.PTV_FTTH_USR);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    username = param.getValor();
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.PTV_FTTH_PWD);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    passwd = param.getValor();
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.PTV_FTTH_TOKEN);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    token = param.getValor();
                }

                conn = new PTVFtthConnector(url, username, passwd, token);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return conn;
    }
}