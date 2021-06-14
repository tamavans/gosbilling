package es.gossan.gosbilling.provision.pr.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.provision.pr.dto.FelixTemplatePRDTO;
import es.gossan.gosbilling.provision.pr.mapper.FelixTemplatePRMapper;

public class FelixTemplatePRBusiness extends AdapterBasicBusiness<FelixTemplatePRDTO, FelixTemplatePRMapper> implements IFelixTemplatePRBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6758421450468727469L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(FelixTemplatePRDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validar(dto);
    }

    @Override
    protected void beforeModify(FelixTemplatePRDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validar(dto);
    }

    @Override
    public void saveAll(List<FelixTemplatePRDTO> list) throws BusinessException, RuleException {
        // validamos
        if (list != null) {
            for (FelixTemplatePRDTO d : list) {
                validar(d);
            }
        }

        // borramos
        try {
            getDao().deleteAll(null);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getMessage());
        }

        // creamos
        if (list != null) {
            for (FelixTemplatePRDTO d : list) {
                try {
                    doCreate(d);
                } catch (BusinessInternalException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getMessage());
                }
            }
        }
    }

    private void validar(FelixTemplatePRDTO dto) throws RuleException {
        if (dto.getId() == null) {
            throw new RuleException("Es obligatorio informar el código de la plantilla");
        }
        if (StringUtils.isBlank(dto.getFelixName())) {
            throw new RuleException("Es obligatorio informar el nombre de la plantilla en felix");
        }
    }
}
