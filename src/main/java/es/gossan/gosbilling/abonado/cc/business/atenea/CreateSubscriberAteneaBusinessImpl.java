package es.gossan.gosbilling.abonado.cc.business.atenea;

import java.net.SocketTimeoutException;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoAtributoCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoLockStatus;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoServicioCCDTO;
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
import es.gossan.it.atenea.service.line.CreateLineService;

@Transactional(rollbackFor = BusinessInternalException.class)
public class CreateSubscriberAteneaBusinessImpl implements CreateSubscriberAteneaBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 1115790693625371939L;

    private CreateAteneaFactory createAteneaFactory;
    private IClienteCCBusiness clienteCCBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void create(AbonadosCCDTO subscriber, CreateSubscriberLine ateneaLine) throws RuleException, BusinessException {

        Optional<DomainDTO> domain = clienteCCBusiness.obtenerDominio(new ClienteCCDTO(subscriber.getCliente().getId()));

        Optional<AteneaServiceFactory> service = createAteneaFactory.getInstance(domain);

        if (!service.isPresent())
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));

        AbonadosCCDTO createSubscriber = null;
        if (subscriber.getId() == null) {
            createSubscriber = abonadosCCBusiness.create(subscriber);
        } else {
            createSubscriber = prepareMigrateSubscriber(subscriber);
            abonadosCCBusiness.updateMigraManual(createSubscriber);
            abonadoAtributoCCBusiness.persistir(new AbonadoAtributoCCDTO(createSubscriber.getId(), Constantes.ATRIBUTO_MOVIL_MIGRATED_OFFER_ID,
                    subscriber.getPaquete().getId().toString()));

            if (subscriber.getServicios() != null && !subscriber.getServicios().isEmpty()) {
                StringBuilder serviceList = new StringBuilder();
                for (AbonadoServicioCCDTO item : subscriber.getServicios()) {
                    serviceList.append(",").append(item.getServicio().getId());
                }
                abonadoAtributoCCBusiness.persistir(
                        new AbonadoAtributoCCDTO(createSubscriber.getId(), Constantes.ATRIBUTO_MOVIL_MIGRATED_SERVICES_ID, serviceList.substring(1)));

            }
        }
        ResponseTransaction transaction = sendAteneaLine(service.get().createCreateLineService(), ateneaLine);

        updateTransactionInfo(createSubscriber, transaction);

    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void fixSubscriber(AbonadosCCDTO subscriber, String orderId) throws RuleException, BusinessException {
        AbonadosCCDTO createSubscriber = prepareMigrateSubscriber(subscriber);
        abonadosCCBusiness.updateMigraManual(createSubscriber);
        abonadoAtributoCCBusiness.persistir(new AbonadoAtributoCCDTO(createSubscriber.getId(), Constantes.ATRIBUTO_MOVIL_ORDEN_ID, orderId));
        abonadoAtributoCCBusiness.persistir(new AbonadoAtributoCCDTO(createSubscriber.getId(), Constantes.ATRIBUTO_MOVIL_MIGRATED_OFFER_ID,
                subscriber.getPaquete().getId().toString()));
        if (subscriber.getServicios() != null && !subscriber.getServicios().isEmpty()) {
            StringBuilder serviceList = new StringBuilder();
            for (AbonadoServicioCCDTO item : subscriber.getServicios()) {
                serviceList.append(",").append(item.getServicio().getId());
            }
            abonadoAtributoCCBusiness.persistir(
                    new AbonadoAtributoCCDTO(createSubscriber.getId(), Constantes.ATRIBUTO_MOVIL_MIGRATED_SERVICES_ID, serviceList.substring(1)));

        }
    }

    private AbonadosCCDTO prepareMigrateSubscriber(AbonadosCCDTO subscriber) throws RuleException, BusinessException {
        AbonadosCCDTO prepareSubscriber = new AbonadosCCDTO(subscriber.getId());
        prepareSubscriber.setLockStatus(AbonadoLockStatus.MIGRATING.value());
        prepareSubscriber.setCodComercial(subscriber.getCodComercial());

        return prepareSubscriber;
    }

    private ResponseTransaction sendAteneaLine(CreateLineService ateneaCreateServiceLine, CreateSubscriberLine ateneaLine) throws RuleException {
        ResponseTransaction transaction = null;
        boolean obtenemosTimeout = false;
        try {
            if (ateneaLine instanceof CreateLine) {
                transaction = ateneaCreateServiceLine.create((CreateLine) ateneaLine);
            } else {
                transaction = ateneaCreateServiceLine.createAdditionalLine((CreateAdditionalLine) ateneaLine);
            }
        } catch (AteneaDataException e) {

            if (e.getCause() instanceof SocketTimeoutException) {
                obtenemosTimeout = true;
            } else {
                throw new RuleException(e.getMessage(), e);
            }

        }
        if (!obtenemosTimeout && (transaction == null || StringUtils.isBlank(transaction.getTransactionId()))) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_AVAILABLE));
        }
        return transaction;
    }

    private void updateTransactionInfo(AbonadosCCDTO subscriber, ResponseTransaction transaction) throws BusinessException, RuleException {

        abonadoAtributoCCBusiness.persistir(new AbonadoAtributoCCDTO(subscriber.getId(), Constantes.ATRIBUTO_MOVIL_ORDEN_ID,
                (transaction != null) ? transaction.getTransactionId() : null));

        if (subscriber.getSubscribersChild() != null && !subscriber.getSubscribersChild().isEmpty()) {
            for (AbonadosCCDTO child : subscriber.getSubscribersChild()) {
                child.addAttribute(Constantes.ATRIBUTO_MOVIL_ORDEN_ID, (transaction != null) ? transaction.getTransactionId() : null);
                abonadoAtributoCCBusiness.persistir(new AbonadoAtributoCCDTO(child.getId(), Constantes.ATRIBUTO_MOVIL_ORDEN_ID,
                        (transaction != null) ? transaction.getTransactionId() : null));
            }
        }
    }

    public void setCreateAteneaFactory(CreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public void setAbonadoAtributoCCBusiness(IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness) {
        this.abonadoAtributoCCBusiness = abonadoAtributoCCBusiness;
    }

}
