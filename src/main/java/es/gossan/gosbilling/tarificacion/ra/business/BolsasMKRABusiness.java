package es.gossan.gosbilling.tarificacion.ra.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.BolsasMKRADTO;
import es.gossan.gosbilling.tarificacion.ra.mapper.BolsasMKRAMapper;

public class BolsasMKRABusiness extends AdapterBasicBusiness<BolsasMKRADTO, BolsasMKRAMapper> implements IBolsasMKRABusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 7844608810788936278L;

    @Override
    public void init() {
    }
}