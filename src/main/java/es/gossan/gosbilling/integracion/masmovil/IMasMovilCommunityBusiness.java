package es.gossan.gosbilling.integracion.masmovil;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.it.masmovil.client.model.AccountRow;
import es.gossan.it.masmovil.client.model.AssetListRows;
import es.gossan.it.masmovil.client.model.CatalogResponse;

public interface IMasMovilCommunityBusiness extends Serializable {

    Optional<CatalogResponse> getCatalogue() throws BusinessException, RuleException;

    Optional<AccountRow> findCustomer(ClienteCCDTO cliente) throws BusinessException;

    List<AssetListRows> getAssetHierarchy(String customerId) throws BusinessException;
}
