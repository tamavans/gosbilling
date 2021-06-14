package es.gossan.gosbilling.facturas.bi.business;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.gosbilling.facturas.bi.dto.ImpuestoBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.ImpuestoBIMapper;

public class ImpuestoBIBusiness extends AdapterBasicBusiness<ImpuestoBIDTO, ImpuestoBIMapper> implements IImpuestoBIBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6369479330993314307L;
    private static final Logger logger = Logger.getLogger(ImpuestoBIBusiness.class);

    @Override
    public void init() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public ImpuestoBIDTO obtenerImpuestoConcepto(ImpuestoBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodConcepto() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error parametros");
        }
        try {
            List<ImpuestoBIDTO> l = getDao().obtenerImpuestoConcepto(dto);

            if (l != null && l.size() == 1) {
                return l.get(0);
            }

            if (l == null || l.isEmpty()) {
                logger.warn("El concepto no tiene impuesto asociado [" + String.valueOf(dto.getCodConcepto()) + "]");
                return null;
            }

            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Tiene más de un impuesto asociado [" + String.valueOf(dto.getCodConcepto()) + "]: " + String.valueOf(l.size()));
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Double obtenerImpuestoServicio(ImpuestoBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodServicio() == null || dto.getCodCatImpositiva() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error parametros");
        }
        try {
            return getDao().obtenerImpuestoServicio(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

}
