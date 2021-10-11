package es.gossan.gosbilling.abonado.cc.business.atenea;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.AbonadoObsCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoAtributoCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoLockStatus;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoObsCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.ge.dto.MotivosOperEnum;
import es.gossan.gosbilling.ge.dto.MotivosOperGEDTO;
import es.gossan.gosbilling.integration.atenea.CreateAteneaFactory;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.model.MsisdnObject;
import es.gossan.it.atenea.model.TransactionIdObject;

@Transactional(rollbackFor = BusinessInternalException.class)
public class ActionAteneaSubscriberBusinessImpl implements ActionAteneaSubscriberBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -6173226176675365271L;

    private IAbonadosCCBusiness abonadosCCBusiness;
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;
    private CreateAteneaFactory createAteneaFactory;

    @Override
    public void cancelNewLine(AbonadosCCDTO subscriber) throws RuleException, BusinessException {
        AteneaServiceFactory ateneaService = getAteneaService(subscriber);

        AbonadoAtributoCCDTO orderId = getOrder(subscriber);

        if (subscriber.getCodAbonadoPadre() != null) {

            AbonadosCCDTO subscriberFather = abonadosCCBusiness.findById(new AbonadosCCDTO(subscriber.getCodAbonadoPadre()));
            if (UtilsEnum.instance.esTelefonoMovil(subscriberFather.getTxtTerminal())) {

                AbonadoAtributoCCDTO fatherOrderId = getOrder(new AbonadosCCDTO(subscriber.getCodAbonadoPadre()));
                if (fatherOrderId != null && StringUtils.isNotBlank(fatherOrderId.getValue()) && fatherOrderId.getValue().equals(orderId.getValue())
                        && subscriberFather.getFecInstalacion() == null) {
                    subscriber = abonadosCCBusiness.findById(new AbonadosCCDTO(subscriber.getCodAbonadoPadre()));
                }
            }
        }
        checkDismiss(subscriber, orderId.getValue());
        dismissSubscriber(subscriber);

        try {
            ateneaService.createDismissLineService().cancelNewLine(new TransactionIdObject(orderId.getValue()));
        } catch (AteneaDataException e) {
            throw new RuleException(e.getMessage(), e);
        }

    }

    private void checkDismiss(AbonadosCCDTO subscriber, String orderId) throws BusinessException, RuleException {
        List<AbonadosCCDTO> list = abonadosCCBusiness.getChilds(subscriber);
        if (list != null && !list.isEmpty()) {
            AbonadoAtributoCCDTO childOrderId = null;
            for (AbonadosCCDTO child : list) {
                if (child.getFecBaja() == null) {
                    childOrderId = getOrder(child);
                    if (childOrderId == null || StringUtils.isBlank(childOrderId.getValue()) || !childOrderId.getValue().equals(orderId)) {
                        throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ATENEA_VALIDA_CANCELAR_CON_HIJOS,
                                child.getTxtTerminal()));
                    }
                }
            }
        }

    }

    private AteneaServiceFactory getAteneaService(AbonadosCCDTO subscriber) throws BusinessException, RuleException {
        Optional<DomainDTO> domain = abonadosCCBusiness.obtenerDominio(new AbonadosCCDTO(subscriber.getId()));

        Optional<AteneaServiceFactory> service = createAteneaFactory.getInstance(domain);

        if (!service.isPresent())
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));
        return service.get();
    }

    private AbonadoAtributoCCDTO getOrder(AbonadosCCDTO subscriber) throws BusinessException, RuleException {
        return abonadoAtributoCCBusiness
                .findById(new AbonadoAtributoCCDTO(new AbonadosCCDTO(subscriber.getId()), new AtributosDTO(Constantes.ATRIBUTO_MOVIL_ORDEN_ID)));
    }

    private void dismissSubscriber(AbonadosCCDTO subscriber) throws RuleException, BusinessException {

        AbonadosCCDTO abn = new AbonadosCCDTO();
        abn.setId(subscriber.getId());
        abn.setFecBaja(UtilsEnum.instance.limpiarFecha(new Date()));
        abn.setFecDesde(subscriber.getFecDesde());
        abn.setFecInstalacion(subscriber.getFecInstalacion());

        abn.setTxtTerminal(subscriber.getTxtTerminal());
        abn.setPaquete(subscriber.getPaquete());
        abn.setPlanTarifario(subscriber.getPlanTarifario());
        abn.setCliente(subscriber.getCliente());
        abn.setAbonadoObs(new AbonadoObsCCDTO());
        abn.getAbonadoObs().setAbonado(abn);
        abn.getAbonadoObs().setMotivo(new MotivosOperGEDTO());
        abn.getAbonadoObs().getMotivo().setId(1l);
        abn.getAbonadoObs().getMotivo().setCodOperacion(MotivosOperEnum.BAJA_ABONADO.getValor());
        abn.getAbonadoObs().setTxtOperacion(AbonadoObsCCBusiness.OPERACIONES.BAJA.name());
        abn.getAbonadoObs().setTxtObservacion("Cancelar");

        abn.setPropagateMQ(false);
        abonadosCCBusiness.bajaAbonado(abn);
    }

    @Override
    public void cancelPortability(AbonadosCCDTO subscriber) throws RuleException, BusinessException {
        AteneaServiceFactory ateneaService = getAteneaService(subscriber);

        AbonadoAtributoCCDTO orderId = getOrder(subscriber);

        if (subscriber.getCodAbonadoPadre() != null) {

            AbonadosCCDTO subscriberFather = abonadosCCBusiness.findById(new AbonadosCCDTO(subscriber.getCodAbonadoPadre()));
            if (UtilsEnum.instance.esTelefonoMovil(subscriberFather.getTxtTerminal())) {

                AbonadoAtributoCCDTO fatherOrderId = getOrder(new AbonadosCCDTO(subscriber.getCodAbonadoPadre()));
                if (fatherOrderId != null && StringUtils.isNotBlank(fatherOrderId.getValue()) && fatherOrderId.getValue().equals(orderId.getValue())
                        && subscriberFather.getFecInstalacion() == null) {
                    subscriber = abonadosCCBusiness.findById(new AbonadosCCDTO(subscriber.getCodAbonadoPadre()));
                }
            }
        }

        checkDismiss(subscriber, orderId.getValue());

        dismissSubscriber(subscriber);

        try {
            ateneaService.createDismissLineService().cancelPortability(new MsisdnObject(subscriber.getTxtTerminal()));
        } catch (AteneaDataException e) {
            throw new RuleException(e.getMessage(), e);
        }

    }

    @Override
    public void lockNonPayment(AbonadosCCDTO subscriber) throws RuleException, BusinessException {
        AteneaServiceFactory ateneaService = getAteneaService(subscriber);

        AbonadosCCDTO updateSubscriber = new AbonadosCCDTO(subscriber.getId());
        updateSubscriber.setLockStatus(AbonadoLockStatus.NO_PAYMENT.value());
        abonadosCCBusiness.lockStatus(updateSubscriber);

        try {
            ateneaService.createServicesLineService().lockNonPayment(subscriber.getTxtTerminal());
        } catch (AteneaDataException e) {
            throw new RuleException(e.getMessage(), e);
        }

    }

    @Override
    public void lockLost(AbonadosCCDTO subscriber) throws RuleException, BusinessException {
        AteneaServiceFactory ateneaService = getAteneaService(subscriber);

        AbonadosCCDTO updateSubscriber = new AbonadosCCDTO(subscriber.getId());
        updateSubscriber.setLockStatus(AbonadoLockStatus.LOST_PHONE.value());
        abonadosCCBusiness.lockStatus(updateSubscriber);

        try {
            ateneaService.createServicesLineService().lockLost(subscriber.getTxtTerminal());
        } catch (AteneaDataException e) {
            throw new RuleException(e.getMessage(), e);
        }
    }

    @Override
    public void unLockStatus(AbonadosCCDTO subscriber) throws RuleException, BusinessException {

        AteneaServiceFactory ateneaService = getAteneaService(subscriber);
        abonadosCCBusiness.unLockStatus(new AbonadosCCDTO(subscriber.getId()));

        try {
            if (subscriber.getLockStatus() != null && subscriber.getLockStatus().intValue() == AbonadoLockStatus.NO_PAYMENT.value()) {
                ateneaService.createServicesLineService().unlockNonPayment(subscriber.getTxtTerminal());
            } else {
                ateneaService.createServicesLineService().unLockLost(subscriber.getTxtTerminal());
            }
        } catch (AteneaDataException e) {
            throw new RuleException(e.getMessage(), e);
        }

    }

    @Override
    public void cancelMigration(AbonadosCCDTO subscriber) throws RuleException, BusinessException {

        AteneaServiceFactory ateneaService = getAteneaService(subscriber);

        abonadosCCBusiness.unLockStatus(new AbonadosCCDTO(subscriber.getId()));

        try {
            String msisdn = subscriber.getTxtTerminal();
            if (StringUtils.isBlank(msisdn)) {
                AbonadosCCDTO subscriberEntity = abonadosCCBusiness.getMinimalById(new AbonadosCCDTO(subscriber.getId()));
                msisdn = subscriberEntity.getTxtTerminal();
            }
            Optional<String> transaction = ateneaService.createServicesLineService().hasActiveTransactionOrIsActive(msisdn);
            if (transaction.isPresent()) {
                ateneaService.createDismissLineService().cancelPortability(new MsisdnObject(msisdn));
            }
        } catch (AteneaDataException e) {
            throw new RuleException(e.getMessage(), e);
        }

    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public void setAbonadoAtributoCCBusiness(IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness) {
        this.abonadoAtributoCCBusiness = abonadoAtributoCCBusiness;
    }

    public void setCreateAteneaFactory(CreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
    }

}
