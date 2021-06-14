package es.gossan.gosbilling.comercial.mk.business;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.comercial.mk.dto.RegCuadranteDescuentoMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.RegCuadranteDescuentoMKMapper;

public class RegCuadranteDescuentoMKBusiness extends AdapterBasicBusiness<RegCuadranteDescuentoMKDTO, RegCuadranteDescuentoMKMapper> implements
        IRegCuadranteDescuentoMKBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2038243481168596097L;

    @Override
    public void init() {
    }

    @Override
    protected void afterCreate(RegCuadranteDescuentoMKDTO dto, RegCuadranteDescuentoMKDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);

        if (dto.getCodLinea() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }

        if (dto.getCuadrante() == null || dto.getCuadrante().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }

        if (StringUtils.isBlank(dto.getIndTipoDescuento())
                || (!"M".equalsIgnoreCase(dto.getIndTipoDescuento()) && !"P".equalsIgnoreCase(dto.getIndTipoDescuento()))) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }

        if (dto.getImpDescuento() == null || dto.getImpDescuento().doubleValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
    }

    @Override
    protected void beforeModify(RegCuadranteDescuentoMKDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se informado el dto de entrada - dao: "
                    + getDao().getClass().getName());
        }
    }
}