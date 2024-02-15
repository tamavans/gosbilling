package es.gossan.gosbilling.abonado.cc.bean.atenea;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoAtributoCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoServicioCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.atenea.UpdateSubscriberAteneaBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoPaqueteRelacionados;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoServicioCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteFacturasCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.ITipoIdentificadorCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.comercial.mk.business.IComercialMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.direccion.ge.business.IPaisGEBusiness;
import es.gossan.gosbilling.integration.atenea.CreateAteneaFactory;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.provision.pr.business.IServiciosAteneaPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.ServiciosAteneaPRDTO;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.model.line.update.UpdateLine;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public class AbonadoEditarLineaMovil implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 5940992511220776966L;

    private static final Logger logger = Logger.getLogger(AbonadoEditarLineaMovil.class);

    private IAbonadosCCBusiness abonadosCCBusiness;
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;
    private IServiciosAteneaPRBusiness serviciosAteneaPRBusiness;
    private IClienteFacturasCCBusiness clienteFacturasCCBusiness;
    private CreateAteneaFactory createAteneaFactory;
    private UpdateSubscriberAteneaBusiness updateSubscriberAteneaBusiness;

    private IPaisGEBusiness paisGEBusiness;

    private ITipoIdentificadorCCBusiness tipoIdentificadorCCBusiness;
    private IPaquetesMKBusiness paquetesMKBusiness;
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    private IComercialMKBusiness comercialMKBusiness;

    private AbonadosCCDTO subscriber;
    private AbonadoPaqueteRelacionados father;
    private Long fatherId;
    private List<AbonadoPaqueteRelacionados> availablesPrincipalLines;
    private List<AbonadosCCDTO> childs = null;

    private boolean unlink = false;
    private boolean instalado = false;

    private Date dismissDate = null;

    private LineComponent line;
    private List<LineComponent> linesAdditionals = null;
    private List<PaquetesMKDTO> packagesList;

    private PaquetesMKDTO packageOrigin = null;

    public void init() {
        try {
            loadSubscriber();
            loadPackages();
            loadLine();

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void loadSubscriber() throws RuleException, BusinessException {
        Long codAbonado = Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase()));

        subscriber = abonadosCCBusiness.findById(new AbonadosCCDTO(codAbonado));

        instalado = subscriber.getFecInstalacion() != null;

        if (subscriber.getCodAbonadoPadre() != null && !instalado) {
            AbonadosCCDTO subscriberFather = abonadosCCBusiness.findById(new AbonadosCCDTO(subscriber.getCodAbonadoPadre()));

            AbonadoAtributoCCDTO orderId = getOrder(subscriber);
            AbonadoAtributoCCDTO orderIdFather = getOrder(subscriberFather);

            if (subscriberFather.getFecInstalacion() == null && isSharePackage(subscriberFather.getPaquete().getId()) && orderId != null
                    && orderIdFather != null && StringUtils.equalsIgnoreCase(orderId.getValue(), orderIdFather.getValue())) {
                subscriber = subscriberFather;
            }
        }

        if (subscriber.getCodAbonadoPadre() != null) {
            father = getFatherRelPackages(subscriber);
        } else {
            availablesPrincipalLines = availableSubscriberPrincipaLine();
        }

        dismissDate = subscriber.getFecBaja();

        getAtributes(subscriber);

        packageOrigin = paquetesMKBusiness.findById(new PaquetesMKDTO(subscriber.getPaquete().getId()));

    }

    private void getAtributes(AbonadosCCDTO subscriber) throws RuleException, BusinessException {
        subscriber.setAtributos(abonadoAtributoCCBusiness.obtenerAtributosAbonado(new AbonadoAtributoCCDTO(new AbonadosCCDTO(subscriber.getId()))));
        List<AbonadoServicioCCDTO> opcionales = abonadoServicioCCBusiness
                .obtenerServiciosVigentesAbonados(new AbonadoServicioCCDTO(new AbonadosCCDTO(subscriber.getId())));
        if (opcionales != null && !opcionales.isEmpty()) {
            subscriber.setServicios(new ArrayList<>());
            for (AbonadoServicioCCDTO servicio : opcionales) {
                if (servicio.getFecHasta() == null || servicio.getFecHasta().after(new Date()))
                    subscriber.getServicios().add(servicio);
            }
        }
    }

    private AbonadoPaqueteRelacionados getFatherRelPackages(AbonadosCCDTO subscriber) throws RuleException, BusinessException {
        AbonadoPaqueteRelacionados fatherSubscriberRelPackages = null;
        AbonadosCCDTO entityFather = abonadosCCBusiness.getMinimalById(new AbonadosCCDTO(subscriber.getCodAbonadoPadre()));

        List<AbonadoPaqueteRelacionados> packageAvailables = availableSubscriberPrincipaLine();
        if (packageAvailables != null) {
            for (AbonadoPaqueteRelacionados item : packageAvailables) {
                if (item.getCodAbonado().equals(entityFather.getId())) {
                    if (item.getRelPackagesId() == null) {
                        item.setRelPackagesId(Collections.singletonList(subscriber.getPaquete().getId()));
                    } else if (!item.getRelPackagesId().contains(subscriber.getPaquete().getId())) {
                        item.getRelPackagesId().add(subscriber.getPaquete().getId());
                    }
                    return item;
                }
            }
        }
        fatherSubscriberRelPackages = new AbonadoPaqueteRelacionados();
        fatherSubscriberRelPackages.setCodAbonado(entityFather.getId());
        fatherSubscriberRelPackages.setTxtTerminal(entityFather.getTxtTerminal());
        fatherSubscriberRelPackages.setPackageId(entityFather.getPaquete().getId());
        fatherSubscriberRelPackages.setRelPackagesId(Collections.singletonList(subscriber.getPaquete().getId()));

        PaquetesMKDTO paqueteProduct = paquetesMKBusiness.findById(new PaquetesMKDTO(entityFather.getPaquete().getId()));
        if (paqueteProduct.getProducto() != null)
            fatherSubscriberRelPackages.setProductId(paqueteProduct.getProducto().getId());
        return fatherSubscriberRelPackages;

    }

    private void loadPackages() throws BusinessException, RuleException {
        if (father != null) {
            loadPackages(Optional.of(father));
        } else {
            loadPackages(Optional.empty());
        }
    }

    private void loadPackages(Optional<AbonadoPaqueteRelacionados> principalPackage) throws BusinessException, RuleException {

        PaquetesMKDTO packFilter = new PaquetesMKDTO();
        packFilter.setIndMostrar(Constantes.ACTIVE);
        packFilter.setVigenteSoloEntreFecha(true);
        if (principalPackage.isPresent()) {
            packFilter.setFilterRelPackage(principalPackage.get().getPackageId());
        } else {
            packFilter.setFilterRelPackage(0l);
        }
        packFilter.setFilterProducts(Arrays.asList(Constantes.PRODUCTO_ATENEA_MOVIL, Constantes.PRODUCTO_ATENEA_MOVIL_COMPARTIDO));

        packagesList = new ArrayList<>();
        List<PaquetesMKDTO> entityList = paquetesMKBusiness.find(packFilter);

        boolean hasOriginalPackage = false;
        if (entityList != null && !entityList.isEmpty()) {
            for (PaquetesMKDTO item : entityList) {
                if (!principalPackage.isPresent()
                        || principalPackage.get().getRelPackagesId() != null && principalPackage.get().getRelPackagesId().contains(item.getId())) {
                    packagesList.add(item);
                }
                if (!hasOriginalPackage) {
                    hasOriginalPackage = item.getId().equals(packageOrigin.getId());
                }
            }
        }

        if (!hasOriginalPackage) {
            packagesList.add(packageOrigin);
        }
    }

    private void loadLine() throws RuleException, BusinessException {

        Optional<AteneaServiceFactory> service = createAteneaFactory
                .getInstance(abonadosCCBusiness.obtenerDominio(new AbonadosCCDTO(subscriber.getId())));

        line = new LineComponent(clienteFacturasCCBusiness, serviciosAteneaPRBusiness, service.get(), paqueteServicioMKBusiness,
                tipoIdentificadorCCBusiness, paisGEBusiness, packagesList, comercialMKBusiness.findAll(null), subscriber);

        if (!instalado) {
            getLineChilds(subscriber);
        }
    }

    private List<AbonadoPaqueteRelacionados> availableSubscriberPrincipaLine() throws RuleException, BusinessException {
        AbonadosCCDTO filterSubscriberPrincipalLine = new AbonadosCCDTO(subscriber.getId());
        filterSubscriberPrincipalLine.setCliente(new ClienteCCDTO(subscriber.getCliente().getId()));
        return abonadosCCBusiness.abonadosConPaquetesRelacinados(filterSubscriberPrincipalLine);
    }

    private void getLineChilds(AbonadosCCDTO subscriber) throws BusinessException, RuleException {
        childs = abonadosCCBusiness.getChilds(new AbonadosCCDTO(subscriber.getId()));
        if (childs != null && !childs.isEmpty()) {
            if (linesAdditionals == null)
                linesAdditionals = new ArrayList<>();
            Optional<AteneaServiceFactory> service = createAteneaFactory
                    .getInstance(abonadosCCBusiness.obtenerDominio(new AbonadosCCDTO(subscriber.getId())));

            AbonadoAtributoCCDTO orderId = getOrder(subscriber);
            AbonadoAtributoCCDTO childOrderId = null;

            for (AbonadosCCDTO child : childs) {
                child = abonadosCCBusiness.findById(new AbonadosCCDTO(child.getId()));
                getAtributes(child);
                // packageOrigin = paquetesMKBusiness.findById(new PaquetesMKDTO(child.getPaquete().getId()));
                // if (father == null) {
                // father = getFatherRelPackages(child);
                // }
                // loadPackages(Optional.of(father));
                childOrderId = getOrder(child);
                if (childOrderId != null && !StringUtils.isBlank(childOrderId.getValue()) && childOrderId.getValue().equals(orderId.getValue())) {
                    LineComponent line = new LineComponent(clienteFacturasCCBusiness, serviciosAteneaPRBusiness, service.get(),
                            paqueteServicioMKBusiness, tipoIdentificadorCCBusiness, paisGEBusiness, packagesList, comercialMKBusiness.findAll(null),
                            child);
                    line.setShareLine(true);
                    linesAdditionals.add(line);
                }
            }
        }
    }

    // end init //

    public String save() {

        String outcome = null;

        try {

            if (validateLines()) {

                UpdateLine updatePackageAtenea = null;
                if (subscriber.getFecInstalacion() != null) {

                    configureSubscriberFather();

                    updatePackageAtenea = ateneaSubmit();

                    configureSubscriberPack();

                    Date lastFrom = subscriber.getFecDesde();
                    if (subscriber.getFecInstalacion().after(subscriber.getFecDesde())) {
                        lastFrom = subscriber.getFecInstalacion();
                    }

                    if (!lastFrom.equals(UtilsEnum.instance.limpiarFecha(new Date()))) {
                        subscriber.setHistorico(true);
                    }

                    subscriber.setFechaOperacion(UtilsEnum.instance.limpiarFecha(new Date()));

                    if (line.getIndCtafacturable() != null) {
                        subscriber.setIndCtafacturable(line.getIndCtafacturable());
                    }

                } else {
                    subscriber.setAtributos(line.buildSubscriber(subscriber.getCliente()).getAtributos());

                    subscriber.setCodComercial(line.getCommercialId());

                    if (line.getIndCtafacturable() != null) {
                        subscriber.setIndCtafacturable(line.getIndCtafacturable());
                    }

                    updateAttributesChilds();
                }

                updateSubscriberAteneaBusiness.update(subscriber, updatePackageAtenea);

                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.TRUE);
                outcome = new StringBuilder(StaticRed.SERVICIOS_CLIENTE).append(StaticRed.JSF_STATIC_REDIRECT)
                        .append(AttributeEnum.COD_CLIENTE.name().toLowerCase()).append("=").append(subscriber.getCliente().getId()).toString();
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException | AteneaDataException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
        return outcome;
    }

    private void updateAttributesChilds() throws BusinessException, RuleException {
        if (linesAdditionals != null && !linesAdditionals.isEmpty()) {
            subscriber.setSubscribersChild(new ArrayList<>());
            if (childs != null && !childs.isEmpty()) {
                for (AbonadosCCDTO child : childs) {
                    for (LineComponent shareLine : linesAdditionals) {
                        if (child.getTxtTerminal().equals(shareLine.getLine().getMsisdn())) {
                            child.setAtributos(shareLine.buildSubscriber(child.getCliente()).getAtributos());
                            subscriber.getSubscribersChild().add(child);
                        }
                    }
                }
            }
        }
    }

    private boolean validateLine() throws BusinessException {
        FacesContext context = FacesContext.getCurrentInstance();
        if (subscriber.getFecInstalacion() != null) {
            return checkNoChangePackageWhenChilds(context);
        }
        return line.isValid() && checkNoChangePackageWhenChilds(context) && checkNoChangePackageWhenSubscriberNotInstall(context);
    }

    private boolean validateLines() throws BusinessException {

        if (validateLine()) {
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

    private boolean checkNoChangePackageWhenChilds(FacesContext context) throws BusinessException {

        if (!line.getOfferId().equals(subscriber.getPaquete().getId())) {

            List<AbonadosCCDTO> childs = abonadosCCBusiness.getChilds(new AbonadosCCDTO(subscriber.getId()));

            if (childs != null && !childs.isEmpty()) {
                StringBuilder sbuild = new StringBuilder();
                for (AbonadosCCDTO abonado : childs) {
                    sbuild.append(" ,").append(abonado.getTxtTerminal());
                }
                context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "",
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ATENEA_VALIDA_NOT_CHANGE_LINKED, sbuild.substring(2))));
                return false;
            }
        }
        return true;
    }

    private boolean checkNoChangePackageWhenSubscriberNotInstall(FacesContext context) {
        if (subscriber.getFecInstalacion() == null && !subscriber.getPaquete().getId().equals(line.getOfferId())) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "",
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ATENEA_VALIDA_NOT_CHANGE_NOTINSTALL)));
            return false;
        }
        return true;

    }

    private void configureSubscriberFather() {
        if (unlink) {
            subscriber.setCodAbonadoPadre(null);
        } else {
            if (fatherId != null)
                subscriber.setCodAbonadoPadre(fatherId);
            else if (father != null)
                subscriber.setCodAbonadoPadre(father.getCodAbonado());
        }
    }

    private UpdateLine ateneaSubmit() throws RuleException, BusinessException, AteneaDataException {

        UpdateLine updatePackageAtenea = new UpdateLine();
        updatePackageAtenea.setMsisdn(subscriber.getTxtTerminal());

        Optional<Long> ateneaProduct = line.getAteneaProduct();

        if (!ateneaProduct.isPresent()) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ATENEA_VALIDA_PRODUCT_NO_CONFIG));
        }
        updatePackageAtenea.setNewOffer(String.valueOf(ateneaProduct.get()));

        if (!unlink) {
            if (fatherId != null) {
                for (AbonadoPaqueteRelacionados line : availablesPrincipalLines) {
                    if (line.getCodAbonado().equals(fatherId)) {
                        if (UtilsEnum.instance.esNumero(line.getTxtTerminal()) && line.getProductId() != null
                                && line.getProductId().longValue() == Constantes.PRODUCTO_ATENEA_MOVIL_COMPARTIDO) {
                            updatePackageAtenea.setProvider(line.getTxtTerminal());
                        }
                        break;
                    }
                }
            } else if (father != null && father.getCodAbonado().equals(subscriber.getCodAbonadoPadre())
                    && UtilsEnum.instance.esNumero(father.getTxtTerminal()) && father.getProductId() != null
                    && father.getProductId() == Constantes.PRODUCTO_ATENEA_MOVIL_COMPARTIDO) {
                updatePackageAtenea.setProvider(father.getTxtTerminal());
            }
        }

        addBonus(updatePackageAtenea);

        return updatePackageAtenea;
    }

    private void addBonus(UpdateLine updatePackageAtenea) throws BusinessException {

        updatePackageAtenea.setBonus(new ArrayList<>());
        if (line.getSelectedAteneaOptionalServices() != null && line.getSelectedAteneaOptionalServices().length > 0) {
            Map<Long, ServiciosAteneaPRDTO> mapService = serviciosAteneaPRBusiness.mapServicicesByPackage(line.getOfferId());

            for (Long optionalService : line.getSelectedAteneaOptionalServices()) {
                if (mapService.containsKey(optionalService))
                    updatePackageAtenea.getBonus().add(Integer.parseInt(mapService.get(optionalService).getCodAtenea()));
            }
        }
    }

    private void configureSubscriberPack() throws RuleException, BusinessException {

        subscriber.getPaquete().setId(line.getOfferId());

        Map<Long, AbonadoServicioCCDTO> actualService = new TreeMap<>();
        List<AbonadoServicioCCDTO> entityAbonadoService = abonadoServicioCCBusiness
                .obtenerServiciosVigentesAbonados(new AbonadoServicioCCDTO(new AbonadosCCDTO(subscriber.getId())));
        if (entityAbonadoService != null && !entityAbonadoService.isEmpty()) {
            // casos activos dado que la pantalla es sólo un check, fec = null
            for (AbonadoServicioCCDTO abs : entityAbonadoService) {
                if (abs.getFecHasta() == null) {
                    actualService.put(abs.getServicio().getId(), abs);
                }
            }
        }

        List<Long> selectedOptinalServices = new ArrayList<>();

        if (line.getSelectedOptionalServices() != null) {
            Collections.addAll(selectedOptinalServices, line.getSelectedOptionalServices());
        }

        if (line.getSelectedAteneaOptionalServices() != null) {
            Collections.addAll(selectedOptinalServices, line.getSelectedAteneaOptionalServices());
        }

        Map<Long, PaqueteServicioMKDTO> servicesAvailables = new TreeMap<>();
        List<PaqueteServicioMKDTO> servicesAvailable = paqueteServicioMKBusiness.find(new PaqueteServicioMKDTO(new PaquetesMKDTO(line.getOfferId())));
        if (servicesAvailable != null && !servicesAvailable.isEmpty()) {
            for (PaqueteServicioMKDTO packService : servicesAvailable) {
                servicesAvailables.put(packService.getServicio().getId(), packService);
                if (packService.isDefaultSelected() && !selectedOptinalServices.contains(packService.getServicio().getId())) {
                    selectedOptinalServices.add(packService.getServicio().getId());
                }
            }
        }

        List<AbonadoServicioCCDTO> newConfiguredServices = new ArrayList<>();
        for (Long codServicio : selectedOptinalServices) {
            if (actualService.containsKey(codServicio)) {
                if (servicesAvailables.containsKey(codServicio)) {
                    AbonadoServicioCCDTO oldService = actualService.get(codServicio);
                    AbonadoServicioCCDTO newService = createOptionalService(new AbonadosCCDTO(subscriber.getId()),
                            servicesAvailables.get(codServicio));
                    if (UtilsEnum.instance.equalsObject(oldService.getImpPrecio(), newService.getImpPrecio())) {
                        newConfiguredServices.add(oldService);
                    } else {
                        oldService.setFecOperacion(UtilsEnum.instance.limpiarFecha(new Date()));
                        oldService.setIndFacturable(newService.getIndFacturable());
                        oldService.setNumCiclosFact(newService.getNumCiclosFact());
                        oldService.setNumCiclosAplicar(newService.getNumCiclosAplicar());
                        oldService.setImpPrecio(newService.getImpPrecio());
                        newConfiguredServices.add(oldService);
                    }
                    actualService.remove(codServicio);
                }
            } else {
                newConfiguredServices.add(createOptionalService(new AbonadosCCDTO(subscriber.getId()), servicesAvailables.get(codServicio)));
            }
        }
        subscriber.setServicios(newConfiguredServices);

        if (!actualService.isEmpty()) { // baja de servicios
            for (AbonadoServicioCCDTO servicioBaja : actualService.values()) {
                servicioBaja.setFecHasta(UtilsEnum.instance.limpiarFecha(new Date()));
                servicioBaja.setFinalizar(true);
                subscriber.getServicios().add(servicioBaja);
            }
        }

        subscriber.setCodComercial(line.getCommercialId());
    }

    private AbonadoServicioCCDTO createOptionalService(AbonadosCCDTO abonado, PaqueteServicioMKDTO service) {
        AbonadoServicioCCDTO abonadoServicio = new AbonadoServicioCCDTO();
        abonadoServicio.setAbonado(abonado);
        abonadoServicio.setServicio(service.getServicio());
        abonadoServicio.setFecHasta(null);
        abonadoServicio.setFecDesde(UtilsEnum.instance.limpiarFecha(new Date()));
        abonadoServicio.setIndFacturable(service.getIndFacturable());
        abonadoServicio.setNumCiclosFact(service.getNumCiclosFact());
        abonadoServicio.setNumCiclosAplicar(service.getNumCiclosAplicar());
        abonadoServicio.setImpPrecio(service.getImpPrecio());
        return abonadoServicio;
    }

    public String cancel() {
        return new StringBuilder(StaticRed.SERVICIOS_CLIENTE).append(StaticRed.JSF_STATIC_REDIRECT)
                .append(AttributeEnum.COD_CLIENTE.name().toLowerCase()).append("=").append(subscriber.getCliente().getId()).toString();
    }

    public void unlinkSubscriber() {
        try {
            loadPackages(Optional.empty());
            line.refreshPackageList(packagesList);
            List<AbonadoPaqueteRelacionados> allAvailable = availableSubscriberPrincipaLine();

            availablesPrincipalLines = new ArrayList<>();

            for (AbonadoPaqueteRelacionados item : allAvailable) {
                if (!UtilsEnum.instance.esTelefonoMovil(item.getTxtTerminal())) {
                    availablesPrincipalLines.add(item);
                }
            }

            unlink = true;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void onSelectFatherPackage() {
        AbonadoPaqueteRelacionados selectedSubscriber = null;
        if (fatherId != null && availablesPrincipalLines != null) {
            for (AbonadoPaqueteRelacionados subscriber : availablesPrincipalLines) {
                if (subscriber.getCodAbonado().equals(fatherId)) {
                    selectedSubscriber = subscriber;
                    break;
                }
            }
        }

        try {
            if (selectedSubscriber != null)
                loadPackages(Optional.of(selectedSubscriber));
            else
                loadPackages(Optional.empty());
            line.refreshPackageList(packagesList);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public boolean isActiveUnlik() {
        return subscriber.getFecBaja() == null && subscriber.getFecInstalacion() != null;
    }

    public boolean isChild() {
        return subscriber.getCodAbonadoPadre() != null && !instalado && father.getProductId() != Constantes.PRODUCTO_ATENEA_MOVIL_COMPARTIDO;
    }

    private boolean isSharePackage(Long packageId) throws BusinessException, RuleException {
        if (packageId != null) {
            PaquetesMKDTO pack = paquetesMKBusiness.findById(new PaquetesMKDTO(packageId));
            return pack.getProducto() != null && pack.getProducto().getId() != null
                    && pack.getProducto().getId().equals(Constantes.PRODUCTO_ATENEA_MOVIL_COMPARTIDO);
        }

        return false;
    }

    private AbonadoAtributoCCDTO getOrder(AbonadosCCDTO subscriber) throws BusinessException, RuleException {
        return abonadoAtributoCCBusiness
                .findById(new AbonadoAtributoCCDTO(new AbonadosCCDTO(subscriber.getId()), new AtributosDTO(Constantes.ATRIBUTO_MOVIL_ORDEN_ID)));
    }

    // getter && setter

    public LineComponent getLine() {
        return line;
    }

    public List<LineComponent> getLinesAdditionals() {
        return linesAdditionals;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public void setAbonadoAtributoCCBusiness(IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness) {
        this.abonadoAtributoCCBusiness = abonadoAtributoCCBusiness;
    }

    public void setPaisGEBusiness(IPaisGEBusiness paisGEBusiness) {
        this.paisGEBusiness = paisGEBusiness;
    }

    public void setTipoIdentificadorCCBusiness(ITipoIdentificadorCCBusiness tipoIdentificadorCCBusiness) {
        this.tipoIdentificadorCCBusiness = tipoIdentificadorCCBusiness;
    }

    public void setPaquetesMKBusiness(IPaquetesMKBusiness paquetesMKBusiness) {
        this.paquetesMKBusiness = paquetesMKBusiness;
    }

    public void setPaqueteServicioMKBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
    }

    public AbonadosCCDTO getSubscriber() {
        return subscriber;
    }

    public AbonadoPaqueteRelacionados getFather() {
        return father;
    }

    public void setAbonadoServicioCCBusiness(IAbonadoServicioCCBusiness abonadoServicioCCBusiness) {
        this.abonadoServicioCCBusiness = abonadoServicioCCBusiness;
    }

    public boolean isUnlink() {
        return unlink;
    }

    public List<AbonadoPaqueteRelacionados> getAvailablesPrincipalLines() {
        return availablesPrincipalLines;
    }

    public Long getFatherId() {
        return fatherId;
    }

    public void setFatherId(Long fatherId) {
        this.fatherId = fatherId;
    }

    public void setComercialMKBusiness(IComercialMKBusiness comercialMKBusiness) {
        this.comercialMKBusiness = comercialMKBusiness;
    }

    public void setServiciosAteneaPRBusiness(IServiciosAteneaPRBusiness serviciosAteneaPRBusiness) {
        this.serviciosAteneaPRBusiness = serviciosAteneaPRBusiness;
    }

    public Date getDismissDate() {
        return dismissDate;
    }

    public void setUpdateSubscriberAteneaBusiness(UpdateSubscriberAteneaBusiness updateSubscriberAteneaBusiness) {
        this.updateSubscriberAteneaBusiness = updateSubscriberAteneaBusiness;
    }

    public void setCreateAteneaFactory(CreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
    }

    public IClienteFacturasCCBusiness getClienteFacturasCCBusiness() {
        return clienteFacturasCCBusiness;
    }

    public void setClienteFacturasCCBusiness(IClienteFacturasCCBusiness clienteFacturasCCBusiness) {
        this.clienteFacturasCCBusiness = clienteFacturasCCBusiness;
    }

}
