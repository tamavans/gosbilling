package es.gossan.gosbilling.abonado.cc.business.atenea;

import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoAtributoCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.integration.atenea.CreateAteneaFactory;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.model.ResponseTransaction;
import es.gossan.it.atenea.model.line.create.CreateAdditionalLine;
import es.gossan.it.atenea.model.line.create.CreateLine;
import es.gossan.it.atenea.model.line.create.CreateSubscriberLine;

@Transactional(rollbackFor = BusinessInternalException.class)
public class DoAteneaRetryRequestImpl implements DoAteneaRetryRequest {

    /**
     * 
     */
    private static final long serialVersionUID = 7523533896115909257L;

    private CreateAteneaFactory createAteneaFactory;
    private IClienteCCBusiness clienteCCBusiness;
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;

    public String retry(AbonadosCCDTO subscriber, CreateSubscriberLine ateneaLine) throws RuleException, BusinessException {

        Optional<DomainDTO> domain = clienteCCBusiness.obtenerDominio(new ClienteCCDTO(subscriber.getCliente().getId()));

        Optional<AteneaServiceFactory> service = createAteneaFactory.getInstance(domain);

        if (!service.isPresent())
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));

        try {
            ResponseTransaction transaction = null;

            if (ateneaLine instanceof CreateLine) {
                transaction = service.get().createCreateLineService().create((CreateLine) ateneaLine);
            } else {
                transaction = service.get().createCreateLineService().createAdditionalLine((CreateAdditionalLine) ateneaLine);
            }

            abonadoAtributoCCBusiness
                    .persistir(new AbonadoAtributoCCDTO(subscriber.getId(), Constantes.ATRIBUTO_MOVIL_ORDEN_ID, transaction.getTransactionId()));
            if (subscriber.getSubscribersChild() != null) {
                for (AbonadosCCDTO child : subscriber.getSubscribersChild()) {
                    abonadoAtributoCCBusiness
                            .persistir(new AbonadoAtributoCCDTO(child.getId(), Constantes.ATRIBUTO_MOVIL_ORDEN_ID, transaction.getTransactionId()));
                }
            }

            return transaction.getTransactionId();
        } catch (AteneaDataException e) {
            throw new RuleException(e.getMessage(), e);
        }
    }

    public void setCreateAteneaFactory(CreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setAbonadoAtributoCCBusiness(IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness) {
        this.abonadoAtributoCCBusiness = abonadoAtributoCCBusiness;
    }

}
