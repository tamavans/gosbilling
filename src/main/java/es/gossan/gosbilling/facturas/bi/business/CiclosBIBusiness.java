package es.gossan.gosbilling.facturas.bi.business;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.facturas.bi.bean.TiposCicloEnum;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.CiclosBIMapper;

public class CiclosBIBusiness extends AdapterBasicBusiness<CiclosBIDTO, CiclosBIMapper> implements ICiclosBIBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -15122194625341026L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(CiclosBIDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validar(dto);
    }

    @Override
    protected void beforeModify(CiclosBIDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validar(dto);
    }

    @Override
    protected void beforeDelete(CiclosBIDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        Long dependencias = null;
        try {
            dependencias = getDao().validarBorrado(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error al comprobar las dependencias del ciclo con los periodos");
        }
        if (dependencias != null && dependencias.longValue() > 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ALTA_CICLO_BI_VALIDAR_BORRAR));
        }
    }

    private void validar(CiclosBIDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getName()) || dto.getName().length() > 100) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ALTA_CICLO_BI_VALIDAR_NOMBRE));
        }

        if (StringUtils.isBlank(dto.getPeriodicidad()) || TiposCicloEnum.inverse(dto.getPeriodicidad()) == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ALTA_CICLO_BI_VALIDAR_PERIODICIDAD));
        }

    }
}
