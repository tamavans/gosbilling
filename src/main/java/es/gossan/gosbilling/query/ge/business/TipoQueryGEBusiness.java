package es.gossan.gosbilling.query.ge.business;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.query.ge.dto.TipoQueryGEDTO;
import es.gossan.gosbilling.query.ge.mapper.TipoQueryGEMapper;

public class TipoQueryGEBusiness extends AdapterBasicBusiness<TipoQueryGEDTO, TipoQueryGEMapper> implements ITipoQueryGEBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -8944876887301435401L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(TipoQueryGEDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validar(dto);
    }

    @Override
    protected void beforeModify(TipoQueryGEDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validar(dto);
    }

    private void validar(TipoQueryGEDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_TIPO_QUERY_VALIDAR_NOMBRE));
        }
    }
}