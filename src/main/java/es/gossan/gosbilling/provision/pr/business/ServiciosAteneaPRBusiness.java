package es.gossan.gosbilling.provision.pr.business;

import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.provision.pr.dto.ServiciosAteneaPRDTO;
import es.gossan.gosbilling.provision.pr.mapper.ServiciosAteneaPRMapper;

public class ServiciosAteneaPRBusiness extends AdapterBasicBusiness<ServiciosAteneaPRDTO, ServiciosAteneaPRMapper>
        implements IServiciosAteneaPRBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -4095310134807839554L;

    @Override
    public void init() {
    }

    @Override
    public Map<Long, ServiciosAteneaPRDTO> mapServicicesByPackage(long codPaquete) throws BusinessException {
        List<ServiciosAteneaPRDTO> servicios = null;
        try {
            servicios = getDao().findByPackage(codPaquete);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        if (servicios != null && !servicios.isEmpty()) {
            Map<Long, ServiciosAteneaPRDTO> map = new HashMap<>();
            for (ServiciosAteneaPRDTO item : servicios)
                map.put(item.getCodServicio(), item);
            return map;
        }
        return Collections.emptyMap();
    }
}