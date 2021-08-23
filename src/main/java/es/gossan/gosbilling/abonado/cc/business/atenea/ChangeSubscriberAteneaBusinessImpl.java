package es.gossan.gosbilling.abonado.cc.business.atenea;

import java.util.List;
import java.util.Optional;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.bean.atenea.GetUpdateCustomerRequest;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.integration.atenea.CreateAteneaFactory;
import es.gossan.gosbilling.provision.pr.bean.ProvisionEnum;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.service.line.ChangeCustomerLineService;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ChangeSubscriberAteneaBusinessImpl implements ChangeSubscriberAteneaBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -9087531114544966915L;

    private CreateAteneaFactory createAteneaFactory;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IClienteCCBusiness clienteCCBusiness;

    public void changeCustomer(AbonadosCCDTO subscriber) throws RuleException, BusinessException {

        abonadosCCBusiness.cambiarAbonoCliente(subscriber);

        changeAteneaSubscriber(subscriber);
    }

    private void changeAteneaSubscriber(AbonadosCCDTO subscriber) throws BusinessException, RuleException {
        AbonadosCCDTO origenSubscriber = abonadosCCBusiness.findById(new AbonadosCCDTO(subscriber.getId()));

        Optional<AteneaServiceFactory> serviceFactory = createAteneaFactory
                .getInstance(abonadosCCBusiness.obtenerDominio(new AbonadosCCDTO(subscriber.getId())));

        if (!serviceFactory.isPresent())
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));

        try {
            ChangeCustomerLineService changeCustomerService = serviceFactory.get().createChangeCustomerLineService();
            ClienteCCDTO destinoCustomer = clienteCCBusiness.findById(new ClienteCCDTO(subscriber.getCliente().getId()));
            ClienteCCDTO origenCustomer = clienteCCBusiness.clienteBasicoPorID(new ClienteCCDTO(origenSubscriber.getCliente().getId()));

            if (origenSubscriber.getCodProvision() != null && origenSubscriber.getCodProvision().intValue() == ProvisionEnum.ATENEA.getValue()) {
                ateneaChangeSubmit(changeCustomerService, destinoCustomer, origenCustomer, origenSubscriber);
            } else {
                List<AbonadosCCDTO> listChilds = abonadosCCBusiness.getChilds(new AbonadosCCDTO(origenSubscriber.getId()));
                for (AbonadosCCDTO item : listChilds) {
                    if (item.getCodProvision() != null && item.getCodProvision().intValue() == ProvisionEnum.ATENEA.getValue()) {
                        ateneaChangeSubmit(changeCustomerService, destinoCustomer, origenCustomer, item);
                    }
                }
            }
        } catch (AteneaDataException e) {
            throw new RuleException(e.getMessage(), e);
        }
    }

    private void ateneaChangeSubmit(ChangeCustomerLineService changeCustomerService, ClienteCCDTO destinoCustomer, ClienteCCDTO origenCustomer,
            AbonadosCCDTO origenSubscriber) throws RuleException, AteneaDataException {
        if (noTienenMismoDominio(origenCustomer, destinoCustomer)) {
            throw new RuleException(
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_ABONADO_CAMBIO_CLIENTE_DIFERENTES_DOMINIOS));
        } else {
            changeCustomerService.update(GetUpdateCustomerRequest.from.customer(destinoCustomer, origenSubscriber));
        }
    }

    private boolean noTienenMismoDominio(ClienteCCDTO origen, ClienteCCDTO destino) {
        return origen.getDomain() == null && destino.getDomain() != null
                || origen.getDomain() != null && !origen.getDomain().equals(destino.getDomain());
    }

    public void setCreateAteneaFactory(CreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }
}
