package es.gossan.gosbilling.incidencias.sp.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.SubIncidenciaSPDTO;
import es.gossan.gosbilling.incidencias.sp.mapper.SubIncidenciaSPMapper;

/**
 * 
 * @author jmsanchezmartagon
 * 
 */
public class SubIncidenciaSPBusiness extends AdapterBasicBusiness<SubIncidenciaSPDTO, SubIncidenciaSPMapper> implements ISubIncidenciaSPBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -8508291810411179201L;

    @Override
    public void init() {
    }

}