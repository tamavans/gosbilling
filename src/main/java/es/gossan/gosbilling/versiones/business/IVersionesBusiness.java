package es.gossan.gosbilling.versiones.business;

import java.util.List;

import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.gosbilling.versiones.dto.VersionesDTO;

public interface IVersionesBusiness {

    void init();

    VersionesDTO getLastVersion() throws BusinessInternalException;

    VersionesDTO getByVersion(VersionesDTO criteria) throws BusinessInternalException;

    VersionesDTO getByFecDesde(VersionesDTO criteria) throws BusinessInternalException;

    List<VersionesDTO> getAll() throws BusinessInternalException;
}
