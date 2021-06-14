package es.gossan.gosbilling.comercial.mk.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteGRPImpresionMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.PaqueteGRPImpresionMKMapper;

public class PaqueteGRPImpresionMKBusiness extends AdapterBasicBusiness<PaqueteGRPImpresionMKDTO, PaqueteGRPImpresionMKMapper> implements
        IPaqueteGRPImpresionMKBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -797728797425852498L;

    @Override
    public void init() {

    }

    @Override
    public void deleteByPackage(PaqueteGRPImpresionMKDTO p) throws BusinessException {
        try {
            getDao().deleteByPackage(p);
        } catch (Exception ex) {
            throw new BusinessException(ex.getMessage(), ex);
        }
    }
}