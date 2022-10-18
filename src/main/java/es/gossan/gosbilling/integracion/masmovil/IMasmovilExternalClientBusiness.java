package es.gossan.gosbilling.integracion.masmovil;

import java.io.Serializable;
import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.it.masmovil.externalclient.client.model.ItemPackage;

public interface IMasmovilExternalClientBusiness extends Serializable {

    List<ItemPackage> searchPackages() throws BusinessException, RuleException;
}
