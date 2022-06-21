package es.gossan.core.spring.factory;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.utils.CachePool;
import es.gossan.gosbilling.integracion.masmovil.connector.MasmovilCommunityConnector;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class MasmovilCommunityConnectionFactory {

    private static final int MAX_TIME_ALIVE = 1000 * 60 * 30; // 30 minutos

    private static final Logger logger = Logger.getLogger(MasmovilCommunityConnectionFactory.class);

    public MasmovilCommunityConnector connection() {
        MasmovilCommunityConnector connector = (MasmovilCommunityConnector) CachePool.service.getResource(this.getClass().getName(),
                MasmovilCommunityConnector.class.getName());

        if (connector == null) {
            connector = createConnector();

            if (connector != null)
                CachePool.service.addResource(this.getClass().getName(), MasmovilCommunityConnector.class.getName(), connector, MAX_TIME_ALIVE);
        }

        return connector;
    }

    private MasmovilCommunityConnector createConnector() {
        MasmovilCommunityConnector conn = null;
        try {
            IParamGSBusiness paramBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);

            ParamGSDTO param = paramBusiness.obtenerParametro(FinalParamGSEnum.MASMOVIL_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                String url = param.getValor();
                String username = null;
                String passwd = null;
                String domain = null;

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.MASMOVIL_USR);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    username = param.getValor();
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Falta parámetro " + FinalParamGSEnum.MASMOVIL_USR);
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.MASMOVIL_PWD);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    passwd = param.getValor();
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Falta parámetro " + FinalParamGSEnum.MASMOVIL_PWD);
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.MASMOVIL_DOMAIN);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    domain = param.getValor();
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Falta parámetro " + FinalParamGSEnum.MASMOVIL_DOMAIN);
                }

                conn = new MasmovilCommunityConnector(url, username, passwd, domain);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return conn;
    }
}