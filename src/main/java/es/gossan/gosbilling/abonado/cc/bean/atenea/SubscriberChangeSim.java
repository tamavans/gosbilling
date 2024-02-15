package es.gossan.gosbilling.abonado.cc.bean.atenea;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.atenea.ChangeSimAteneaBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoLockStatus;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCheckDomainBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.integration.atenea.CreateAteneaFactory;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.service.line.SIMServices;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public class SubscriberChangeSim implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -8683830624540181870L;

    private static Logger logger = Logger.getLogger(SubscriberChangeSim.class);

    private IClienteCheckDomainBusiness clienteCheckDomainBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;

    private ChangeSimAteneaBusiness changeSimAteneaBusiness;
    private CreateAteneaFactory createAteneaFactory;
    private SIMServices simService;

    private String newIccid;
    private Boolean charge = Boolean.FALSE;
    private boolean conceptoCargoConfigurado = false;

    private Long codAbonado;
    private Long codCliente;

    public void init() {
        try {
            codAbonado = Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase()));
            codCliente = Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase()));
            clienteCheckDomainBusiness.comprobarDominio(new ClienteCCDTO(codCliente));

            ParamGSDTO cargoConfigurado = paramGSBusiness.obtenerParametro(FinalParamGSEnum.COD_CONCEPTO_ATENEA_CAMBIO_SIM);
            conceptoCargoConfigurado = (cargoConfigurado != null && !StringUtils.isBlank(cargoConfigurado.getValor()));

            Optional<DomainDTO> domain = abonadosCCBusiness.obtenerDominio(new AbonadosCCDTO(codAbonado));
            Optional<AteneaServiceFactory> service = createAteneaFactory.getInstance(domain);
            if (!service.isPresent())
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));

            simService = service.get().createSIMServices();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            codAbonado = null;
        } catch (RuleException e) {
            codAbonado = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public String save() {
        String outcome = null;

        if (codAbonado != null) {

            try {

                // miramos que el abonado no esté bloqueado
                AbonadosCCDTO suscriberDto = abonadosCCBusiness.findById(new AbonadosCCDTO(codAbonado));

                if (suscriberDto != null && suscriberDto.getLockStatus() != null
                        && suscriberDto.getLockStatus().equals(AbonadoLockStatus.MIGRATING.ordinal())) {

                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUBSCRIBER_IS_LOCKED)));

                } else {

                    changeSimAteneaBusiness.changeSIM(codAbonado, newIccid, Boolean.TRUE.equals(charge));

                    outcome = new StringBuilder(StaticRed.SERVICIOS_CLIENTE).append(StaticRed.JSF_STATIC_REDIRECT)
                            .append(AttributeEnum.COD_CLIENTE.name().toLowerCase()).append("=").append(codCliente).append(StaticRed.AND)
                            .append(AttributeEnum.SUCCESS.name().toLowerCase()).append("=true").toString();

                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.TRUE);

                }

            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
        return outcome;
    }

    public String cancel() {
        return new StringBuilder(StaticRed.SERVICIOS_CLIENTE).append(StaticRed.JSF_STATIC_REDIRECT)
                .append(AttributeEnum.COD_CLIENTE.name().toLowerCase()).append("=").append(codCliente).toString();
    }

    public List<String> handleICCID(String query) {
        if (StringUtils.isNotEmpty(query) && query.length() > 6)
            try {
                return simService.getIccid(query);
            } catch (AteneaDataException e) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "", e.getMessage()));
            }
        return Collections.emptyList();
    }

    public String getNewIccid() {
        return newIccid;
    }

    public void setNewIccid(String newIccid) {
        this.newIccid = newIccid;
    }

    public Boolean getCharge() {
        return charge;
    }

    public void setCharge(Boolean charge) {
        this.charge = charge;
    }

    public boolean isConceptoCargoConfigurado() {
        return conceptoCargoConfigurado;
    }

    public void setClienteCheckDomainBusiness(IClienteCheckDomainBusiness clienteCheckDomainBusiness) {
        this.clienteCheckDomainBusiness = clienteCheckDomainBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public void setChangeSimAteneaBusiness(ChangeSimAteneaBusiness changeSimAteneaBusiness) {
        this.changeSimAteneaBusiness = changeSimAteneaBusiness;
    }

    public void setCreateAteneaFactory(CreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
    }

}
