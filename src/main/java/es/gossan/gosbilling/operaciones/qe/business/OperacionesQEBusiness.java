package es.gossan.gosbilling.operaciones.qe.business;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.gosbilling.operaciones.qe.dto.OperacionesQEDTO;
import es.gossan.gosbilling.operaciones.qe.mapper.OperacionesQEMapper;

@Deprecated
public class OperacionesQEBusiness extends AdapterBasicBusiness<OperacionesQEDTO, OperacionesQEMapper> implements IOperacionesQEBusiness {
    /**
     * serial uid
     * 
     */
    private static final long serialVersionUID = -6896024588183705441L;

    @Override
    public void init() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public int rehabilitarAbonado(OperacionesQEDTO dto) throws BusinessException {

        if (dto == null || dto.getCodCodigo() == null || dto.getCodOperacion() == null || dto.getCodSec() == null || dto.getCodTabla() == null
                || dto.getCodSecundario() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetro");
        }

        try {
            return getDao().rehabilitarAbonado(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }
}