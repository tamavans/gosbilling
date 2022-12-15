package es.gossan.gosbilling.integracion.masmovil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.integracion.masmovil.connector.MasmovilExternalClientConnector;
import es.gossan.it.masmovil.externalclient.client.api.InventoryApi;
import es.gossan.it.masmovil.externalclient.client.model.ItemPackage;
import es.gossan.it.masmovil.externalclient.client.model.PackageStatusEnum;
import es.gossan.it.masmovil.externalclient.client.model.SearchPackagesRequest;
import es.gossan.it.masmovil.externalclient.client.model.SearchPackagesResponse;

public class MasmovilExternalClientBusiness implements IMasmovilExternalClientBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 3792011851751561894L;
    private static final Logger LOGGER = LogManager.getLogger(MasmovilExternalClientBusiness.class);

    private MasmovilExternalClientConnector masmovilExternalClientConnector;

    private InventoryApi inventoryApi;

    public void init() {
        try {
            if (masmovilExternalClientConnector != null) {
                inventoryApi = new InventoryApi(masmovilExternalClientConnector.getUrl());
            }
        } catch (Exception ex) {
            LOGGER.error(ex.getMessage(), ex);
        }
    }

    @Override
    public List<ItemPackage> searchPackages() throws BusinessException, RuleException {
        try {
            List<ItemPackage> listItemPackage = new ArrayList<>();

            if (masmovilExternalClientConnector != null) {

                SearchPackagesRequest searchPackagesRequest = new SearchPackagesRequest();

                searchPackagesRequest.setWsSessionId(masmovilExternalClientConnector.login().getWsSessionId());
                searchPackagesRequest.setEntriesPerPage(100);
                searchPackagesRequest.setPage(1);
                searchPackagesRequest.setStatus(String.valueOf(PackageStatusEnum.ACTIVE.getValue()));

                SearchPackagesResponse searchPackagesResponse;

                do {
                    searchPackagesResponse = inventoryApi.searchPackages(searchPackagesRequest);

                    listItemPackage.addAll(searchPackagesResponse.getItemList());

                    searchPackagesRequest.setPage(searchPackagesRequest.getPage() + 1);
                } while (searchPackagesResponse.getLast().equals(Boolean.FALSE));
            }

            Collections.sort(listItemPackage, new Comparator<ItemPackage>() {

                @Override
                public int compare(ItemPackage o1, ItemPackage o2) {

                    if (o1.getName() == null) {
                        return -1;
                    }

                    if (o2.getName() == null) {
                        return 1;
                    }

                    return o1.getName().compareTo(o2.getName());
                }
            });

            return listItemPackage;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    public void setMasmovilExternalClientConnector(MasmovilExternalClientConnector masmovilExternalClientConnector) {
        this.masmovilExternalClientConnector = masmovilExternalClientConnector;
    }
}
