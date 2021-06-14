package es.gossan.gosbilling.abonado.cc.business;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoConsumoMinimoCCDTO;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadoConsumoMinimoCCMapper;

public class AbonadoConsumoMinimoCCBusiness extends AdapterBasicBusiness<AbonadoConsumoMinimoCCDTO, AbonadoConsumoMinimoCCMapper> implements
        IAbonadoConsumoMinimoCCBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -5961579664404427638L;

    @Override
    public void init() {
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AbonadoConsumoMinimoCCDTO> obtenerVigente(AbonadoConsumoMinimoCCDTO dto) throws BusinessException {

        if (dto == null || dto.getCodAbonado() == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().obtenerVigente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void cambiarAbonadoCliente(AbonadoConsumoMinimoCCDTO dto) throws BusinessException {

        if (dto == null || dto.getCodAbonado() == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().cambiarAbonadoCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }
}