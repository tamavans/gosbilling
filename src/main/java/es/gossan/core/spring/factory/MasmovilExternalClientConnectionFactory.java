package es.gossan.core.spring.factory;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.utils.CachePool;
import es.gossan.core.utils.CallbackDead;
import es.gossan.gosbilling.integracion.masmovil.connector.MasmovilExternalClientConnector;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.it.masmovil.externalclient.client.Configuration;

public class MasmovilExternalClientConnectionFactory {

    private static final String FALTA_PARAMETRO = "Falta parámetro ";

    private static final int MAX_TIME_ALIVE = 1000 * 60 * 30; // 30 minutos

    private static final Logger logger = Logger.getLogger(MasmovilExternalClientConnectionFactory.class);

    public MasmovilExternalClientConnector connection() {
        MasmovilExternalClientConnector connector = (MasmovilExternalClientConnector) CachePool.service.getResource(this.getClass().getName(),
                MasmovilExternalClientConnector.class.getName());

        if (connector == null) {
            connector = createConnector();

            if (connector != null)
                CachePool.service.addResource(this.getClass().getName(), MasmovilExternalClientConnector.class.getName(), connector, MAX_TIME_ALIVE,
                        new CallbackDead() {
                            @Override
                            public Void call() {
                                try {
                                    MasmovilExternalClientConnector connector = (MasmovilExternalClientConnector) value;
                                    if (connector != null)
                                        connector.logout();
                                } catch (Exception e) {
                                    logger.error(e);
                                }
                                return null;
                            }
                        });
        }

        return connector;
    }

    private MasmovilExternalClientConnector createConnector() {
        MasmovilExternalClientConnector conn = null;
        try {
            IParamGSBusiness paramBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);

            ParamGSDTO param = paramBusiness.obtenerParametro(FinalParamGSEnum.MASMOVIL_EXTERNAL_CLIENT_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                String url = param.getValor();
                String usr = null;
                String pwd = null;
                String brandId = null;
                String certificatePkcs12Pathname = null;
                String certificatePkcs12Pwd = null;
                String certificateCaPathname = null;

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.MASMOVIL_EXTERNAL_CLIENT_USR);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    usr = param.getValor();
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            FALTA_PARAMETRO + FinalParamGSEnum.MASMOVIL_EXTERNAL_CLIENT_USR);
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.MASMOVIL_EXTERNAL_CLIENT_PWD);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    pwd = param.getValor();
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            FALTA_PARAMETRO + FinalParamGSEnum.MASMOVIL_EXTERNAL_CLIENT_PWD);
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.MASMOVIL_EXTERNAL_CLIENT_BRAND_ID);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    brandId = param.getValor();
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            FALTA_PARAMETRO + FinalParamGSEnum.MASMOVIL_EXTERNAL_CLIENT_BRAND_ID);
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.MASMOVIL_EXTERNAL_CLIENT_CERTIFICATE_PKCS12_PATHNAME);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    certificatePkcs12Pathname = param.getValor();
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            FALTA_PARAMETRO + FinalParamGSEnum.MASMOVIL_EXTERNAL_CLIENT_CERTIFICATE_PKCS12_PATHNAME);
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.MASMOVIL_EXTERNAL_CLIENT_CERTIFICATE_PKCS12_PWD);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    certificatePkcs12Pwd = param.getValor();
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            FALTA_PARAMETRO + FinalParamGSEnum.MASMOVIL_EXTERNAL_CLIENT_CERTIFICATE_PKCS12_PWD);
                }

                param = paramBusiness.obtenerParametro(FinalParamGSEnum.MASMOVIL_EXTERNAL_CLIENT_CERTIFICATE_CA_PATHNAME);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    certificateCaPathname = param.getValor();
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            FALTA_PARAMETRO + FinalParamGSEnum.MASMOVIL_EXTERNAL_CLIENT_CERTIFICATE_CA_PATHNAME);
                }

                Configuration
                        .setDefaultHttpClient(Configuration.buildHttpsClient(certificatePkcs12Pathname, certificatePkcs12Pwd, certificateCaPathname));

                conn = new MasmovilExternalClientConnector(url, usr, pwd, brandId);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return conn;
    }
}