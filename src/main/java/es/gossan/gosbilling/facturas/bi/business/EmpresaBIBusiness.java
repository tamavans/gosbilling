package es.gossan.gosbilling.facturas.bi.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.facturas.bi.dto.EmpresaBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.EmpresaBIMapper;

public class EmpresaBIBusiness extends AdapterBasicBusiness<EmpresaBIDTO, EmpresaBIMapper> implements IEmpresaBIBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6369479330993314307L;

    @Override
    public void init() {
    }

}
