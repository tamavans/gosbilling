package es.gossan.gosbilling.abonado.cc.bean;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoServicioCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoServicioCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosSClientesDTO;
import es.gossan.gosbilling.integration.alea.golix.business.IGolixBusiness;
import es.gossan.gosbilling.provision.pr.bean.ProvisionEnum;
import es.gossan.gosbilling.provision.pr.business.IServicioGolixPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.ServicioGolixPRDTO;
import es.gossan.it.golix.client.model.Cliente;
import es.gossan.it.golix.client.model.DeviceConfiguration;
import es.gossan.it.golix.client.model.LineDTO;
import es.gossan.it.golix.client.model.ProductPackageTemplateDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public final class VerabonadoMenuGolixBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -8868950529257737717L;
    private static Logger logger = Logger.getLogger(VerabonadoMenuGolixBean.class);

    private static final String TECHNOLOGY_VOIP = "VOIP";

    private IGolixBusiness golixBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IServicioGolixPRBusiness servicioGolixPRBusiness;
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;

    private VerabonadoMenuGolixBean() {

    }

    @Override
    public void init() {
        // TODO Auto-generated method stub

    }

    private AbonadosSClientesDTO getAbonadoServicioFromContext(FacesContext context) {
        return context.getApplication().evaluateExpressionGet(context, "#{cc.attrs.bean}", AbonadosSClientesDTO.class);
    }

    @SuppressWarnings("unchecked")
    private List<AbonadosSClientesDTO> getListAbonadoServicioFromContext(FacesContext context) {
        return context.getApplication().evaluateExpressionGet(context, "#{cc.attrs.servicios}", List.class);
    }

    public void confirmarReserva() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            AbonadosSClientesDTO abonadoServicio = getAbonadoServicioFromContext(context);

            Cliente cliente = golixBusiness.buscarCliente(golixBusiness.generarIdExterno(abonadoServicio));

            DeviceConfiguration deviceConfiguration = new DeviceConfiguration();
            ServicioGolixPRDTO servicioGolix = null;
            List<AbonadosCCDTO> listAbonadosChilds = null;

            Map<Long, ServicioGolixPRDTO> serviciosDisponibles = mapServicioGolix();

            List<AbonadoServicioCCDTO> listAbonadoServicios = serviciosVigentesObligatoriosYOpcionales(abonadoServicio.getId());

            for (AbonadoServicioCCDTO servicioContratadoLoop : listAbonadoServicios) {
                if (serviciosDisponibles.containsKey(servicioContratadoLoop.getServicio().getId())) {
                    servicioGolix = serviciosDisponibles.get(servicioContratadoLoop.getServicio().getId());
                }
            }

            if (servicioGolix == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                        "Servicio Golix no encontrado para el abonado " + abonadoServicio.getId());
            }

            if (servicioGolix.getbVoip()) {
                listAbonadosChilds = abonadosCCBusiness.getChilds(abonadoServicio);

                if (listAbonadosChilds.isEmpty()) {
                    throw new RuleException(UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGES_PROVISION_GOLIX_MENU_CONFIRMAR_RESERVA_VALIDACION_FALTA_ABONADOS_TELEFONIA));
                } else {
                    deviceConfiguration.setVoip(true);

                    deviceConfiguration.setLinesVoip(new ArrayList<>());

                    Boolean conProxy = null;
                    LineDTO linea;

                    for (AbonadosCCDTO abonadoLoop : listAbonadosChilds) {

                        if (abonadoLoop.getFecBaja() == null //
                                && abonadoLoop.getCodProvision() != null //
                                && abonadoLoop.getCodProvision() == ProvisionEnum.GOLIX_VOIP.getValue()) {

                            // La búsqueda de abonados hijos no devuevle la información relacionada con golix
                            abonadoLoop = abonadosCCBusiness.findById(abonadoLoop);

                            if (conProxy == null) {
                                conProxy = abonadoLoop.getAbonadoGolixVoip().getExternalSipProxyId() != null;
                            } else {
                                if (conProxy != (abonadoLoop.getAbonadoGolixVoip().getExternalSipProxyId() != null)) {
                                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(
                                            FinalKeyPropertiesEnum.MESSAGES_PROVISION_GOLIX_MENU_CONFIRMAR_RESERVA_VALIDACION_NO_MISMA_CONFIGURACION_PROXI_ABONADOS_TELEFONIA));
                                }
                            }

                            if (!UtilsEnum.instance.esTelefonoFijo(abonadoLoop.getTxtTerminal()))
                                throw new RuleException(UtilsMessagesEnum.instance.getMessage(
                                        FinalKeyPropertiesEnum.MESSAGES_PROVISION_GOLIX_MENU_CONFIRMAR_RESERVA_VALIDACION_IDENTIFICADOR_ABONADO_NO_NUMERO_TELEFONO,
                                        abonadoLoop.getTxtTerminal()));

                            linea = new LineDTO();
                            linea.setCli(abonadoLoop.getTxtTerminal());
                            linea.setDialContext(abonadoLoop.getAbonadoGolixVoip().getDialContext());
                            linea.setMailboxActive(abonadoLoop.getAbonadoGolixVoip().isBmailboxActive());
                            linea.setMailboxPassword(abonadoLoop.getAbonadoGolixVoip().getMailboxPassword());
                            linea.setExternalSipProxyId(abonadoLoop.getAbonadoGolixVoip().getExternalSipProxyId());
                            linea.setSipDomain(abonadoLoop.getAbonadoGolixVoip().getSipDomain());
                            linea.setSipPassword(abonadoLoop.getAbonadoGolixVoip().getSipPassword());
                            linea.setSipUsername(abonadoLoop.getAbonadoGolixVoip().getSipUsername());
                            linea.setRtpInterface(abonadoLoop.getAbonadoGolixVoip().getRtpInterface());

                            deviceConfiguration.getLinesVoip().add(linea);
                        }
                    }

                    if (deviceConfiguration.getLinesVoip().isEmpty()) {
                        throw new RuleException(UtilsMessagesEnum.instance.getMessage(
                                FinalKeyPropertiesEnum.MESSAGES_PROVISION_GOLIX_MENU_CONFIRMAR_RESERVA_VALIDACION_FALTA_ABONADOS_TELEFONIA));
                    }

                    List<ProductPackageTemplateDTO> listPlantillasVoip = plantillasVoip(conProxy);
                    ProductPackageTemplateDTO plantillaVoip = null;

                    for (ProductPackageTemplateDTO plantillaVoipLoop : listPlantillasVoip) {
                        if (plantillaVoipLoop.getNumberOfLines().equals(deviceConfiguration.getLinesVoip().size())) {
                            plantillaVoip = plantillaVoipLoop;
                            break;
                        }
                    }

                    if (plantillaVoip == null) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                                "No se ha encontrado la plantilla Voip para el abonado " + abonadoServicio.getId());
                    }

                    deviceConfiguration.setVoipTemplate(plantillaVoip.getId());
                }
            }

            deviceConfiguration.setCliente(cliente);

            golixBusiness.confirmarReserva(deviceConfiguration);

            configFechaInstalacionAbonadoServicio(abonadoServicio);

            if (deviceConfiguration.getLinesVoip() != null && !deviceConfiguration.getLinesVoip().isEmpty()) {
                configFechaInstalacionHijosAbonadoServicio(listAbonadosChilds);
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

    private void configFechaInstalacionAbonadoServicio(AbonadosSClientesDTO abonadoServicio) throws BusinessException, RuleException {
        if (abonadoServicio.getFecInstalacion() == null) {
            AbonadosCCDTO abonado = abonadosCCBusiness.findById(abonadoServicio);
            abonado.setFecInstalacion(UtilsEnum.instance.limpiarFecha(new Date()));
            abonado = abonadosCCBusiness.modify(abonado);
            abonadoServicio.setFecInstalacion(abonado.getFecInstalacion());
        }
    }

    private void configFechaInstalacionHijosAbonadoServicio(List<AbonadosCCDTO> listAbonadoHijo) throws BusinessException, RuleException {
        FacesContext context = FacesContext.getCurrentInstance();
        List<AbonadosSClientesDTO> listAbonadoServicio = getListAbonadoServicioFromContext(context);

        for (AbonadosCCDTO abonadoChildLoop : listAbonadoHijo) {

            if (abonadoChildLoop.getFecInstalacion() == null //
                    && abonadoChildLoop.getCodProvision() != null //
                    && abonadoChildLoop.getCodProvision() == ProvisionEnum.GOLIX_VOIP.getValue()) {

                for (AbonadosSClientesDTO abonadoServicioLoop : listAbonadoServicio) {
                    if (abonadoServicioLoop.getId().equals(abonadoChildLoop.getId())) {
                        configFechaInstalacionAbonadoServicio(abonadoServicioLoop);
                        break;
                    }
                }
            }
        }

    }

    public void cancelarReserva() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            AbonadosSClientesDTO abonadosSCliente = getAbonadoServicioFromContext(context);

            Cliente cliente = golixBusiness.buscarCliente(golixBusiness.generarIdExterno(abonadosSCliente));

            golixBusiness.cancelarReserva(cliente.getId());

            abonadosSCliente.getAbonadoGolix().setBprovide(false);
            abonadosCCBusiness.modify(abonadosSCliente);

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

    private List<ProductPackageTemplateDTO> plantillasVoip(boolean proxy) throws BusinessException {
        List<ProductPackageTemplateDTO> listPlantillas = golixBusiness.felixProductPackageTemplate();
        List<ProductPackageTemplateDTO> listPlantillasVoip = new ArrayList<>();

        for (ProductPackageTemplateDTO plantillaLoop : listPlantillas) {
            if (StringUtils.equalsIgnoreCase(TECHNOLOGY_VOIP, plantillaLoop.getTechnology())) {
                if (proxy & plantillaLoop.getService().toLowerCase().contains("proxy")) {
                    listPlantillasVoip.add(plantillaLoop);
                } else if (!proxy & !plantillaLoop.getService().toLowerCase().contains("proxy")) {
                    listPlantillasVoip.add(plantillaLoop);
                }
            }
        }

        return listPlantillasVoip;
    }

    private Map<Long, ServicioGolixPRDTO> mapServicioGolix() throws BusinessException, RuleException {
        Map<Long, ServicioGolixPRDTO> map = new HashMap<>();
        List<ServicioGolixPRDTO> listServicioGolix = servicioGolixPRBusiness.findAll(null);
        if (listServicioGolix != null && !listServicioGolix.isEmpty()) {
            for (ServicioGolixPRDTO servicioGolixLoop : listServicioGolix) {
                map.put(servicioGolixLoop.getServicio().getId(), servicioGolixLoop);
            }
        }
        return map;
    }

    private List<AbonadoServicioCCDTO> serviciosVigentesObligatoriosYOpcionales(long codAbonado) throws BusinessException, RuleException {
        List<AbonadoServicioCCDTO> list = new ArrayList<>();

        List<AbonadoServicioCCDTO> servicioObligatorios = abonadoServicioCCBusiness
                .findRequiredServices(new AbonadoServicioCCDTO(new AbonadosCCDTO(codAbonado)));
        if (servicioObligatorios != null && !servicioObligatorios.isEmpty()) {
            list.addAll(servicioObligatorios);
        }

        List<AbonadoServicioCCDTO> servicioOpcionales = abonadoServicioCCBusiness
                .obtenerServiciosVigentesAbonados(new AbonadoServicioCCDTO(new AbonadosCCDTO(codAbonado)));
        if (servicioOpcionales != null && !servicioOpcionales.isEmpty()) {
            list.addAll(servicioOpcionales);
        }

        return list;
    }

    public void setGolixBusiness(IGolixBusiness golixBusiness) {
        this.golixBusiness = golixBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public void setServicioGolixPRBusiness(IServicioGolixPRBusiness servicioGolixPRBusiness) {
        this.servicioGolixPRBusiness = servicioGolixPRBusiness;
    }

    public void setAbonadoServicioCCBusiness(IAbonadoServicioCCBusiness abonadoServicioCCBusiness) {
        this.abonadoServicioCCBusiness = abonadoServicioCCBusiness;
    }
}
