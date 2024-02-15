package es.gossan.gosbilling.provision.pr.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IServiciosMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.integracion.masmovil.IMasmovilExternalClientBusiness;
import es.gossan.gosbilling.provision.pr.bean.dto.PantallaServicioMasmovilExternalClientPRDTO;
import es.gossan.gosbilling.provision.pr.business.IServicioMasmovilExternalClientPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.ServicioMasmovilExternalClientPRDTO;
import es.gossan.gosbilling.provision.pr.dto.ServicioMasmovilExternalClientPackageTypeEnum;
import es.gossan.it.masmovil.externalclient.client.model.ItemPackage;

public class ServiciosMasmovilExternalClientBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -9043827629168040186L;

    private static final Logger logger = Logger.getLogger(ServiciosMasmovilExternalClientBean.class);

    private IPaquetesMKBusiness paquetesMKBusiness;
    private IServiciosMKBusiness serviciosMKBusiness;
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    private IServicioMasmovilExternalClientPRBusiness servicioMasmovilExternalClientPRBusiness;
    private IMasmovilExternalClientBusiness masMovilExternalClientBusiness;

    private List<PantallaServicioMasmovilExternalClientPRDTO> listPantallaServicioMasmovilExternalClient = null;
    private PantallaServicioMasmovilExternalClientPRDTO pantallaServicioMasmovilExternalClientSelected = null;

    private List<PaquetesMKDTO> listPaquete = null;
    private List<ServiciosMKDTO> listServicio = null;
    private List<ItemPackage> listPackage = null;
    private List<SelectItem> listPackageType = null;

    private Long codPaqueteSelected;
    private Long codServicioSelected;
    private String packageIdSelected;
    private Integer packageTypeSelected;

    private Map<Long, String> mapperTxtPaquete = null;
    private Map<Long, String> mapperTxtServicio = null;
    private Map<String, String> mapperTxtPackage = null;

    @Override
    public void init() {
        try {
            listPaquete = paquetesMKBusiness.findAll(null);

            cargarMapperTxtPaquete();

            cargarMapperTxtServicio();

            listPackage = masMovilExternalClientBusiness.searchPackages();

            cargarMappersTxtPackage();

            cargarListPantallaPantallaServicioMasmovilExternalClient();

            cargarPackageType();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private String txtServicio(Long codServicio) {
        if (mapperTxtServicio.containsKey(codServicio)) {
            return mapperTxtServicio.get(codServicio);
        } else {
            return String.valueOf(codServicio);
        }
    }

    private String txtPaquete(Long codPaquete) {
        if (mapperTxtPaquete.containsKey(codPaquete)) {
            return mapperTxtPaquete.get(codPaquete);
        } else {
            return String.valueOf(codPaquete);
        }
    }

    private String txtPackage(String packageId) {
        if (mapperTxtPackage.containsKey(packageId)) {
            return mapperTxtPackage.get(packageId);
        } else {
            return packageId;
        }
    }

    private void cargarListPantallaPantallaServicioMasmovilExternalClient() throws BusinessException, RuleException {
        List<ServicioMasmovilExternalClientPRDTO> listServicioMasmovilExternalClient = servicioMasmovilExternalClientPRBusiness.findAll(null);
        Long id = 0l;
        listPantallaServicioMasmovilExternalClient = new ArrayList<>();
        for (ServicioMasmovilExternalClientPRDTO servicioMasmovilExternalClient : listServicioMasmovilExternalClient) {
            listPantallaServicioMasmovilExternalClient.add(new PantallaServicioMasmovilExternalClientPRDTO( //
                    servicioMasmovilExternalClient.getCodPaquete(), //
                    servicioMasmovilExternalClient.getCodServicio(), //
                    servicioMasmovilExternalClient.getPackageId(), //
                    txtPaquete(servicioMasmovilExternalClient.getCodPaquete()), //
                    txtServicio(servicioMasmovilExternalClient.getCodServicio()), //
                    txtPackage(servicioMasmovilExternalClient.getPackageId()), //
                    servicioMasmovilExternalClient.getPackageType(), //
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_CLIENTE_EXTERNO_PACKAGE_TYPE_VALUE
                            + String.valueOf(servicioMasmovilExternalClient.getPackageType().value())),
                    id++));
        }

        Collections.sort(listPantallaServicioMasmovilExternalClient, new Comparator<PantallaServicioMasmovilExternalClientPRDTO>() {

            @Override
            public int compare(PantallaServicioMasmovilExternalClientPRDTO o1, PantallaServicioMasmovilExternalClientPRDTO o2) {

                // Primero comparo por txtPaquete
                if (o1.getTxtPaquete() == null) {
                    return -1;
                }

                if (o2.getTxtPaquete() == null) {
                    return 1;
                }

                int compare = o1.getTxtPaquete().compareTo(o2.getTxtPaquete());

                if (compare == 0) {
                    // Si los paquetes son iguales comparo por txtServicio
                    if (o1.getTxtServicio() == null) {
                        return -1;
                    }

                    if (o2.getTxtServicio() == null) {
                        return 1;
                    }

                    compare = o1.getTxtServicio().compareTo(o2.getTxtServicio());

                    if (compare == 0) {
                        // Si los servicios son iguales comparo por txtPackage
                        if (o1.getTxtPackage() == null) {
                            return -1;
                        }

                        if (o2.getTxtPackage() == null) {
                            return 1;
                        }

                        return o1.getTxtPackage().compareTo(o2.getTxtPackage());
                    }
                }

                return compare;
            }
        });
    }

    private void cargarMapperTxtPaquete() {
        mapperTxtPaquete = new HashMap<>();

        if (listPaquete != null && !listPaquete.isEmpty()) {
            for (PaquetesMKDTO paquete : listPaquete) {
                mapperTxtPaquete.put(paquete.getId(), paquete.getName());
            }
        }
    }

    private void cargarMapperTxtServicio() throws BusinessException, RuleException {
        mapperTxtServicio = new HashMap<>();

        List<ServiciosMKDTO> listServicioLocal = serviciosMKBusiness.findAll(null);

        if (listServicioLocal != null && !listServicioLocal.isEmpty()) {
            for (ServiciosMKDTO servicio : listServicioLocal) {
                mapperTxtServicio.put(servicio.getId(), servicio.getName());
            }
        }
    }

    public void selectOneMenuPaqueteChangeListener() {
        try {
            listServicio = new ArrayList<>();

            if (codPaqueteSelected != null && codPaqueteSelected > 0) {
                List<PaqueteServicioMKDTO> listPaqueteServicio = paqueteServicioMKBusiness
                        .find(new PaqueteServicioMKDTO(new PaquetesMKDTO(codPaqueteSelected)));

                if (listPaqueteServicio != null && !listPaqueteServicio.isEmpty()) {
                    for (PaqueteServicioMKDTO paqueteServicio : listPaqueteServicio) {
                        listServicio.add(paqueteServicio.getServicio());
                    }
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    private void cargarMappersTxtPackage() {
        mapperTxtPackage = new HashMap<>();

        if (listPackage != null && !listPackage.isEmpty()) {
            for (ItemPackage paquete : listPackage) {
                mapperTxtPackage.put(paquete.getPackageId(), paquete.getName());
            }
        }
    }

    public void guardar() {
        try {
            servicioMasmovilExternalClientPRBusiness.create(new ServicioMasmovilExternalClientPRDTO(codPaqueteSelected, codServicioSelected,
                    packageIdSelected, ServicioMasmovilExternalClientPackageTypeEnum.fromValue(packageTypeSelected)));

            cargarListPantallaPantallaServicioMasmovilExternalClient();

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

    public void eliminar() {
        try {
            servicioMasmovilExternalClientPRBusiness.delete(pantallaServicioMasmovilExternalClientSelected);

            cargarListPantallaPantallaServicioMasmovilExternalClient();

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

    private void cargarPackageType() {
        listPackageType = new ArrayList<>();

        for (ServicioMasmovilExternalClientPackageTypeEnum item : ServicioMasmovilExternalClientPackageTypeEnum.values()) {
            listPackageType.add(new SelectItem(item.value(), UtilsMessagesEnum.instance
                    .getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_CLIENTE_EXTERNO_PACKAGE_TYPE_VALUE + String.valueOf(item.value()))));
        }
    }

    public IPaquetesMKBusiness getPaquetesMKBusiness() {
        return paquetesMKBusiness;
    }

    public void setPaquetesMKBusiness(IPaquetesMKBusiness paquetesMKBusiness) {
        this.paquetesMKBusiness = paquetesMKBusiness;
    }

    public IServiciosMKBusiness getServiciosMKBusiness() {
        return serviciosMKBusiness;
    }

    public void setServiciosMKBusiness(IServiciosMKBusiness serviciosMKBusiness) {
        this.serviciosMKBusiness = serviciosMKBusiness;
    }

    public IPaqueteServicioMKBusiness getPaqueteServicioMKBusiness() {
        return paqueteServicioMKBusiness;
    }

    public void setPaqueteServicioMKBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
    }

    public IServicioMasmovilExternalClientPRBusiness getServicioMasmovilExternalClientPRBusiness() {
        return servicioMasmovilExternalClientPRBusiness;
    }

    public void setServicioMasmovilExternalClientPRBusiness(IServicioMasmovilExternalClientPRBusiness servicioMasmovilExternalClientPRBusiness) {
        this.servicioMasmovilExternalClientPRBusiness = servicioMasmovilExternalClientPRBusiness;
    }

    public IMasmovilExternalClientBusiness getMasMovilExternalClientBusiness() {
        return masMovilExternalClientBusiness;
    }

    public void setMasMovilExternalClientBusiness(IMasmovilExternalClientBusiness masMovilExternalClientBusiness) {
        this.masMovilExternalClientBusiness = masMovilExternalClientBusiness;
    }

    public List<PantallaServicioMasmovilExternalClientPRDTO> getListPantallaServicioMasmovilExternalClient() {
        return listPantallaServicioMasmovilExternalClient;
    }

    public void setListPantallaServicioMasmovilExternalClient(
            List<PantallaServicioMasmovilExternalClientPRDTO> listPantallaServicioMasmovilExternalClient) {
        this.listPantallaServicioMasmovilExternalClient = listPantallaServicioMasmovilExternalClient;
    }

    public PantallaServicioMasmovilExternalClientPRDTO getPantallaServicioMasmovilExternalClientSelected() {
        return pantallaServicioMasmovilExternalClientSelected;
    }

    public void setPantallaServicioMasmovilExternalClientSelected(
            PantallaServicioMasmovilExternalClientPRDTO pantallaServicioMasmovilExternalClientSelected) {
        this.pantallaServicioMasmovilExternalClientSelected = pantallaServicioMasmovilExternalClientSelected;
    }

    public List<PaquetesMKDTO> getListPaquete() {
        return listPaquete;
    }

    public void setListPaquete(List<PaquetesMKDTO> listPaquete) {
        this.listPaquete = listPaquete;
    }

    public List<ServiciosMKDTO> getListServicio() {
        return listServicio;
    }

    public void setListServicio(List<ServiciosMKDTO> listServicio) {
        this.listServicio = listServicio;
    }

    public List<ItemPackage> getListPackage() {
        return listPackage;
    }

    public void setListPackage(List<ItemPackage> listPackage) {
        this.listPackage = listPackage;
    }

    public Long getCodPaqueteSelected() {
        return codPaqueteSelected;
    }

    public void setCodPaqueteSelected(Long codPaqueteSelected) {
        this.codPaqueteSelected = codPaqueteSelected;
    }

    public Long getCodServicioSelected() {
        return codServicioSelected;
    }

    public void setCodServicioSelected(Long codServicioSelected) {
        this.codServicioSelected = codServicioSelected;
    }

    public String getPackageIdSelected() {
        return packageIdSelected;
    }

    public void setPackageIdSelected(String packageIdSelected) {
        this.packageIdSelected = packageIdSelected;
    }

    public static long getSerialversionuid() {
        return serialVersionUID;
    }

    public List<SelectItem> getListPackageType() {
        return listPackageType;
    }

    public void setListPackageType(List<SelectItem> listPackageType) {
        this.listPackageType = listPackageType;
    }

    public Integer getPackageTypeSelected() {
        return packageTypeSelected;
    }

    public void setPackageTypeSelected(Integer packageTypeSelected) {
        this.packageTypeSelected = packageTypeSelected;
    }
}
