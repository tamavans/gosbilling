package es.gossan.gosbilling.abonado.cc.bean.atenea;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoAtributoCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.atenea.CreateSubscriberAteneaBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoPaqueteRelacionados;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.bean.TipoIdentificacionEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.ITipoIdentificadorCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.comercial.mk.business.IComercialMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteRelacionMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteRelacionMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.direccion.ge.business.IPaisGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;
import es.gossan.gosbilling.integration.atenea.CreateAteneaFactory;
import es.gossan.gosbilling.param.cc.business.IAtributosBusiness;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.provision.pr.business.IServiciosAteneaPRBusiness;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.model.customer.AteneaDocumentType;
import es.gossan.it.atenea.model.customer.CustomerType;
import es.gossan.it.atenea.model.line.create.CreateAdditionalLine;
import es.gossan.it.atenea.model.line.create.CreateLine;
import es.gossan.it.atenea.model.line.create.CreateSubscriberLine;
import es.gossan.it.atenea.model.line.create.Customer;
import es.gossan.it.atenea.model.line.create.SubscriberLine;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

public class AbonadoCrearLineaMovil implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 1127447626608734912L;

    private static final Logger logger = Logger.getLogger(AbonadoCrearLineaMovil.class);

    private IAbonadosCCBusiness abonadosCCBusiness;
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;
    private ITipoIdentificadorCCBusiness tipoIdentificadorCCBusiness;
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    private IPaquetesMKBusiness paquetesMKBusiness;
    private IPaqueteRelacionMKBusiness paqueteRelacionMKBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IPaisGEBusiness paisGEBusiness;
    private IAtributosBusiness atributosCCBusiness;
    private IComercialMKBusiness comercialMKBusiness;
    private IServiciosAteneaPRBusiness serviciosAteneaPRBusiness;
    private IParamGSBusiness paramGSBusiness;

    private CreateAteneaFactory createAteneaFactory;
    private CreateSubscriberAteneaBusiness createSubscriberAteneaBusiness;

    private AteneaServiceFactory ateneaServiceFactory;

    private List<PaquetesMKDTO> packagesList;

    private List<AbonadoPaqueteRelacionados> fatherList;

    private Set<Long> requiredAtributes;

    private Long customerId;

    private Long fatherId;

    private LineComponent linePrincipal;
    private List<LineComponent> linesAdditionals;
    private int maxShareLine = 0;
    private Long shareOfferId = null;
    private boolean showBttnAdditonalLine = false;
    private boolean showAdditonalLine = false;

    private ClienteCCDTO customerGossan;

    private AbonadosCCDTO subscriberMigra = null;

    private Map<Long, PaquetesMKDTO> cacheSharePackage = null;

    private boolean fix = false;
    private String fixedOrderId = null;

    public void init() {
        try {

            settingMode();

            settingCustomer();

            settingAteneaServiceFactoryByCustomerDomain();

            isValidCustomer();

            loadFather();

            loadPackages(Optional.empty());

            createLinePrincipal();

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.warn(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void settingMode() throws RuleException, BusinessException {
        String migrar = JSFUtils.instance.getParameter("migrar");
        if (StringUtils.isNotBlank(migrar)) {
            subscriberMigra = abonadosCCBusiness.findById(new AbonadosCCDTO(Long.parseLong(migrar)));
        }

        String fixParam = JSFUtils.instance.getParameter("fix");
        fix = StringUtils.isNotBlank(fixParam) && GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_ABONADO_ATENEA);
    }

    private void settingCustomer() throws RuleException, BusinessException {

        customerId = Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase()));
        customerGossan = clienteCCBusiness.findById(new ClienteCCDTO(customerId));

    }

    private void settingAteneaServiceFactoryByCustomerDomain() throws BusinessException, RuleException {
        Optional<AteneaServiceFactory> getAteneaServiceFactory = createAteneaFactory
                .getInstance(customerGossan.getDomain() != null ? Optional.of(new DomainDTO(customerGossan.getDomain())) : Optional.empty());
        if (!getAteneaServiceFactory.isPresent())
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));
        ateneaServiceFactory = getAteneaServiceFactory.get();
    }

    private boolean isValidCustomer() {
        FacesContext context = FacesContext.getCurrentInstance();
        boolean passValidation = true;

        if (customerGossan.getNacionalidad() == null) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_CUSTOMER_NATION)));
            passValidation = false;
        }

        if (customerGossan.getTipoIdentificador().getId().equals(TipoIdentificacionEnum.PASAPORTE.getValue())
                && customerGossan.getNacionalidad() == null) {
            // "Revise los datos de {0}: Es obligatorio indicar la nacionalidad."
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_NATION_PASS, customerGossan.getName())));
            passValidation = false;
        }

        if (!customerGossan.getTipoIdentificador().getId().equals(TipoIdentificacionEnum.CIF.getValue())
                && StringUtils.isBlank(customerGossan.getTxtApellido())) {
            // "Revise los datos de {0}: Es obligatorio indicar el primer apellido."
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,

                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_FIRST_NAME, customerGossan.getName())));
            passValidation = false;
        }
        return passValidation;
    }

    private void loadFather() throws BusinessException, RuleException {
        fatherList = null;

        AbonadosCCDTO subscriberCustomerFilter = new AbonadosCCDTO();
        subscriberCustomerFilter.setCliente(new ClienteCCDTO(customerId));

        fatherList = abonadosCCBusiness.abonadosConPaquetesRelacinados(subscriberCustomerFilter);

    }

    private void loadPackages(Optional<AbonadoPaqueteRelacionados> relationPackage) throws BusinessException, RuleException {

        packagesList = new ArrayList<>();

        PaquetesMKDTO packFilter = new PaquetesMKDTO();
        packFilter.setIndMostrar(Constantes.ACTIVE);
        packFilter.setVigenteSoloEntreFecha(true);
        if (relationPackage.isPresent()) {
            packFilter.setFilterRelPackage(relationPackage.get().getPackageId());
        } else {
            packFilter.setFilterRelPackage(0l);
        }
        packFilter.setFilterProducts(Arrays.asList(Constantes.PRODUCTO_ATENEA_MOVIL, Constantes.PRODUCTO_ATENEA_MOVIL_COMPARTIDO));

        List<PaquetesMKDTO> entityList = paquetesMKBusiness.find(packFilter);
        if (entityList != null && !entityList.isEmpty()) {
            for (PaquetesMKDTO item : entityList) {
                if (!relationPackage.isPresent()
                        || relationPackage.get().getRelPackagesId() != null && relationPackage.get().getRelPackagesId().contains(item.getId())) {
                    packagesList.add(item);
                }
            }
        }
    }

    private void createLinePrincipal() throws BusinessException, RuleException {
        linePrincipal = new LineComponent(serviciosAteneaPRBusiness, ateneaServiceFactory, paqueteServicioMKBusiness, tipoIdentificadorCCBusiness,
                paisGEBusiness, packagesList, customerId, comercialMKBusiness.findAll(null), loadAttributes(), new Consumer<Long>() {

                    @Override
                    public void accept(Long packageId) {
                        AbonadoCrearLineaMovil.this.onSelectPackage(packageId);
                    }
                });

        if (subscriberMigra != null) {
            linePrincipal.settingMigrationLine(subscriberMigra);
        }
    }

    private void onSelectPackage(Long packageId) {
        showBttnAdditonalLine = false;
        showAdditonalLine = false;

        showBttnAdditonalLine = isSharePackage(packageId);
        if (showBttnAdditonalLine) {
            try {
                List<PaqueteRelacionMKDTO> availablesPackages = paqueteRelacionMKBusiness.find(new PaqueteRelacionMKDTO(packageId));
                if (availablesPackages == null || availablesPackages.isEmpty())
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_PACK_RELATION));

                PaqueteRelacionMKDTO additionalPackage = availablesPackages.get(0);

                shareOfferId = additionalPackage.getCodPaqueteRelacion();
                maxShareLine = additionalPackage.getNumMaxRel();
            } catch (RuleException | BusinessException re) {
                logger.error(re.getMessage(), re);
                showBttnAdditonalLine = false;
                showAdditonalLine = false;
            }
        }
    }

    private boolean isSharePackage(Long packageId) {
        if (packageId != null) {
            for (PaquetesMKDTO pack : packagesList) {
                if (pack.getId().equals(packageId)) {
                    return pack.getProducto().getId() == Constantes.PRODUCTO_ATENEA_MOVIL_COMPARTIDO;
                }
            }
        }
        return false;
    }

    private List<AbonadoAtributoCCDTO> loadAttributes() throws RuleException, BusinessException {

        requiredAtributes = new TreeSet<>();
        List<AbonadoAtributoCCDTO> attributes = new ArrayList<>();

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ATRIBUTOS_ATENEA);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            String[] idStringAtributes = UtilsEnum.instance.tokenizer(param.getValor());

            Set<Long> availableAttr = new TreeSet<>();
            for (String item : idStringAtributes) {
                if (!StringUtils.isBlank(item)) {
                    availableAttr.add(Long.parseLong(item.trim()));
                }
            }

            AtributosDTO filterSubscriberVisible = new AtributosDTO();
            filterSubscriberVisible.setTipo(1);
            List<AtributosDTO> attrsScreen = atributosCCBusiness.find(filterSubscriberVisible);
            if (attrsScreen != null) {

                for (AtributosDTO item : attrsScreen) {
                    if (availableAttr.contains(item.getId())) {
                        attributes.add(new AbonadoAtributoCCDTO(null, item, item.getDefecto()));
                        if (item.getIndObligatorio() != null && item.getIndObligatorio().intValue() > 0) {
                            requiredAtributes.add(item.getId());
                        }
                    }
                }
            }
        }

        return attributes;
    }

    public void addAdditionalLine() throws RuleException, BusinessException {
        showAdditonalLine = true;

        PaquetesMKDTO sharePackageProduct = loadSharePackageInfo();
        LineComponent line = new LineComponent(serviciosAteneaPRBusiness, ateneaServiceFactory, paqueteServicioMKBusiness,
                tipoIdentificadorCCBusiness, paisGEBusiness, Collections.singletonList(sharePackageProduct), customerId,
                comercialMKBusiness.findAll(null), loadAttributes());
        line.setShareLine(true);
        line.setOfferId(shareOfferId);

        if (linesAdditionals == null)
            linesAdditionals = new ArrayList<>();

        linesAdditionals.add(line);
    }

    private PaquetesMKDTO loadSharePackageInfo() throws BusinessException, RuleException {

        if (cacheSharePackage == null)
            cacheSharePackage = new HashMap<>();

        if (cacheSharePackage.containsKey(shareOfferId)) {
            return cacheSharePackage.get(shareOfferId);
        }

        PaquetesMKDTO entitySharePackage = paquetesMKBusiness.findById(new PaquetesMKDTO(shareOfferId));
        if (entitySharePackage != null) {
            cacheSharePackage.put(shareOfferId, entitySharePackage);
        }
        return entitySharePackage;
    }

    public boolean isContractableAdditionalLine() {
        return linesAdditionals == null || linesAdditionals.size() < maxShareLine;
    }

    public void removeAdditionalLine(ActionEvent event) {
        Integer index = (Integer) event.getComponent().getAttributes().get("index-id");
        linesAdditionals.remove(index.intValue());
    }

    public String save() {
        String outcome = null;
        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.FALSE);
        try {

            if (validConfigurationLineComponent()) {
                AbonadosCCDTO subscriber = createSubscriberLine();

                CreateSubscriberLine ateneaLine = createAteneaLine();

                addShareLine(ateneaLine.getSubscribers(), subscriber);

                if (validateConfigurationSubscriber(subscriber) && validateConfigurationAtenea(ateneaLine.getSubscribers())) {
                    if (fix) {
                        if (StringUtils.isBlank(fixedOrderId))
                            throw new RuleException(
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "OrderId"));
                        createSubscriberAteneaBusiness.fixSubscriber(subscriber, fixedOrderId);
                    } else {
                        createSubscriberAteneaBusiness.create(subscriber, ateneaLine);
                    }
                    outcome = new StringBuilder(StaticRed.SERVICIOS_CLIENTE).append(StaticRed.JSF_STATIC_REDIRECT)
                            .append(AttributeEnum.COD_CLIENTE.name().toLowerCase()).append("=").append(customerId).toString();

                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.TRUE);
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

        return outcome;
    }

    private boolean validConfigurationLineComponent() {

        if (linePrincipal.isValid()) {
            if (linesAdditionals != null) {
                for (LineComponent item : linesAdditionals) {
                    if (!item.isValid())
                        return false;
                }
            }
            return true;
        }

        return false;
    }

    private AbonadosCCDTO createSubscriberLine() throws BusinessException, RuleException {
        AbonadosCCDTO subscriber = linePrincipal.buildSubscriber(customerGossan);
        if (fatherId != null)
            subscriber.setCodAbonadoPadre(fatherId);
        return subscriber;
    }

    private CreateSubscriberLine createAteneaLine() throws RuleException, BusinessException {

        CreateSubscriberLine ateneaLine = null;

        Optional<String> fatherTxtTerminal = getPhoneFahterShareProduct();
        if (fatherTxtTerminal.isPresent()) {
            // alta de línea adicional
            CreateAdditionalLine additionalLine = new CreateAdditionalLine();
            additionalLine.setParentMsisdn(fatherTxtTerminal.get());
            additionalLine.setCustomer(addCustomerForAtenea());

            ateneaLine = additionalLine;
        } else {
            // alta normal
            CreateLine createLine = new CreateLine();
            createLine.setCustomer(addCustomerForAtenea());

            ateneaLine = createLine;
        }
        ateneaLine.setSubscribers((SubscriberLine) getLinePrincipal().buildAteneaPrincipalLine());
        return ateneaLine;
    }

    private Optional<String> getPhoneFahterShareProduct() {
        if (fatherId != null) {
            for (AbonadoPaqueteRelacionados item : fatherList) {
                if (item.getCodAbonado().equals(fatherId)) {
                    if (UtilsEnum.instance.esTelefonoMovil(item.getTxtTerminal()) && item.getProductId() != null
                            && item.getProductId().longValue() == Constantes.PRODUCTO_ATENEA_MOVIL_COMPARTIDO) {
                        return Optional.of(item.getTxtTerminal());
                    }
                }

            }
        }
        return Optional.empty();
    }

    private Customer addCustomerForAtenea() throws RuleException, BusinessException {
        Customer customer = new Customer();

        customer.setCustomerId(String.valueOf(customerId));
        customer.setDocument(customerGossan.getTxtIndfiscal());
        customer.setDocumentType(AteneaDocumentType.ofGossan(customerGossan.getTipoIdentificador().getId()).value());

        if (customerGossan.getNacionalidad() != null) {
            PaisGEDTO pais = paisGEBusiness.findById(new PaisGEDTO(customerGossan.getNacionalidad().getId(), null, null));
            if (pais != null) {
                customer.setNacionalidad(pais.getName());
            } else {
                customer.setNacionalidad(String.valueOf(customerGossan.getNacionalidad().getId()));
            }
        }

        if (customerGossan.getTipoIdentificador().getId().equals(TipoIdentificacionEnum.CIF.getValue())) {
            customer.setType(CustomerType.EMPRESA.value());
            customer.setSocialReason(customerGossan.getTxtNombre());
        } else {
            customer.setType(CustomerType.PARTICULAR.value());
            customer.setFirstName(customerGossan.getTxtApellido());
            customer.setLastName(customerGossan.getTxtLastApellido());
            customer.setName(customerGossan.getTxtNombre());
        }

        return customer;
    }

    private void addShareLine(SubscriberLine ateneaLine, AbonadosCCDTO subscriber) throws BusinessException, RuleException {
        if (isSharePackage(subscriber.getPaquete().getId()) && linesAdditionals != null && !linesAdditionals.isEmpty()) {

            subscriber.setSubscribersChild(new ArrayList<>());
            ateneaLine.setShared(new ArrayList<>());

            for (LineComponent shareLine : linesAdditionals) {
                shareLine.setOfferId(shareOfferId);

                subscriber.getSubscribersChild().add(shareLine.buildSubscriber(customerGossan));

                ateneaLine.getShared().add(shareLine.buildAteneaShareLine());
            }
        }
    }

    private boolean validateConfigurationSubscriber(AbonadosCCDTO subscriber) throws BusinessException, RuleException {

        boolean isValid = true;
        FacesContext context = FacesContext.getCurrentInstance();

        isValid = isValidCustomer();

        isValid = isValid && isValidSubscriber(subscriber, context);

        if (isValid && subscriber.getSubscribersChild() != null && !subscriber.getSubscribersChild().isEmpty()) {
            for (AbonadosCCDTO ele : subscriber.getSubscribersChild())
                isValid = isValid && isValidSubscriber(ele, context);
        }
        return isValid;
    }

    private boolean isValidSubscriber(AbonadosCCDTO subscriber, FacesContext context) throws BusinessException, RuleException {
        boolean passValidation = true;

        if (StringUtils.isBlank(subscriber.getTxtTerminal())) {
            passValidation = false;
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_MSISDN)));
        } else {
            if (subscriber.getId() == null && Boolean.TRUE.equals(abonadosCCBusiness.existeTxtTerminal(subscriber))) {
                passValidation = false;
                context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_UNIQUE_MSISDN)));
            }
        }
        if (subscriber.getPaquete() == null || subscriber.getPaquete().getId() == null) {
            passValidation = false;
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_PACKAGE)));
        }

        if (subscriber.getCodComercial() == null) {
            passValidation = false;
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_COMERCIAL)));
        }

        return passValidation;

    }

    private boolean validateConfigurationAtenea(SubscriberLine line) {
        boolean passValidation = true;
        FacesContext context = FacesContext.getCurrentInstance();

        if (line.getShared() != null && !line.getShared().isEmpty()) {
            for (es.gossan.it.atenea.model.line.create.Line shareline : line.getShared())
                passValidation = passValidation && validateLineWithFatherAtenea(line, shareline, context);
        }

        return passValidation;
    }

    private boolean validateLineWithFatherAtenea(SubscriberLine father, es.gossan.it.atenea.model.line.create.Line line, FacesContext context) {
        boolean passValidation = true;

        if (father.getMsisdn().equals(line.getMsisdn())) {
            passValidation = false;
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_MSISDN_NOT_SAME, line.getMsisdn())));
        }

        if (father.getIccid() != null && father.getIccid().equals(line.getIccid())) {
            passValidation = false;
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_ICCID_NOT_SAME, line.getMsisdn())));
        }

        return passValidation;
    }

    public String cancel() {
        return new StringBuilder(StaticRed.SERVICIOS_CLIENTE).append(StaticRed.JSF_STATIC_REDIRECT)
                .append(AttributeEnum.COD_CLIENTE.name().toLowerCase()).append("=").append(customerId).toString();
    }

    public void onSelectFatherPackage() {
        AbonadoPaqueteRelacionados selectedSubscriber = null;
        if (fatherId != null && fatherList != null) {
            for (AbonadoPaqueteRelacionados subscriber : fatherList) {
                if (subscriber.getCodAbonado().equals(fatherId)) {
                    selectedSubscriber = subscriber;
                    break;
                }
            }
        }

        try {
            if (selectedSubscriber != null) {
                loadPackages(Optional.of(selectedSubscriber));
                linePrincipal.updateAttributeValues(
                        abonadoAtributoCCBusiness.find(new AbonadoAtributoCCDTO(new AbonadosCCDTO(selectedSubscriber.getCodAbonado()))));
            } else {
                loadPackages(Optional.empty());
            }
            linePrincipal.refreshPackageList(packagesList);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    // --- setter / getter

    public LineComponent getLinePrincipal() {
        return linePrincipal;
    }

    public List<LineComponent> getLinesAdditionals() {
        return linesAdditionals;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setPaquetesMKBusiness(IPaquetesMKBusiness paquetesMKBusiness) {
        this.paquetesMKBusiness = paquetesMKBusiness;
    }

    public void setPaqueteServicioMKBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
    }

    public void setTipoIdentificadorCCBusiness(ITipoIdentificadorCCBusiness tipoIdentificadorCCBusiness) {
        this.tipoIdentificadorCCBusiness = tipoIdentificadorCCBusiness;
    }

    public void setPaisGEBusiness(IPaisGEBusiness paisGEBusiness) {
        this.paisGEBusiness = paisGEBusiness;
    }

    public boolean isShowBttnAdditonalLine() {
        return showBttnAdditonalLine;
    }

    public boolean isShowAdditonalLine() {
        return showAdditonalLine;
    }

    public void setPaqueteRelacionMKBusiness(IPaqueteRelacionMKBusiness paqueteRelacionMKBusiness) {
        this.paqueteRelacionMKBusiness = paqueteRelacionMKBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public List<AbonadoPaqueteRelacionados> getFatherList() {
        return fatherList;
    }

    public Long getFatherId() {
        return fatherId;
    }

    public void setFatherId(Long fatherId) {
        this.fatherId = fatherId;
    }

    public void setAtributosCCBusiness(IAtributosBusiness atributosCCBusiness) {
        this.atributosCCBusiness = atributosCCBusiness;
    }

    public void setComercialMKBusiness(IComercialMKBusiness comercialMKBusiness) {
        this.comercialMKBusiness = comercialMKBusiness;
    }

    public void setAteneaServiceFactory(AteneaServiceFactory ateneaServiceFactory) {
        this.ateneaServiceFactory = ateneaServiceFactory;
    }

    public void setServiciosAteneaPRBusiness(IServiciosAteneaPRBusiness serviciosAteneaPRBusiness) {
        this.serviciosAteneaPRBusiness = serviciosAteneaPRBusiness;
    }

    public void setAbonadoAtributoCCBusiness(IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness) {
        this.abonadoAtributoCCBusiness = abonadoAtributoCCBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setCreateAteneaFactory(CreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
    }

    public void setCreateSubscriberAteneaBusiness(CreateSubscriberAteneaBusiness createSubscriberAteneaBusiness) {
        this.createSubscriberAteneaBusiness = createSubscriberAteneaBusiness;
    }

    public boolean isFix() {
        return fix;
    }

    public void setFix(boolean fix) {
        this.fix = fix;
    }

    public String getFixedOrderId() {
        return fixedOrderId;
    }

    public void setFixedOrderId(String fixedOrderId) {
        this.fixedOrderId = fixedOrderId;
    }

}
