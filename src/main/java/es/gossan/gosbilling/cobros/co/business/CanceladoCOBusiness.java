package es.gossan.gosbilling.cobros.co.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.gosbilling.cobros.co.dto.CanceladoCODTO;
import es.gossan.gosbilling.cobros.co.mapper.CanceladoCOMapper;

public class CanceladoCOBusiness extends AdapterBasicBusiness<CanceladoCODTO, CanceladoCOMapper> implements ICanceladoCOBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -1548760620551861661L;

    @Override
    public void init() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Double totalDeudaCancelada(CanceladoCODTO dto) throws BusinessException {
        Double deuda = null;

        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        try {
            deuda = getDao().totalDeudaCancelada(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return deuda;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<CanceladoCODTO> obtenerDeudaCancelada(CanceladoCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().obtenerDeudaCancelada(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateCambioFactura(CanceladoCODTO dto) throws BusinessException {
        if (dto == null || dto.getNumFacInterno() == null || StringUtils.isBlank(dto.getNumFactura())) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
        }
        try {
            getDao().updateCambioFactura(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), be);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long obtenerNumEjecucion() throws BusinessException {
        try {
            return getDao().obtenerNumEjecucion();
        } catch (Exception e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }
}