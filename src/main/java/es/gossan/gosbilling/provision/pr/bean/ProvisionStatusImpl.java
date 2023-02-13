package es.gossan.gosbilling.provision.pr.bean;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class ProvisionStatusImpl implements IProvisionStatus {

    private Logger logger = Logger.getLogger(ProvisionStatusImpl.class);

    private IParamGSBusiness paramGSBusiness;
    private Set<ProvisionEnum> provisionesActivas = null;

    public void init() {
        provisionesActivas = new TreeSet<>();

        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_FELIX);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                provisionesActivas.add(ProvisionEnum.FELIX);

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GS_KWS_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                provisionesActivas.add(ProvisionEnum.KRILL);
            } else {
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.KRILL_URL);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    provisionesActivas.add(ProvisionEnum.KRILL);
                }
            }

            if (isActive(FinalParamGSEnum.ATENEA_AUTH_URL))
                provisionesActivas.add(ProvisionEnum.ATENEA);

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIRE_MOVIL_WSDL);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                provisionesActivas.add(ProvisionEnum.AIRENETWORK);

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOLIX_URL);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                provisionesActivas.add(ProvisionEnum.GOLIX);

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PTV_REST_MOVIL_URL);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                provisionesActivas.add(ProvisionEnum.PTV_MOVIL);

        } catch (RuleException | BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    public boolean isActive(FinalParamGSEnum key) throws RuleException, BusinessException {
        ParamGSDTO filterKey = new ParamGSDTO();
        filterKey.setKey(String.format("%s%%", key.name()));
        List<ParamGSDTO> list = paramGSBusiness.find(filterKey);

        return list != null && !list.isEmpty();
    }

    @Override
    public boolean isActive(ProvisionEnum provision) {
        return provisionesActivas.contains(provision);
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
