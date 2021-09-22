package es.gossan.core.spring.factory;

import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.SessionProfileEnum;
import es.gossan.gosbilling.integration.ptv.connector.PTVConnector;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class PTVConnectionFactory {

    private static final Logger logger = Logger.getLogger(PTVConnectionFactory.class);

    private static final Map<SessionProfileEnum, PTVConnector> cache;

    static {
        cache = new TreeMap<>();
    }

    public PTVConnector connection() {
        PTVConnector conn = null;
        GosUser user = JSFUtils.instance.getUser();
        conn = cache.get(user.getSessionProfile());
        if (conn == null) {
            conn = createConnector();
            if (conn != null)
                cache.put(user.getSessionProfile(), conn);
        }

        return conn;
    }

    private PTVConnector createConnector() {
        PTVConnector conn = null;
        try {
            IParamGSBusiness paramBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);

            ParamGSDTO param = paramBusiness.obtenerParametro(FinalParamGSEnum.PTV_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                String url = param.getValor();
                String httpUsername = null;
                String httpPasswd = null;
                String username = null;
                String passwd = null;
                String token = null;
                String contrato = null;

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.PTV_HTTP_USR);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    httpUsername = param.getValor();
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.PTV_HTTP_PWD);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    httpPasswd = param.getValor();
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.PTV_USR);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    username = param.getValor();
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.PTV_PWD);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    passwd = param.getValor();
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.PTV_TOKEN);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    token = param.getValor();
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.PTV_CONTRATO);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    contrato = param.getValor();
                }

                conn = new PTVConnector(url, httpUsername, httpPasswd, username, passwd, token, contrato);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return conn;
    }
}