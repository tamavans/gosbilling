package es.gossan.gosbilling.provision.pr.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.provision.pr.dto.Libro340PRDTO;
import es.gossan.gosbilling.provision.pr.mapper.Libro340PRMapper;

public class Libro340PRBusiness extends AdapterBasicBusiness<Libro340PRDTO, Libro340PRMapper> implements ILibro340PRBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -2785000063447876623L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(Libro340PRDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
    }

    @Override
    protected void beforeModify(Libro340PRDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
    }

    @Override
    public Integer consultaSecuencia(Libro340PRDTO dto) throws BusinessException {
        if (dto == null || dto.getEjercicio() == null || dto.getPeriodo() == null || dto.getEjercicio().intValue() <= 0
                || dto.getPeriodo().intValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }
        try {
            return getDao().consultaSecuencia(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }
}