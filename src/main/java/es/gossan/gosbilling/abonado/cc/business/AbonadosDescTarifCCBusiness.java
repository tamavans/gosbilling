package es.gossan.gosbilling.abonado.cc.business;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosDescTarifCCDTO;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadosDescTarifCCMapper;

public class AbonadosDescTarifCCBusiness extends AdapterBasicBusiness<AbonadosDescTarifCCDTO, AbonadosDescTarifCCMapper>
        implements IAbonadosDescTarifCCBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 8009382843768900923L;

    @Override
    public void init() {
    }

    @Override
    protected AbonadosDescTarifCCDTO doModify(AbonadosDescTarifCCDTO dto) throws BusinessInternalException {
        AbonadosDescTarifCCDTO original = doFindById(dto);
        if (!original.equals(dto)) {
            return super.doModify(dto);
        }
        return dto;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Long> descuentosPorFechas(AbonadosDescTarifCCDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null || dto.getAbonado().getFecDesde() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }

        try {
            return getDao().descuentosPorFechas(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AbonadosDescTarifCCDTO> obtenerDescuentosAbonado(AbonadosDescTarifCCDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }

        try {
            return getDao().obtenerDescuentosAbonado(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }
}