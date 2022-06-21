package es.gossan.gosbilling.integracion.masmovil;

import java.io.Serializable;
import java.util.Optional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.it.masmovil.client.model.CatalogResponse;

public interface IMasMovilCommunityBusiness extends Serializable {

    Optional<CatalogResponse> getCatalogue() throws BusinessException, RuleException;
}
