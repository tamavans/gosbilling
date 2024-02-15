package es.gossan.gosbilling.abonado.cc.bean.atenea;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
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
import es.gossan.core.jsf.converter.FineDecimalConverter;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.bean.AbonadoCCUtils;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoPRStatus;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoServicioCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.atenea.Limits;
import es.gossan.gosbilling.abonado.cc.dto.atenea.Line;
import es.gossan.gosbilling.abonado.cc.dto.atenea.Portability;
import es.gossan.gosbilling.abonado.cc.dto.atenea.Restrictions;
import es.gossan.gosbilling.abonado.cc.dto.atenea.Titular;
import es.gossan.gosbilling.clientes.cc.bean.TipoIdentificacionEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteFacturasCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.ITipoIdentificadorCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteFacturasCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.TipoIdentificadorCCDTO;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.ComercialMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.direccion.ge.business.IPaisGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.provision.pr.bean.ProvisionEnum;
import es.gossan.gosbilling.provision.pr.business.IServiciosAteneaPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.ServiciosAteneaPRDTO;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.model.customer.AteneaDocumentType;
import es.gossan.it.atenea.model.customer.CustomerType;
import es.gossan.it.atenea.model.line.create.Customer;
import es.gossan.it.atenea.model.line.create.ShareLine;
import es.gossan.it.atenea.model.line.create.SubscriberLine;
import es.gossan.it.atenea.model.line.query.MSISDNCandidates;
import es.gossan.it.atenea.model.line.query.TypesMSISDN;
import es.gossan.it.atenea.service.line.MSISDNServices;
import es.gossan.it.atenea.service.line.SIMServices;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public class LineComponent implements Serializable {

    public static final int TIPO_CLIENTE_EMPRESA = 0;

    public static final int TIPO_CLIENTE_PARTICULAR = 1;

    private static final int TYPE_NUMBER_NORMAL = 0;

    private static final long serialVersionUID = -2387846134190349214L;

    private static final Logger logger = Logger.getLogger(LineComponent.class);

    private IServiciosAteneaPRBusiness serviciosAteneaPRBusiness;
    private AteneaServiceFactory ateneaServiceFactory;
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    private ITipoIdentificadorCCBusiness tipoIdentificadorCCBusiness;
    private IClienteFacturasCCBusiness clienteFacturasCCBusiness;
    private IPaisGEBusiness paisGEBusiness;
    private SIMServices simService;
    private MSISDNServices msisdnService;

    private Long customerId;

    private List<PaquetesMKDTO> packagesList;
    private List<PaqueteServicioMKDTO> allPackServices;
    private List<ServiciosMKDTO> servicesAteneaAvailables;
    private List<ServiciosMKDTO> servicesAvailables;
    private List<ServiciosMKDTO> servicesIncluded;
    private Set<Long> fixedMarkDisableService = Collections.emptySet();

    private List<TipoIdentificadorCCDTO> typesFiscalAvailables;
    private List<TipoIdentificadorCCDTO> typesFiscals;
    private List<PaisGEDTO> nations;

    private List<AbonadoAtributoCCDTO> attributes;
    private List<ComercialMKDTO> commercialList;
    private int selectedTimeZones;
    private String selectedMailBox;
    private Long commercialId;
    private List<Long> listSubscriberServicesId;

    /*
     * El valor por defecto deberá ser 1, esta campo vincula el abonado con la factura correspondiente de indicada en clientes_facturas. Será un valor
     * seleccionable del combo.
     * 
     * Si el usuario no selecciona o bien no hay valores para seleccionar debmeos guardar un 1. Esto se creó para que un cliente pudiese generar
     * varias facturas, cada factura se relaciona con el cliente por la tabla cc_clientes_facturas y el campo que relacion el abonado con la facura en
     * la que se va cobrar es este.
     * 
     * Para obtener el listado del combo lanzaremos una query de este tipo: SELECT COD_CLIENTE,IND_CONT,TXT_DESCRIPCION FROM CC_CLIENTE_FACTURAS WHERE
     * COD_CLIENTE=" + sCodCliente + " ORDER BY IND_CONT
     */
    private Integer indCtafacturable = 1;
    private List<ClienteFacturasCCDTO> facturas;

    private Line line;
    // true: newlinew, false: port
    private boolean newLine;
    private Long offerId;
    private boolean shareLine;
    private int typeNumber;
    private CacheMsisdn cacheMsisdn;

    private Long[] selectedIncludedServices = new Long[] {};
    private Long[] selectedOptionalServices = new Long[] {};
    private Long[] selectedAteneaOptionalServices = new Long[] {};

    private Consumer<Long> consumerOnSelectPackage = null;

    private Long subscriberMigrationId = null;

    public LineComponent(IServiciosAteneaPRBusiness serviciosAteneaPRBusiness, AteneaServiceFactory ateneaServiceFactory,
            IPaqueteServicioMKBusiness paqueteServicioMKBusiness, ITipoIdentificadorCCBusiness tipoIdentificadorCCBusiness,
            IPaisGEBusiness paisGEBusiness, List<PaquetesMKDTO> packagesList, Long customerId, List<ComercialMKDTO> commercialList,
            List<AbonadoAtributoCCDTO> attributes) {

        this(serviciosAteneaPRBusiness, ateneaServiceFactory, paqueteServicioMKBusiness, tipoIdentificadorCCBusiness, paisGEBusiness, packagesList,
                customerId, commercialList, attributes, null);
    }

    public LineComponent(IServiciosAteneaPRBusiness serviciosAteneaPRBusiness, AteneaServiceFactory ateneaServiceFactory,
            IPaqueteServicioMKBusiness paqueteServicioMKBusiness, ITipoIdentificadorCCBusiness tipoIdentificadorCCBusiness,
            IPaisGEBusiness paisGEBusiness, List<PaquetesMKDTO> packagesList, Long customerId, List<ComercialMKDTO> commercialList,
            List<AbonadoAtributoCCDTO> attributes, Consumer<Long> listenerOnSelectPackage) {
        super();
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
        this.tipoIdentificadorCCBusiness = tipoIdentificadorCCBusiness;
        this.paisGEBusiness = paisGEBusiness;
        this.packagesList = packagesList;
        this.consumerOnSelectPackage = listenerOnSelectPackage;
        this.customerId = customerId;
        this.commercialList = commercialList;
        this.attributes = attributes;
        this.ateneaServiceFactory = ateneaServiceFactory;
        this.serviciosAteneaPRBusiness = serviciosAteneaPRBusiness;
        this.listSubscriberServicesId = null;
        settingDefaultLine();
        settingDefaultProduct();

        configureAteneaServices();
    }

    private void settingDefaultLine() {
        newLine = false;
        shareLine = false;
        typeNumber = TYPE_NUMBER_NORMAL;

        line = new Line();
        line.setRestrictions(new Restrictions());
        line.getRestrictions().setDisablePremiumEntertainmentNumbers(true);
        line.getRestrictions().setPremiumInformationNumbers(true);
        line.getRestrictions().setDisablePremiumCall118Ab(true);
        line.getRestrictions().setDisablePremiumCall905907(true);
        line.getRestrictions().setDisablePremiumSms(true);
        line.getRestrictions().setDisableInternationalFordwarding(true);
        line.getRestrictions().setZonesRoaming(true);
        line.setLimits(new Limits());
        line.getLimits().setSendSmsBehavior(false);

        handleLineConfiguration();

        commercialId = null;
    }

    private void settingDefaultProduct() {
        if (packagesList != null && !packagesList.isEmpty()) {
            offerId = packagesList.get(0).getId();
            handleSelectedProduct();
        }
    }

    private void configureAteneaServices() {
        msisdnService = ateneaServiceFactory.createMSISDNServices();
        simService = ateneaServiceFactory.createSIMServices();
    }

    public void settingMigrationLine(AbonadosCCDTO subscriberMigra) {
        line.setMsisdn(subscriberMigra.getTxtTerminal());
        setNewLine(false);
        handleLineConfiguration();
        subscriberMigrationId = subscriberMigra.getId();
    }

    public LineComponent(IClienteFacturasCCBusiness clienteFacturasCCBusiness, IServiciosAteneaPRBusiness serviciosAteneaPRBusiness,
            AteneaServiceFactory ateneaServiceFactory, IPaqueteServicioMKBusiness paqueteServicioMKBusiness,
            ITipoIdentificadorCCBusiness tipoIdentificadorCCBusiness, IPaisGEBusiness paisGEBusiness, List<PaquetesMKDTO> packagesList,
            List<ComercialMKDTO> commercialList, AbonadosCCDTO subscriber) {

        this.clienteFacturasCCBusiness = clienteFacturasCCBusiness;
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
        this.tipoIdentificadorCCBusiness = tipoIdentificadorCCBusiness;
        this.paisGEBusiness = paisGEBusiness;
        this.packagesList = packagesList;
        this.commercialList = commercialList;
        this.ateneaServiceFactory = ateneaServiceFactory;
        this.serviciosAteneaPRBusiness = serviciosAteneaPRBusiness;
        this.listSubscriberServicesId = getServicesListID(subscriber);
        loadFromSubscriber(subscriber);

        configureAteneaServices();

    }

    private List<Long> getServicesListID(AbonadosCCDTO subscriber) {
        if (subscriber != null && subscriber.getServicios() != null && !subscriber.getServicios().isEmpty()) {
            List<Long> listServicesId = new ArrayList<Long>(subscriber.getServicios().size());
            for (AbonadoServicioCCDTO servicio : subscriber.getServicios()) {
                listServicesId.add(servicio.getServicio().getId());
            }
            return listServicesId;
        }
        return null;
    }

    private void loadFromSubscriber(AbonadosCCDTO subscriber) {
        newLine = true;
        shareLine = false;

        try {
            offerId = subscriber.getPaquete().getId();
            line = SubscriberToLine.get.from(subscriber);

            selectedMailBox = line.getMailbox();
            selectedTimeZones = line.getTimezone();

            if (line.getPortability() != null) {
                newLine = false;
                if (line.getPortability().isOtherTitular()) {
                    typesFiscals = tipoIdentificadorCCBusiness.findAll(null);
                    nations = paisGEBusiness.findAll(null);
                    loadFiscalTypes();
                }
            }

            handleSelectedProduct();

            if (subscriber.getServicios() != null && !subscriber.getServicios().isEmpty()) {
                List<Long> tempOptionalService = new ArrayList<Long>(subscriber.getServicios().size());
                List<Long> tempAteneaOptionalService = new ArrayList<Long>(subscriber.getServicios().size());

                Map<Long, ServiciosMKDTO> mapServicesAteneaAvailables = UtilsEnum.instance.list2Map(servicesAteneaAvailables);
                Map<Long, ServiciosMKDTO> mapServicesAvailables = UtilsEnum.instance.list2Map(servicesAvailables);
                fixedMarkDisableService = new TreeSet<>();

                for (AbonadoServicioCCDTO item : subscriber.getServicios()) {
                    if (servicesAteneaAvailables != null && mapServicesAteneaAvailables.containsKey(item.getServicio().getId())) {
                        if (item.getFecHasta() != null) {
                            fixedMarkDisableService.add(item.getServicio().getId());
                        }
                        tempAteneaOptionalService.add(item.getServicio().getId());
                    } else if (servicesAvailables != null && mapServicesAvailables.containsKey(item.getServicio().getId())) {
                        if (item.getFecHasta() != null) {
                            fixedMarkDisableService.add(item.getServicio().getId());
                        }
                        tempOptionalService.add(item.getServicio().getId());
                    }
                }

                selectedOptionalServices = tempOptionalService.toArray(new Long[] {});
                selectedAteneaOptionalServices = tempAteneaOptionalService.toArray(new Long[] {});
            }

            attributes = new ArrayList<>();

            if (subscriber.getAtributos() != null && !subscriber.getAtributos().isEmpty()) {
                for (AbonadoAtributoCCDTO attr : subscriber.getAtributos()) {
                    if (attr.getAtributo().getId().longValue() < Constantes.ATRIBUTO_HARD_LINKED)
                        attributes.add(attr);
                    else if (attr.getAtributo().getId().equals(Constantes.ATRIBUTO_MOVIL_TIPO_NUMERACION)) {
                        try {
                            typeNumber = Integer.parseInt(attr.getValue());
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }
                    }
                }
            }

            commercialId = subscriber.getCodComercial();
            indCtafacturable = subscriber.getIndCtafacturable();

            ClienteFacturasCCDTO filtroFc = new ClienteFacturasCCDTO();
            filtroFc.setCliente(subscriber.getCliente());
            facturas = clienteFacturasCCBusiness.find(filtroFc);

        } catch (RuleException re) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "", re.getMessage()));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    // end init.

    public void handleLineConfiguration() {
        if (!newLine && line.getPortability() == null) {

            line.setPortability(new Portability());
            line.getPortability().setPrepay(false);
            // LocalDate portabilityDate = LocalDate.now().plusDays(2l);
            // while (portabilityDate.getDayOfWeek().equals(DayOfWeek.SATURDAY) || portabilityDate.getDayOfWeek().equals(DayOfWeek.SUNDAY)) {
            // portabilityDate = portabilityDate.plusDays(1);
            // }
            // line.getPortability().setCahngeTime(Date.from(portabilityDate.atStartOfDay(ZoneId.systemDefault()).toInstant()));
        }
    }

    /**
     * 
     */
    public boolean checkICCID() {
        boolean isCorrect = true;
        if (line.getPortability() != null && line.getPortability().getIccidOrigin() != null
                && isICCIDAvatel(line.getPortability().getIccidOrigin())) {
            isCorrect = false;
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_NOT_ICCID_ORIGIN_VALID,
                                    (StringUtils.isBlank(line.getPortability().getIccidOrigin())) ? "" : line.getPortability().getIccidOrigin())));

        }

        return isCorrect;
    }

    public boolean isICCIDAvatel(String ICCD) {
        return ICCD != null && !StringUtils.isBlank(ICCD) && ICCD.trim().startsWith(Constantes.NUMERACION_INICIO_ICCID_AVATEL);
    }

    public void refreshPackageList(List<PaquetesMKDTO> packageList) {
        this.packagesList = packageList;
        settingDefaultProduct();
    }

    public void handleTypeNumber() {
        line.setMsisdn("");
    }

    public List<String> handlePhoneNumber(String query) {
        Map<String, String> params = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();

        if (StringUtils.isBlank(query)) {
            query = getQueryMsisdnInput(params);
        }

        if (StringUtils.isBlank(query) || query.length() == 9) {

            Integer selectTypeNumber = getOperationTypeNumber(params);

            Optional<TypesMSISDN> type = TypesMSISDN.fromValue(selectTypeNumber);

            if (type.isPresent()) {

                try {
                    if (cacheMsisdn == null || !cacheMsisdn.isCached(type.get().value(), query)) {
                        List<String> list = msisdnService.getNumbersAvailable(new MSISDNCandidates(type.get(), query, customerId));
                        cacheMsisdn = new CacheMsisdn(type.get().value(), query, list);
                    }
                    return cacheMsisdn.msisdns();

                } catch (AteneaDataException e) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "", e.getMessage()));
                }
            }
        }
        return Collections.emptyList();
    }

    private Integer getOperationTypeNumber(Map<String, String> params) {

        String source = StringUtils.substringBeforeLast(params.get("jakarta.faces.source"), ":");
        return Integer.parseInt(params.get(source + ":typeNumber"));
    }

    private String getQueryMsisdnInput(Map<String, String> params) {
        String source = StringUtils.substringBeforeLast(params.get("jakarta.faces.source"), ":");
        return params.get(source + ":msisdn_input");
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

    public void handlePortabilityPrepay() {
        if (line.getPortability() != null && !line.getPortability().isPrepay())
            line.getPortability().setIccidOrigin("");
    }

    public List<PaquetesMKDTO> handleSelectProduct(String query) {
        List<PaquetesMKDTO> filterlist = new ArrayList<>();
        for (PaquetesMKDTO p : packagesList) {
            if (StringUtils.startsWithIgnoreCase(p.getName(), query)) {
                filterlist.add(p);
            }
        }
        return filterlist;
    }

    public void handleSelectedProduct() {

        loadServices();

        if (consumerOnSelectPackage != null) {
            consumerOnSelectPackage.accept(offerId);
        }
    }

    private void loadServices() {

        servicesIncluded = new ArrayList<>();
        servicesAvailables = new ArrayList<>();
        servicesAteneaAvailables = new ArrayList<>();

        if (offerId != null) {

            try {

                PaqueteServicioMKDTO paqueteServicioMkDto = new PaqueteServicioMKDTO(new PaquetesMKDTO(offerId));
                paqueteServicioMkDto.setVigente(true);

                if (listSubscriberServicesId != null && !listSubscriberServicesId.isEmpty()) {
                    paqueteServicioMkDto.setListadoServiciosAbonado(listSubscriberServicesId);
                }

                allPackServices = paqueteServicioMKBusiness.find(paqueteServicioMkDto);
                if (allPackServices != null) {
                    servicesAvailables = new ArrayList<>();
                    for (PaqueteServicioMKDTO packService : allPackServices) {
                        if (Boolean.TRUE.equals(packService.getbIndOpcional()) && !packService.isDefaultSelected()) {
                            if (packService.getServicio().getProducto() != null && packService.getServicio().getProducto().getId() != null
                                    && (packService.getServicio().getProducto().getId().equals(Constantes.PRODUCTO_ATENEA_MOVIL)
                                            || packService.getServicio().getProducto().getId().equals(Constantes.PRODUCTO_ATENEA_MOVIL_BONUS)
                                            || packService.getServicio().getProducto().getId().equals(Constantes.PRODUCTO_ATENEA_MOVIL_COMPARTIDO))) {
                                servicesAteneaAvailables.add(packService.getServicio());
                            } else {
                                servicesAvailables.add(packService.getServicio());
                            }
                        } else if (Boolean.FALSE.equals(packService.getbIndOpcional())) {
                            servicesIncluded.add(packService.getServicio());
                        }
                    }

                    if (!servicesIncluded.isEmpty()) {
                        int index = 0;
                        selectedIncludedServices = new Long[servicesIncluded.size()];
                        for (ServiciosMKDTO servicio : servicesIncluded) {
                            selectedIncludedServices[index++] = servicio.getId().longValue();
                        }
                    } else {
                        selectedIncludedServices = new Long[] {};
                    }
                }
            } catch (BusinessException | RuleException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
    }

    public void handleOtherTitular() {
        try {
            if (typesFiscals == null) {
                typesFiscals = tipoIdentificadorCCBusiness.findAll(null);
            }

            if (nations == null) {
                nations = paisGEBusiness.findAll(null);
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

        if (line.getPortability().getTitular() == null) {
            line.getPortability().setTitular(new Titular());
            handleOtherTitularTypeNumber();
        }
    }

    public void handleOtherTitularTypeNumber() {
        if (line.getPortability().getTitular().getType() == null) {
            line.getPortability().getTitular().setType(TIPO_CLIENTE_PARTICULAR);
        }

        if (line.getPortability().getTitular().getType().intValue() == TIPO_CLIENTE_EMPRESA) {
            line.getPortability().getTitular().setDocumentType(TipoIdentificacionEnum.CIF.getValue());
        } else {
            line.getPortability().getTitular().setDocumentType(TipoIdentificacionEnum.DNI.getValue());
        }

        loadFiscalTypes();
    }

    private void loadFiscalTypes() {
        typesFiscalAvailables = new ArrayList<>();
        for (TipoIdentificadorCCDTO fiscalIdType : typesFiscals) {
            if (line.getPortability().getTitular().getType().intValue() == TIPO_CLIENTE_PARTICULAR
                    && fiscalIdType.getId().longValue() != TipoIdentificacionEnum.CIF.getValue()) {
                typesFiscalAvailables.add(fiscalIdType);
            } else if (line.getPortability().getTitular().getType().intValue() == TIPO_CLIENTE_EMPRESA
                    && fiscalIdType.getId().longValue() == TipoIdentificacionEnum.CIF.getValue()) {
                typesFiscalAvailables.add(fiscalIdType);
                break;
            }
        }
    }

    public void updateAttributeValues(List<AbonadoAtributoCCDTO> fatherAttributesSubscriber) {
        if (fatherAttributesSubscriber != null && !fatherAttributesSubscriber.isEmpty()) {
            Map<Long, String> mapValue = new HashMap<>();
            for (AbonadoAtributoCCDTO attr : fatherAttributesSubscriber) {
                mapValue.put(attr.getAtributo().getId(), attr.getValue());
            }

            for (AbonadoAtributoCCDTO attr : attributes) {
                attr.setValue(mapValue.get(attr.getAtributo().getId()));
            }
        }

    }

    public AbonadosCCDTO buildSubscriber(ClienteCCDTO customer) throws BusinessException, RuleException {
        AbonadosCCDTO subscriber = new AbonadosCCDTO();
        subscriber.setId(subscriberMigrationId);

        subscriber.setCliente(new ClienteCCDTO(customerId));
        subscriber.setTxtTerminal(line.getMsisdn());
        subscriber.setPaquete(new PaquetesMKDTO(offerId));
        subscriber.setCiclo(new CiclosBIDTO(customer.getCiclo().getId()));
        subscriber.setCodProvision(ProvisionEnum.ATENEA.getValue());

        subscriber.setCodComercial(commercialId);

        if (indCtafacturable == null) {
            subscriber.setIndCtafacturable(1);
        } else {
            subscriber.setIndCtafacturable(indCtafacturable);
        }

        subscriber.setServicios(new ArrayList<>());

        addServices(subscriber);

        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_ICCID, line.getIccid());

        if (!newLine) {
            addPortabilityConfig(subscriber);
        } else {
            subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_TIPO_ALTA, Constantes.TIPO_ALTA_MOVIL_LINEA_NUEVA);
        }

        addRestrictions(subscriber);
        addLimits(subscriber);
        addMailBox(subscriber);

        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_TIPO_NUMERACION, String.valueOf(typeNumber));
        subscriber.setPrStatus(AbonadoPRStatus.IN_PROGRESS.value());

        if (attributes != null && !attributes.isEmpty())
            subscriber.getAtributos().addAll(attributes);
        return subscriber;
    }

    private void addServices(AbonadosCCDTO subscriber) throws BusinessException, RuleException {
        List<PaqueteServicioMKDTO> optionalServices = paqueteServicioMKBusiness.find(new PaqueteServicioMKDTO(new PaquetesMKDTO(offerId)));
        if (optionalServices != null) {

            if (selectedOptionalServices != null && selectedOptionalServices.length > 0) {
                for (Long serviceId : selectedOptionalServices) {
                    for (PaqueteServicioMKDTO serviceItem : optionalServices) {
                        if (serviceItem.getServicio().getId().equals(serviceId)) {
                            subscriber.getServicios().add(AbonadoCCUtils.createOptionalService(subscriber, serviceItem));
                        }
                    }
                }
            }

            if (selectedAteneaOptionalServices != null && selectedAteneaOptionalServices.length > 0) {
                for (Long serviceId : selectedAteneaOptionalServices) {
                    for (PaqueteServicioMKDTO serviceItem : optionalServices) {
                        if (serviceItem.getServicio().getId().equals(serviceId)) {
                            subscriber.getServicios().add(AbonadoCCUtils.createOptionalService(subscriber, serviceItem));
                        }
                    }
                }
            }

            if (optionalServices != null) {
                for (PaqueteServicioMKDTO serviceItem : optionalServices) {
                    if (serviceItem.isDefaultSelected()) {
                        subscriber.getServicios().add(AbonadoCCUtils.createOptionalService(subscriber, serviceItem));
                    }
                }
            }
        }
    }

    private void addPortabilityConfig(AbonadosCCDTO subscriber) {
        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_TIPO_ALTA, Constantes.TIPO_ALTA_MOVIL_PORTABILIDAD);

        if (this.line.getPortability().getCahngeTime() != null) {
            subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_FEC_PORTABILIDAD,
                    new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT).format(this.line.getPortability().getCahngeTime()));
        }

        if (this.line.getPortability().isPrepay()) {
            subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_ICCID_DONANTE, this.line.getPortability().getIccidOrigin());
        }

        if (this.line.getPortability().isOtherTitular()) {
            subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_TITULAR_NOMBRE, this.line.getPortability().getTitular().getName());
            subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_TITULAR_PRIMER_APELLIDO, this.line.getPortability().getTitular().getFirstName());
            subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_TITULAR_SEGUNDO_APELLIDO, this.line.getPortability().getTitular().getLastName());

            subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_TITULAR_NACIONALIDAD,
                    String.valueOf(this.line.getPortability().getTitular().getNacionalidad()));
            subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_TITULAR_FISCAL_ID, this.line.getPortability().getTitular().getDocument());
            subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_TITULAR_FISCAL_TIPO,
                    this.line.getPortability().getTitular().getDocumentType().toString());
            subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_TITULAR_TIPO_CLIENTE,
                    String.valueOf(this.line.getPortability().getTitular().getType()));
        }
    }

    private void addLimits(AbonadosCCDTO subscriber) {
        if (line.getLimits() != null) {
            subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_LIMITS_SMS_BEHAVIOR, String.valueOf(line.getLimits().isSendSmsBehavior()));
            if (this.line.getLimits().getBillshockLimit() != null)
                subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_LIMITS_BILLSHOCK_LIMIT, this.line.getLimits().getBillshockLimit().toString());
            if (this.line.getLimits().getConsumptionLimit() != null)
                subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_LIMITS_CONSUMPTION_LIMIT, this.line.getLimits().getConsumptionLimit().toString());
            if (this.line.getLimits().getSharedConsumptionLimit() != null)
                subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_LIMITS_SHARE_CONSUMPTION_LIMIT,
                        new FineDecimalConverter().getAsString(null, null, this.line.getLimits().getSharedConsumptionLimit()));
        }
    }

    private void addRestrictions(AbonadosCCDTO subscriber) {
        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_OUTGOING_CALLS, String.valueOf(this.line.getRestrictions().isOutgoingCalls()));
        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_DATA, String.valueOf(this.line.getRestrictions().isData()));
        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_INTERNATIONA_CALLS,
                String.valueOf(this.line.getRestrictions().isInternationalCalls()));
        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_PREMIUM_INFORMATION_NUMBERS,
                String.valueOf(this.line.getRestrictions().isPremiumInformationNumbers()));
        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_OUTGOING_SMS, String.valueOf(this.line.getRestrictions().isOutgoingSms()));
        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_INCOMING_SMS, String.valueOf(this.line.getRestrictions().isIncomingSms()));

        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_INTERNATIONAL_FORDWARDING,
                String.valueOf(this.line.getRestrictions().isDisableInternationalFordwarding()));
        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_GLOBAL_ROAMING,
                String.valueOf(this.line.getRestrictions().isDisableGlobalRoaming()));

        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_PREMIUM_ENTERTAINMENT_NUMBERS,
                String.valueOf(this.line.getRestrictions().isDisablePremiumEntertainmentNumbers()));
        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_PREMIUM_SMS,
                String.valueOf(this.line.getRestrictions().isDisablePremiumSms()));

        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_ZONES_ROAMING, String.valueOf(this.line.getRestrictions().isZonesRoaming()));
        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_DATA_ROAMING, String.valueOf(this.line.getRestrictions().isDataRoaming()));
        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_VOICE_ROAMING, String.valueOf(this.line.getRestrictions().isVoiceRoaming()));

        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_PREMIUM_118AB,
                String.valueOf(this.line.getRestrictions().isDisablePremiumCall118Ab()));
        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_PREMIUM_901_902,
                String.valueOf(this.line.getRestrictions().isDisablePremiumCall901902()));
        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_PREMIUM_905_907,
                String.valueOf(this.line.getRestrictions().isDisablePremiumCall905907()));

    }

    private void addMailBox(AbonadosCCDTO subscriber) {
        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_MAILBOX_LANG, selectedMailBox);
        subscriber.addAttribute(Constantes.ATRIBUTO_MOVIL_MAILBOX_TZ, String.valueOf(selectedTimeZones));
    }

    public SubscriberLine buildAteneaPrincipalLine() throws BusinessException, RuleException {
        return (SubscriberLine) buildAteneaLine();
    }

    private es.gossan.it.atenea.model.line.create.Line buildAteneaLine() throws BusinessException, RuleException {
        es.gossan.it.atenea.model.line.create.Line ateneaLine = null;

        if (shareLine) {
            ShareLine ateneaShareLine = new ShareLine();
            ateneaShareLine.setLimits(new es.gossan.it.atenea.model.line.create.Limits());
            ateneaShareLine.getLimits().setSharedConsumptionLimit(this.line.getLimits().getSharedConsumptionLimit());
            ateneaLine = ateneaShareLine;
        } else {
            ateneaLine = new es.gossan.it.atenea.model.line.create.SubscriberLine();
            ateneaLine.setLimits(new es.gossan.it.atenea.model.line.create.Limits());
        }

        ateneaLine.setIccid(this.line.getIccid());
        ateneaLine.setMsisdn(this.line.getMsisdn());

        configureProductForAteneaBuilder(ateneaLine);

        if (!newLine) {
            ateneaLine.setPortability(new es.gossan.it.atenea.model.line.create.Portability());
            ateneaLine.getPortability().setChangeWindow(this.line.getPortability().getCahngeTime());

            if (this.line.getPortability().isPrepay()) {
                ateneaLine.getPortability().setIccid(this.line.getPortability().getIccidOrigin());
            }

            if (this.line.getPortability().isOtherTitular()) {
                Customer customer = new es.gossan.it.atenea.model.line.create.Customer();
                ateneaLine.getPortability().setChildCustomer(customer);

                customer.setDocument(this.line.getPortability().getTitular().getDocument());
                customer.setDocumentType(AteneaDocumentType.ofGossan(this.line.getPortability().getTitular().getDocumentType()).value());

                if (AteneaDocumentType.CIF.value() == customer.getDocumentType().intValue()) {
                    customer.setType(CustomerType.EMPRESA.value());
                    customer.setSocialReason(this.line.getPortability().getTitular().getName());
                } else {
                    customer.setType(CustomerType.PARTICULAR.value());
                    customer.setName(this.line.getPortability().getTitular().getName());
                    customer.setFirstName(this.line.getPortability().getTitular().getFirstName());
                    customer.setLastName(this.line.getPortability().getTitular().getLastName());
                }
                customer.setNacionalidad(getSelectedNationName());

            }
        }

        ateneaLine.setRestrictions(new es.gossan.it.atenea.model.line.create.Restrictions());
        ateneaLine.getRestrictions().setOutgoingCalls(this.line.getRestrictions().isOutgoingCalls());
        ateneaLine.getRestrictions().setData(this.line.getRestrictions().isData());
        ateneaLine.getRestrictions().setInternationalCalls(this.line.getRestrictions().isInternationalCalls());
        ateneaLine.getRestrictions().setPremiumInformationNumbers(this.line.getRestrictions().isPremiumInformationNumbers());
        ateneaLine.getRestrictions().setOutgoingSms(this.line.getRestrictions().isOutgoingSms());
        ateneaLine.getRestrictions().setIncomingSms(this.line.getRestrictions().isIncomingSms());

        ateneaLine.getRestrictions().setDisableInternationalFordwarding(this.line.getRestrictions().isDisableInternationalFordwarding());
        ateneaLine.getRestrictions().setDisableGlobalRoaming(this.line.getRestrictions().isDisableGlobalRoaming());
        ateneaLine.getRestrictions().setDisablePremiumEntertainmentNumbers(this.line.getRestrictions().isDisablePremiumEntertainmentNumbers());
        ateneaLine.getRestrictions().setDisablePremiumSms(this.line.getRestrictions().isDisablePremiumSms());

        ateneaLine.getRestrictions().setZonesRoaming(this.line.getRestrictions().isZonesRoaming());
        ateneaLine.getRestrictions().setDataRoaming(this.line.getRestrictions().isDataRoaming());
        ateneaLine.getRestrictions().setVoiceRoaming(this.line.getRestrictions().isVoiceRoaming());

        ateneaLine.getRestrictions().setDisablePremiumCall118Ab(this.line.getRestrictions().isDisablePremiumCall118Ab());
        ateneaLine.getRestrictions().setDisablePremiumCall901902(this.line.getRestrictions().isDisablePremiumCall901902());
        ateneaLine.getRestrictions().setDisablePremiumCall905907(this.line.getRestrictions().isDisablePremiumCall905907());

        ateneaLine.getLimits().setBillshockLimit(this.line.getLimits().getBillshockLimit());
        ateneaLine.getLimits().setConsumptionLimit(this.line.getLimits().getConsumptionLimit());
        ateneaLine.getLimits().setSendSmsBehavior(this.line.getLimits().isSendSmsBehavior());

        ateneaLine.setLanguage(selectedMailBox);
        ateneaLine.setTimezone(selectedTimeZones);

        return ateneaLine;
    }

    private void configureProductForAteneaBuilder(es.gossan.it.atenea.model.line.create.Line ateneaLine) throws BusinessException, RuleException {
        Map<Long, ServiciosAteneaPRDTO> mapServiciosAteneaProduct = serviciosAteneaPRBusiness.mapServicicesByPackage(offerId);

        Optional<Long> ateneaProduct = getAteneaProductWithMap(mapServiciosAteneaProduct);

        if (!ateneaProduct.isPresent()) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ATENEA_VALIDA_PRODUCT_NO_CONFIG));
        }
        ateneaLine.setOfferId(ateneaProduct.get());

        List<Integer> bonus = getAteneaBonus(mapServiciosAteneaProduct);
        if (!bonus.isEmpty()) {
            ateneaLine.setBonusIds(bonus);
        }
    }

    private String getSelectedNationName() {
        if (this.line.getPortability().getTitular().getNacionalidad() == null)
            return null;

        if (nations != null && !nations.isEmpty()) {
            for (PaisGEDTO item : nations) {
                if (item.getId().equals(this.line.getPortability().getTitular().getNacionalidad()))
                    return item.getName();
            }
        }
        return String.valueOf(this.line.getPortability().getTitular().getNacionalidad());
    }

    public Optional<Long> getAteneaProduct() throws BusinessException, RuleException {
        Map<Long, ServiciosAteneaPRDTO> mapServiciosAteneaProduct = serviciosAteneaPRBusiness.mapServicicesByPackage(offerId);
        return getAteneaProductWithMap(mapServiciosAteneaProduct);
    }

    private Optional<Long> getAteneaProductWithMap(Map<Long, ServiciosAteneaPRDTO> mapServiciosAteneaProduct)
            throws BusinessException, RuleException {
        ServiciosAteneaPRDTO serviceAtenea = null;
        List<PaqueteServicioMKDTO> packServices = paqueteServicioMKBusiness.find(new PaqueteServicioMKDTO(new PaquetesMKDTO(offerId)));
        for (PaqueteServicioMKDTO service : packServices) {
            serviceAtenea = mapServiciosAteneaProduct.get(service.getServicio().getId());
            if (serviceAtenea != null && serviceAtenea.getIndTipo().intValue() == 0)
                return Optional.of(Long.parseLong(serviceAtenea.getCodAtenea()));
        }
        return Optional.empty();
    }

    private List<Integer> getAteneaBonus(Map<Long, ServiciosAteneaPRDTO> mapServiciosAteneaProduct) throws BusinessException {
        List<Integer> bonus = new ArrayList<>();

        if (selectedAteneaOptionalServices != null) {

            ServiciosAteneaPRDTO ateneaService = null;
            for (Long selecteService : selectedAteneaOptionalServices) {
                if (mapServiciosAteneaProduct.containsKey(selecteService)) {
                    ateneaService = mapServiciosAteneaProduct.get(selecteService);
                    if (ateneaService.getIndTipo() != null && ateneaService.getIndTipo().intValue() == 1) {
                        bonus.add(Integer.parseInt(ateneaService.getCodAtenea()));
                    }
                }
            }
        }
        return bonus;
    }

    public ShareLine buildAteneaShareLine() throws BusinessException, RuleException {
        if (!shareLine)
            throw new IllegalAccessError();
        return (ShareLine) buildAteneaLine();
    }

    public boolean isValid() {
        FacesContext context = FacesContext.getCurrentInstance();
        return LineComponenteValidation.validate(line, context) && validAttributes(context) && checkICCID();
    }

    private boolean validAttributes(FacesContext context) {
        boolean valid = true;
        if (attributes != null && !attributes.isEmpty()) {
            for (AbonadoAtributoCCDTO attr : attributes) {
                if (attr.getAtributo() != null && attr.getAtributo().isBindObligatorio() && StringUtils.isBlank(attr.getValue())) {
                    valid = false;
                    context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, attr.getAtributo().getName())));
                }
            }
        }
        return valid;
    }

    public boolean isNewLine() {
        return newLine;
    }

    public void setNewLine(boolean newLine) {
        this.newLine = newLine;
    }

    public Long getOfferId() {
        return offerId;
    }

    public void setOfferId(Long offerId) {
        this.offerId = offerId;
    }

    public boolean isShareLine() {
        return shareLine;
    }

    public void setShareLine(boolean shareLine) {
        this.shareLine = shareLine;
    }

    public int getTypeNumber() {
        return typeNumber;
    }

    public void setTypeNumber(int typeNumber) {
        this.typeNumber = typeNumber;
    }

    public Long[] getSelectedOptionalServices() {
        return selectedOptionalServices;
    }

    public void setSelectedOptionalServices(Long[] selectedOptionalServices) {
        this.selectedOptionalServices = selectedOptionalServices;
    }

    public Long[] getSelectedAteneaOptionalServices() {
        return selectedAteneaOptionalServices;
    }

    public void setSelectedAteneaOptionalServices(Long[] selectedAteneaOptionalServices) {
        this.selectedAteneaOptionalServices = selectedAteneaOptionalServices;
    }

    public List<PaquetesMKDTO> getPackagesList() {
        return packagesList;
    }

    public List<ServiciosMKDTO> getServicesAvailables() {
        return servicesAvailables;
    }

    public List<TipoIdentificadorCCDTO> getTypesFiscalAvailables() {
        return typesFiscalAvailables;
    }

    public List<PaisGEDTO> getNations() {
        return nations;
    }

    public Line getLine() {
        return line;
    }

    public List<AbonadoAtributoCCDTO> getAttributes() {
        return attributes;
    }

    public Long getCommercialId() {
        return commercialId;
    }

    public void setCommercialId(Long commercialId) {
        this.commercialId = commercialId;
    }

    public List<ComercialMKDTO> getCommercialList() {
        return commercialList;
    }

    public int getSelectedTimeZones() {
        return selectedTimeZones;
    }

    public void setSelectedTimeZones(int selectedTimeZones) {
        this.selectedTimeZones = selectedTimeZones;
    }

    public String getSelectedMailBox() {
        return selectedMailBox;
    }

    public void setSelectedMailBox(String selectedMailBox) {
        this.selectedMailBox = selectedMailBox;
    }

    public boolean isMigrationMode() {
        return subscriberMigrationId != null;
    }

    public List<ServiciosMKDTO> getServicesAteneaAvailables() {
        return servicesAteneaAvailables;
    }

    public List<ServiciosMKDTO> getServicesIncluded() {
        return servicesIncluded;
    }

    public void setServicesIncluded(List<ServiciosMKDTO> servicesIncluded) {
        this.servicesIncluded = servicesIncluded;
    }

    public Long[] getSelectedIncludedServices() {
        return selectedIncludedServices;
    }

    public Integer getIndCtafacturable() {
        return indCtafacturable;
    }

    public void setIndCtafacturable(Integer indCtafacturable) {
        this.indCtafacturable = indCtafacturable;
    }

    public List<ClienteFacturasCCDTO> getFacturas() {
        return facturas;
    }

    public void setFacturas(List<ClienteFacturasCCDTO> facturas) {
        this.facturas = facturas;
    }

    public Set<Long> getFixedMarkDisableService() {
        return fixedMarkDisableService;
    }

}
