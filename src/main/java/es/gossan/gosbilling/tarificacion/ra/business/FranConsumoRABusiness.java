package es.gossan.gosbilling.tarificacion.ra.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.FranConsumoRADTO;
import es.gossan.gosbilling.tarificacion.ra.mapper.FranConsumoRAMapper;

public class FranConsumoRABusiness extends AdapterBasicBusiness<FranConsumoRADTO, FranConsumoRAMapper> implements IFranConsumoRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -961684590500837363L;

    @Override
    public void init() {
    }
}