package es.gossan.gosbilling.almacen.cc.business;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOModeloCCDTO;
import es.gossan.gosbilling.almacen.cc.mapper.IVCTOModeloCCMapper;

public class IVCTOModeloCCBusiness extends AdapterBasicBusiness<IVCTOModeloCCDTO, IVCTOModeloCCMapper> implements IIVCTOModeloCCBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -6875703081940197365L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(IVCTOModeloCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validar(dto);
    }

    @Override
    protected void beforeModify(IVCTOModeloCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validar(dto);
    }

    private void validar(IVCTOModeloCCDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_NOMBRE));
        }
        if (dto.getNumPuertos() < 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_PUERTO));
        }
    }
}