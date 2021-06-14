package es.gossan.gosbilling.cajas.co.business;

import java.util.List;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.cajas.co.dto.ArqueosCODTO;
import es.gossan.gosbilling.cajas.co.mapper.ArqueosCOMapper;

public class ArqueosCOBusiness extends AdapterBasicBusiness<ArqueosCODTO, ArqueosCOMapper> implements IArqueosCOBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 5695417577274722621L;

    @Override
    public void init() {
    }

    public List<ArqueosCODTO> obtenerMonedasArqueo() throws BusinessException {
        try {
            return getDao().obtenerMonedasArqueo();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }
}