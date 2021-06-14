package es.gossan.gosbilling.integration.atenea;

import java.io.Serializable;
import java.util.Optional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.it.atenea.AteneaServiceFactory;

public interface CreateAteneaFactory extends Serializable {

    Optional<AteneaServiceFactory> getInstance(Optional<DomainDTO> domain) throws BusinessException;
}
