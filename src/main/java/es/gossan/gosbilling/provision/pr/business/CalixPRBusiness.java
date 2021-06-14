package es.gossan.gosbilling.provision.pr.business;

import java.util.List;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.provision.pr.mapper.CalixPRMapper;
import es.gossan.pr.dto.CalixPRDTO;

public class CalixPRBusiness extends AdapterBasicBusiness<CalixPRDTO, CalixPRMapper> implements ICalixPRBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 517602050475307154L;

    @Override
    public void init() {
    }

    @Override
    public List<CalixPRDTO> findByLocalidad(final long localidad) throws BusinessException {
        List<CalixPRDTO> list = null;
        try {
            list = getDao().findByLocalidad(new CalixPRDTO() {
                private static final long serialVersionUID = -7087258011651525514L;

                @SuppressWarnings("unused")
                public Long getLocalidad() {
                    return new Long(localidad);
                }
            });
        } catch (Exception ex) {
            throw new BusinessException(ex.getMessage(), ex);
        }
        return list;
    }

}