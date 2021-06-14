package es.gossan.gosbilling.cajas.co.business;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cajas.co.dto.ConceptosCajaCODTO;
import es.gossan.gosbilling.cajas.co.mapper.ConceptosCajaCOMapper;

public class ConceptosCajaCOBusiness extends AdapterBasicBusiness<ConceptosCajaCODTO, ConceptosCajaCOMapper> implements IConceptosCajaCOBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 1246175708484609203L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(ConceptosCajaCODTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CONCEPTOS_CAJA_CO_VALIDA_NOMBRE));
        }
    }

    @Override
    protected void beforeModify(ConceptosCajaCODTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CONCEPTOS_CAJA_CO_VALIDA_NOMBRE));
        }
    }

    @Override
    protected void beforeDelete(ConceptosCajaCODTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);

        Long uso = null;
        if (dto.getId().longValue() == 1 || dto.getId().longValue() == 2) {
            uso = 1l;
        } else {
            try {
                uso = getDao().conceptoEnUso(dto);
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        }
        if (uso != null && uso.longValue() > 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CONCEPTOS_CAJA_CO_VALIDA_ELIMINAR_CONCEPTO,
                    StringUtils.isBlank(dto.getName()) ? dto.getName() : ""));
        }

        uso = null;

    }
}