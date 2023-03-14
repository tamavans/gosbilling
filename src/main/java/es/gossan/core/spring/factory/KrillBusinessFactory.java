package es.gossan.core.spring.factory;

import org.apache.commons.lang3.StringUtils;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.integracion.krill.business.IKrillBusiness;
import es.gossan.gosbilling.integracion.krill.business.KrillRESTBusiness;
import es.gossan.gosbilling.integracion.krill.business.KrillWSBusiness;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class KrillBusinessFactory {

    public IKrillBusiness business() throws BusinessException {
        IParamGSBusiness paramBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);

        ParamGSDTO param = paramBusiness.obtenerParametro(FinalParamGSEnum.KRILL_URL);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            return new KrillWSBusiness(paramBusiness);
        }

        return new KrillRESTBusiness(paramBusiness);
    }
}