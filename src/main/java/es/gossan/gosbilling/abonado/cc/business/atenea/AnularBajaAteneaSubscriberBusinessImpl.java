package es.gossan.gosbilling.abonado.cc.business.atenea;

import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.integration.atenea.CreateAteneaFactory;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.service.line.ServicesLineService;

@Transactional(rollbackFor = BusinessInternalException.class)
public class AnularBajaAteneaSubscriberBusinessImpl implements AnularBajaAteneaSubscriberBusiness  {

    /**
     * 
     */
    private static final long serialVersionUID = 52418906719945482L;

    private IClienteCCBusiness clienteCCBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private CreateAteneaFactory createAteneaFactory;

    @Override
    public void anularBajaAbonado(AbonadosCCDTO subscriber) throws RuleException, BusinessException {

        Optional<DomainDTO> domain = clienteCCBusiness.obtenerDominio(new ClienteCCDTO(subscriber.getCliente().getId()));

        Optional<AteneaServiceFactory> service = createAteneaFactory.getInstance(domain);

        if (!service.isPresent())
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));

        checkMSISDNAtenea(service.get().createServicesLineService(), subscriber.getTxtTerminal());
        
        abonadosCCBusiness.anularBajaAbonado(subscriber);
    }

    private void checkMSISDNAtenea(ServicesLineService servicesLineService, String msisdn) throws RuleException {
        try {
            Optional<String> transaction = servicesLineService.hasActiveTransaction(msisdn);

            if (transaction.isPresent()) {
                throw new RuleException(String.format("Atenea: %s", transaction.get()));
            }
        } catch (AteneaDataException e) {
            throw new RuleException(e.getMessage(), e);
        }
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public void setCreateAteneaFactory(CreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
    }
}