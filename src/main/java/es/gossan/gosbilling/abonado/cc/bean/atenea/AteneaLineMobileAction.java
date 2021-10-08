package es.gossan.gosbilling.abonado.cc.bean.atenea;

import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoAtributoCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.atenea.ActionAteneaSubscriberBusiness;
import es.gossan.gosbilling.abonado.cc.business.atenea.RetryCreateLineAteneaBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoLockStatus;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosSClientesDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.provision.pr.bean.ProvisionEnum;

public class AteneaLineMobileAction implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -3154528431838319542L;
    private static Logger logger = Logger.getLogger(AteneaLineMobileAction.class);

    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;

    private ActionAteneaSubscriberBusiness actionAteneaSubscriberBusiness;
    private RetryCreateLineAteneaBusiness retryCreateLineAteneaBusiness;

    private Map<Long, List<AbonadoAtributoCCDTO>> cacheAttributos = new HashMap<>();

    public void init() {

    }

    private Optional<AbonadoAtributoCCDTO> getAttributeSubscrbier(AbonadosCCDTO subscriber, Long codAttribute) {
        List<AbonadoAtributoCCDTO> atributos = null;

        atributos = cacheAttributos.get(subscriber.getId());

        if (atributos == null || atributos.isEmpty()) {
            try {
                atributos = abonadoAtributoCCBusiness.find(new AbonadoAtributoCCDTO(new AbonadosCCDTO(subscriber.getId())));
                cacheAttributos.put(subscriber.getId(), atributos);
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }

        if (atributos != null && !atributos.isEmpty()) {
            for (AbonadoAtributoCCDTO at : atributos) {
                if (at.getAtributo().getId().equals(codAttribute)) {
                    return Optional.of(at);
                }
            }
        }
        return Optional.empty();
    }

    private void cleanAttributeCache(AbonadosCCDTO subscriber) {
        cacheAttributos.remove(subscriber.getId());
    }

    public boolean isActiveCreateFromConfigurator() {
        AbonadosCCDTO subscriber = getSubscriberFromContext(FacesContext.getCurrentInstance());

        Optional<AbonadoAtributoCCDTO> tipoAlta = getAttributeSubscrbier(subscriber, Constantes.ATRIBUTO_MOVIL_ORIGEN_ALTA);
        Optional<AbonadoAtributoCCDTO> order = getAttributeSubscrbier(subscriber, Constantes.ATRIBUTO_MOVIL_ORDEN_ID);
        return subscriber.getFecInstalacion() == null && subscriber.getFecBaja() == null && UtilsEnum.instance.esNumero(subscriber.getTxtTerminal())
                && isProvisionAtenea(subscriber) && tipoAlta.isPresent() && StringUtils.isNotEmpty(tipoAlta.get().getValue())
                && (!order.isPresent() || StringUtils.isBlank(order.get().getValue()));
    }

    public boolean isActivePortLineCancellable() {
        AbonadosCCDTO subscriber = getSubscriberFromContext(FacesContext.getCurrentInstance());

        Optional<AbonadoAtributoCCDTO> tipoAlta = getAttributeSubscrbier(subscriber, Constantes.ATRIBUTO_MOVIL_TIPO_ALTA);
        return subscriber.getFecInstalacion() == null && subscriber.getFecBaja() == null && UtilsEnum.instance.esNumero(subscriber.getTxtTerminal())
                && isProvisionAtenea(subscriber) && tipoAlta.isPresent()
                && Constantes.TIPO_ALTA_MOVIL_PORTABILIDAD.equalsIgnoreCase(tipoAlta.get().getValue()) && isGossanCreateOrSubmit(subscriber);
    }

    public boolean isGossanCreateOrSubmit(AbonadosCCDTO subscriber) {
        Optional<AbonadoAtributoCCDTO> origenAlta = getAttributeSubscrbier(subscriber, Constantes.ATRIBUTO_MOVIL_ORIGEN_ALTA);
        Optional<AbonadoAtributoCCDTO> order = getAttributeSubscrbier(subscriber, Constantes.ATRIBUTO_MOVIL_ORDEN_ID);

        return !origenAlta.isPresent() || order.isPresent();
    }

    public boolean isActiveNewLineCancellable() {
        AbonadosCCDTO subscriber = getSubscriberFromContext(FacesContext.getCurrentInstance());

        Optional<AbonadoAtributoCCDTO> iccid = getAttributeSubscrbier(subscriber, Constantes.ATRIBUTO_MOVIL_ICCID);
        return subscriber.getFecInstalacion() == null && subscriber.getFecBaja() == null && UtilsEnum.instance.esNumero(subscriber.getTxtTerminal())
                && isProvisionAtenea(subscriber) && (!iccid.isPresent() || StringUtils.isBlank(iccid.get().getValue()))
                && isGossanCreateOrSubmit(subscriber);
    }

    private boolean isProvisionAtenea(AbonadosCCDTO subscriber) {
        return subscriber.getCodProvision() != null && subscriber.getCodProvision().intValue() == ProvisionEnum.ATENEA.getValue();
    }

    public boolean isActiveDeleteSubscriber() {
        AbonadosCCDTO subscriber = getSubscriberFromContext(FacesContext.getCurrentInstance());
        return subscriber.getFecInstalacion() == null && isProvisionAtenea(subscriber);
    }

    private AbonadosCCDTO getSubscriberFromContext(FacesContext context) {
        return context.getApplication().evaluateExpressionGet(context, "#{cc.attrs.bean}", AbonadosSClientesDTO.class);
    }

    public String cancelPortabilityLine() {
        FacesContext context = FacesContext.getCurrentInstance();
        AbonadosCCDTO subscriber = getSubscriberFromContext(context);

        try {

            actionAteneaSubscriberBusiness.cancelPortability(subscriber);

            updateDateDimiss(context, subscriber);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

        return null;
    }

    private void updateDateDimiss(FacesContext context, AbonadosCCDTO subscriber) {
        subscriber.setFecBaja(new Date());
        List<AbonadosCCDTO> list = getViewSubcriber(context);
        if (list != null) {
            Optional<AbonadoAtributoCCDTO> orderId = getAttributeSubscrbier(subscriber, Constantes.ATRIBUTO_MOVIL_ORDEN_ID);
            for (AbonadosCCDTO child : list) {
                if (child.getCodAbonadoPadre() != null && child.getCodAbonadoPadre().equals(subscriber.getId())
                        || orderId.isPresent() && hasSameOrderId(child, orderId.get().getValue()) && child.getFecInstalacion() == null) {
                    child.setFecBaja(new Date());
                }
            }
        }
    }

    private boolean hasSameOrderId(AbonadosCCDTO subscriber, String orderId) {
        Optional<AbonadoAtributoCCDTO> itemOrderId = getAttributeSubscrbier(subscriber, Constantes.ATRIBUTO_MOVIL_ORDEN_ID);
        return itemOrderId.isPresent() && StringUtils.equals(orderId, itemOrderId.get().getValue());
    }

    @SuppressWarnings("unchecked")
    private List<AbonadosCCDTO> getViewSubcriber(FacesContext context) {
        return context.getApplication().evaluateExpressionGet(context, "#{serviciosClientes.servicios}", List.class);
    }

    public void cancelNewLine() {
        FacesContext context = FacesContext.getCurrentInstance();
        AbonadosCCDTO subscriber = getSubscriberFromContext(context);

        try {

            actionAteneaSubscriberBusiness.cancelNewLine(subscriber);

            updateDateDimiss(context, subscriber);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public boolean isAteneaActiveSubscriber() {
        AbonadosCCDTO subscriber = getSubscriberFromContext(FacesContext.getCurrentInstance());

        return subscriber.getFecBaja() == null && subscriber.getFecInstalacion() != null && UtilsEnum.instance.esNumero(subscriber.getTxtTerminal())
                && isProvisionAtenea(subscriber);
    }

    public boolean isActiveUnlockNonPayment() {
        AbonadosCCDTO subscriber = getSubscriberFromContext(FacesContext.getCurrentInstance());

        return subscriber.getFecBaja() == null && subscriber.getFecInstalacion() != null && UtilsEnum.instance.esNumero(subscriber.getTxtTerminal())
                && subscriber.getLockStatus() != null && subscriber.getLockStatus().equals(AbonadoLockStatus.NO_PAYMENT.value())
                && isProvisionAtenea(subscriber);
    }

    public void lockNoPayment() {

        try {
            AbonadosSClientesDTO screenSubscriber = (AbonadosSClientesDTO) getSubscriberFromContext(FacesContext.getCurrentInstance());

            actionAteneaSubscriberBusiness.lockNonPayment(screenSubscriber);

            screenSubscriber.setLockStatus(AbonadoLockStatus.NO_PAYMENT.value());
            screenSubscriber.setSuspendido(true);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void lockLost() {
        try {
            AbonadosCCDTO screenSubscriber = getSubscriberFromContext(FacesContext.getCurrentInstance());

            actionAteneaSubscriberBusiness.lockLost(screenSubscriber);

            screenSubscriber.setLockStatus(AbonadoLockStatus.LOST_PHONE.value());

            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public boolean isActiveLock() {
        AbonadosCCDTO subscriber = getSubscriberFromContext(FacesContext.getCurrentInstance());

        return subscriber.getFecBaja() == null && subscriber.getFecInstalacion() != null && UtilsEnum.instance.esNumero(subscriber.getTxtTerminal())
                && (subscriber.getLockStatus() == null || subscriber.getLockStatus().equals(AbonadoLockStatus.NO_LOCK.value()))
                && isProvisionAtenea(subscriber);
    }

    public void unLock() {
        try {
            AbonadosCCDTO screenSubscriber = getSubscriberFromContext(FacesContext.getCurrentInstance());
            boolean isNoPayment = screenSubscriber.getLockStatus() != null
                    && screenSubscriber.getLockStatus().intValue() == AbonadoLockStatus.NO_PAYMENT.value();

            actionAteneaSubscriberBusiness.unLockStatus(screenSubscriber);
            screenSubscriber.setLockStatus(AbonadoLockStatus.NO_LOCK.value());

            if (isNoPayment) {
                AbonadosSClientesDTO screenSubscriberCustomer = (AbonadosSClientesDTO) screenSubscriber;
                screenSubscriberCustomer.setSuspendido(false);
                screenSubscriberCustomer.setFechaSuspension(null);
            }
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public boolean isActiveUnLock() {
        AbonadosCCDTO subscriber = getSubscriberFromContext(FacesContext.getCurrentInstance());

        return subscriber.getFecBaja() == null && subscriber.getFecInstalacion() != null && UtilsEnum.instance.esNumero(subscriber.getTxtTerminal())
                && subscriber.getLockStatus() != null && !subscriber.getLockStatus().equals(AbonadoLockStatus.NO_LOCK.value())
                && isProvisionAtenea(subscriber);
    }

    public void retry() {
        FacesContext context = FacesContext.getCurrentInstance();
        try {
            AbonadosCCDTO subscriber = getSubscriberFromContext(context);
            retryCreateLineAteneaBusiness.send(subscriber.getCliente().getId(), subscriber.getId());
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));

            cleanAttributeCache(subscriber);

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            context.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public boolean isActiveRetry() {
        AbonadosCCDTO subscriber = getSubscriberFromContext(FacesContext.getCurrentInstance());
        if (subscriber.getFecBaja() == null && subscriber.getFecInstalacion() == null && UtilsEnum.instance.esNumero(subscriber.getTxtTerminal())
                && isProvisionAtenea(subscriber)) {

            Optional<AbonadoAtributoCCDTO> tipoAlta = getAttributeSubscrbier(subscriber, Constantes.ATRIBUTO_MOVIL_TIPO_ALTA);
            if (tipoAlta.isPresent()) {
                return Constantes.TIPO_ALTA_MOVIL_PORTABILIDAD.equals(tipoAlta.get().getValue());
            }
        }
        return false;
    }

    public boolean isMigrable() {
        AbonadosCCDTO subscriber = getSubscriberFromContext(FacesContext.getCurrentInstance());
        return subscriber.getFecBaja() == null && subscriber.getFecInstalacion() != null && !subscriber.getFecInstalacion().after(new Date())
                && UtilsEnum.instance.esTelefonoMovil(subscriber.getTxtTerminal()) && !isProvisionAtenea(subscriber)
                && (subscriber.getLockStatus() == null || subscriber.getLockStatus().intValue() == 0);
    }

    public boolean isCancelableMigration() {
        AbonadosCCDTO subscriber = getSubscriberFromContext(FacesContext.getCurrentInstance());
        return subscriber.getFecBaja() == null && subscriber.getFecInstalacion() != null
                && UtilsEnum.instance.esTelefonoMovil(subscriber.getTxtTerminal()) && !isProvisionAtenea(subscriber)
                && subscriber.getLockStatus() != null && subscriber.getLockStatus().intValue() == AbonadoLockStatus.MIGRATING.value();
    }

    public void cancelMigration() {
        try {
            AbonadosCCDTO screenSubscriber = getSubscriberFromContext(FacesContext.getCurrentInstance());

            actionAteneaSubscriberBusiness.cancelMigration(screenSubscriber);
            screenSubscriber.setLockStatus(AbonadoLockStatus.NO_LOCK.value());

            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void setAbonadoAtributoCCBusiness(IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness) {
        this.abonadoAtributoCCBusiness = abonadoAtributoCCBusiness;
    }

    public void setActionAteneaSubscriberBusiness(ActionAteneaSubscriberBusiness actionAteneaSubscriberBusiness) {
        this.actionAteneaSubscriberBusiness = actionAteneaSubscriberBusiness;
    }

    public void setRetryCreateLineAteneaBusiness(RetryCreateLineAteneaBusiness retryCreateLineAteneaBusiness) {
        this.retryCreateLineAteneaBusiness = retryCreateLineAteneaBusiness;
    }

}
