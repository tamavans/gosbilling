package es.gossan.gosbilling.integration.atenea;

import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.AteneaServiceFactoryImpl;
import es.gossan.it.atenea.ITimeOutNotification;
import es.gossan.it.atenea.model.security.AutenticationData;

public class CreateAteneaFactoryImpl implements CreateAteneaFactory {

    /**
     * 
     */
    private static final long serialVersionUID = 6267284501701753740L;
    private static final Logger LOGGER = Logger.getLogger(CreateAteneaFactoryImpl.class);
    private IParamGSBusiness paramGSBusiness;
    private ITimeOutNotification timeOutNotification;

    public Optional<AteneaServiceFactory> getInstance(Optional<DomainDTO> domain) throws BusinessException {

        AteneaServiceFactory service = null;

        if (domain.isPresent() && domain.get().getId() != null) {
            service = createAteneaService(String.valueOf(domain.get().getId()));
        }

        if (service == null) {
            service = createAteneaService("");
        }
        return Optional.ofNullable(service);
    }

    private AteneaServiceFactory createAteneaService(String suffix) throws BusinessException {
        ParamGSDTO urlService = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ATENEA_SRV_URL + suffix);
        if (urlService != null && !StringUtils.isBlank(urlService.getValor())) {

            AutenticationData authData = new AutenticationData();
            authData.setUrl(paramGSBusiness.obtenerParametro(FinalParamGSEnum.ATENEA_AUTH_URL + suffix).getValor());
            authData.setUsername(paramGSBusiness.obtenerParametro(FinalParamGSEnum.ATENEA_AUTH_USR + suffix).getValor());
            authData.setPassword(paramGSBusiness.obtenerParametro(FinalParamGSEnum.ATENEA_AUTH_PWD + suffix).getValor());
            authData.setClientId(paramGSBusiness.obtenerParametro(FinalParamGSEnum.ATENEA_AUTH_CLI + suffix).getValor());
            authData.setClientSecret(paramGSBusiness.obtenerParametro(FinalParamGSEnum.ATENEA_AUTH_CLI_SECRET + suffix).getValor());
            authData.setScope(paramGSBusiness.obtenerParametro(FinalParamGSEnum.ATENEA_AUTH_SCOPE + suffix).getValor());

            return new AteneaServiceFactoryImpl(urlService.getValor(), authData, Optional.of(new es.gossan.it.connection.ConnectionLogger() {

                private final String profile = authData.getUsername();

                @Override
                public void log(String message) {
                    LOGGER.info(String.format("[%s]: %s", profile, message));
                }
            }), Optional.of(timeOutNotification));
        }
        return null;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setTimeOutNotification(ITimeOutNotification timeOutNotification) {
        this.timeOutNotification = timeOutNotification;
    }

}
