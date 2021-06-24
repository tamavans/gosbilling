package es.gossan.gosbilling.abonado.cc.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.bean.ServiciosClienteSageBean;
import es.gossan.gosbilling.clientes.cc.business.IClienteAtributoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.integracion.krill.business.IRESTKrillBusiness;
import es.gossan.gosbilling.integracion.telefonia.IAireBusiness;
import es.gossan.gosbilling.integration.alea.felix.business.IAleaBusiness;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.provision.pr.bean.ProvisionEnum;
import es.gossan.gosbilling.provision.pr.business.ISistemasProvisionPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.SistemasProvisionPRDTO;
import es.gossan.sage.GSContext;
import es.gossan.sage.GSContextImpl;
import es.gossan.sage.GSException;
import es.gossan.sage.dto.SClienteDTO;
import es.gossan.services.dto.krillws.KrillCustomerDTO;
import es.gossan.services.dto.telefonia.movil.ErrorDTO;

public class ProvisionClienteBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 5511487540585972685L;

    private static final Logger logger = Logger.getLogger(ProvisionClienteBean.class);

    private IParamGSBusiness paramGSBusiness;
    private ISistemasProvisionPRBusiness sistemasProvisionPRBusiness;
    private ServiciosClienteSageBean serviciosClienteSage;
    private IClienteCCBusiness clienteCCBusiness;
    private IAireBusiness aireBusiness;
    private IAleaBusiness aleaBusiness;
    private IRESTKrillBusiness restKrillBusiness;
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;

    private boolean alta = false;
    private ClienteCCDTO clienteDTO = null;
    private String codCliente = null;
    private Long[] selecteds = null;
    private List<SelectItem> list = null;
    private Map<Long, SistemasProvisionPRDTO> map = null;

    public ProvisionClienteBean() {

    }

    @Override
    public void init() {
        try {
            codCliente = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
            alta = "1".equals(JSFUtils.instance.getParameter(AttributeEnum.TIPO.name().toLowerCase()));

            list = new ArrayList<>();

            List<SistemasProvisionPRDTO> elist = sistemasProvisionPRBusiness.find(new SistemasProvisionPRDTO().setIndVisibleAltaObject(1));
            if (elist != null && !elist.isEmpty()) {
                map = new HashMap<>();
                for (SistemasProvisionPRDTO prov : elist) {
                    if (tienePermisos(prov)) {
                        map.put(prov.getId(), prov);
                        if (alta)
                            list.add(new SelectItem(prov.getId(), UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_PROVISION_CLIENTE_ALTA, prov.getName())));
                        else
                            list.add(new SelectItem(prov.getId(), UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_PROVISION_CLIENTE_ACTUALIZAR, prov.getName())));
                    }
                }
            }

            try {
                aleaBusiness.configure(new ClienteCCDTO(Long.parseLong(codCliente)));
            } catch (RuleException | BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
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

    private boolean tienePermisos(SistemasProvisionPRDTO o) {
        switch (ProvisionEnum.inverse(o.getId().intValue())) {
            case AIRENETWORK:
                return GosPermisosEnum.tienePermiso(GosPermisosEnum.AIRENETWORK);
            case CALIX:
                return GosPermisosEnum.tienePermiso(GosPermisosEnum.CALIX);
            case FELIX:
                return GosPermisosEnum.tienePermiso(GosPermisosEnum.ALEA_FELIX);
            case KRILL:
                return GosPermisosEnum.tienePermiso(GosPermisosEnum.KRILL);
            case MASMOVIL:
                return GosPermisosEnum.tienePermiso(GosPermisosEnum.MASMOVIL);
            case SAGE:
                return GosPermisosEnum.tienePermiso(GosPermisosEnum.SAGE);
        }
        return false;
    }

    public String cancelar() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + codCliente;
    }

    public String enviar() {
        String outcome = null;
        int compatible = 0;
        if (selecteds != null) {
            StringBuilder avisoCompatible = new StringBuilder();
            SistemasProvisionPRDTO provision = null;
            for (Long id : selecteds) {
                provision = map.get(id);
                if (provision.getIndAltaCompatible() == null || provision.getIndAltaCompatible().intValue() != 1) {
                    compatible++;
                    avisoCompatible.append(", ").append(provision.getName());
                }
            }
            if (compatible <= 1) {
                if (clienteDTO == null) {
                    try {
                        clienteDTO = clienteCCBusiness.findById(new ClienteCCDTO(Long.parseLong(codCliente)));
                    } catch (Exception e) {
                        logger.error(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getError(e.getMessage())));
                    }
                }
                for (Long id : selecteds) {
                    switch (ProvisionEnum.inverse(id.intValue())) {
                        case FELIX:
                            outcome = redireccionFelix();
                            break;
                        case AIRENETWORK:
                            if (alta) {
                                outcome = StaticRed.ALTA_AIRE + "?faces-redirect=true&amp;cod_cliente=" + codCliente;
                            } else {
                                actualizarAire();
                            }
                            break;
                        case CALIX:
                            outcome = StaticRed.PROVISION_CALIX + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                                    + codCliente;
                            break;
                        case KRILL:
                            if (alta)
                                altaKrill();
                            else
                                actualizarKrill();
                            break;
                        case MASMOVIL:
                            outcome = "";
                            break;
                        case SAGE:
                            if (alta) {
                                altaSage();
                            } else {
                                actualizarSage();
                            }
                            break;
                    }
                }

                if (StringUtils.isBlank(outcome)) {
                    outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                            + codCliente;
                }
            } else {
                // Error no se pueden seleccionar
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_PROVISION_CLIENTE_PROVISION_MULTIPLE,
                                        StringUtils.substring(avisoCompatible.toString(), 2))));

            }
        } else {
            outcome = null;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_PROVISION_PROVISION_MIN)));
        }
        return outcome;
    }

    private void altaSage() {
        try {
            serviciosClienteSage.alta(clienteDTO);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SAGE_CREADO)));
        } catch (GSException e) {
            if (e.getErrores() != null && !e.getErrores().isEmpty()) {
                for (String msg : e.getErrores())
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, msg));
            } else {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_SAGE.getCode())));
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

    private void actualizarSage() {
        try {
            String idSAGE = "";
            String nContratoSAGE = "";
            ParamGSDTO urlService = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INTEGRACION_SAGE_URL_SERVICE);
            ParamGSDTO userKey = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INTEGRACION_SAGE_KEY);
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INTEGRACION_SAGE_SOCIETAT);
            String societat;
            if (param == null || StringUtils.isBlank(param.getValor())) {
                societat = "RFER";
            } else {
                societat = param.getValor();
            }

            GSContext sageContext = new GSContextImpl(urlService.getValor(), userKey.getValor(), societat);
            SClienteDTO sageClient = new SClienteDTO();
            sageClient.setCodCliente(clienteDTO.getId());

            ClienteAtributoCCDTO catributo = new ClienteAtributoCCDTO(clienteDTO, new AtributosDTO(Constantes.ATRIBUTO_SAGE_CODCLIENTE));
            try {
                catributo = clienteAtributoCCBusiness.findById(catributo);
            } catch (RuleException re) {
                catributo = null;
            }
            if (catributo != null && !StringUtils.isBlank(catributo.getName())) {
                idSAGE = catributo.getName();

                try {
                    catributo = new ClienteAtributoCCDTO(clienteDTO, new AtributosDTO(Constantes.ATRIBUTO_SAGE_NCONTRATO));
                    catributo = clienteAtributoCCBusiness.findById(catributo);
                    if (catributo != null && !StringUtils.isBlank(catributo.getName()))
                        nContratoSAGE = catributo.getName();
                } catch (Exception ex) {
                    catributo = null;
                }

                sageClient.setBpcnum(idSAGE);

                try {
                    serviciosClienteSage.load(clienteDTO.getId());
                } catch (GSException e) {
                    if (e.getErrores() != null && !e.getErrores().isEmpty()) {
                        for (String msg : e.getErrores())
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, msg));
                    } else {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                    }
                }

            }

            sageClient = serviciosClienteSage.gossan2sageClient(clienteDTO, idSAGE, nContratoSAGE);
            try {
                sageContext.actualizarCliente(sageClient);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SAGE_ACTUALIZADO)));
            } catch (GSException e) {
                if (e.getErrores() != null && !e.getErrores().isEmpty()) {
                    for (String msg : e.getErrores())
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, msg));
                } else {
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_SAGE.getCode())));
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
    }

    private String redireccionFelix() {
        String outcome = null;
        if (clienteDTO != null && clienteDTO.getId() != null) {

            outcome = null;
            for (int i = 0; i < 3; i++) {
                try {
                    String idFelix = aleaBusiness.existeCliente(clienteDTO);
                    if (StringUtils.isBlank(idFelix)) {
                        outcome = StaticRed.BUSCAR_USUARIO_ALEA_FELIX + "?faces-redirect=true&amp;id=" + String.valueOf(clienteDTO.getId());
                    } else {
                        outcome = StaticRed.PERFIL_USUARIO_ALEA_FELIX + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase()
                                + "=" + String.valueOf(clienteDTO.getId());
                    }
                    break;
                } catch (BusinessException e) {
                    outcome = null;
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ALEA_FELIX_INTEGRATION_ACCESO)));
                    try {
                        Thread.sleep(1000l);
                    } catch (InterruptedException e1) {
                        // TODO Auto-generated catch block
                        e1.printStackTrace();
                    }
                }
            }
        }
        return outcome;
    }

    private void actualizarAire() {
        try {
            ErrorDTO err = aireBusiness.modifyUser(clienteDTO);
            if (err != null && Boolean.TRUE.equals(err.getError())) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, err.getMessage()));
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_TELEFONIA_EDITAR, "AIRENETWORK")));
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    private void altaKrill() {
        es.gossan.services.dto.krillws.CustomerDTO krillCustomer = new es.gossan.services.dto.krillws.CustomerDTO();

        if (clienteDTO.getDirecciones() != null && !clienteDTO.getDirecciones().isEmpty()) {
            DireccionCCDTO dir = null;
            for (DireccionClienteCCDTO d : clienteDTO.getDirecciones()) {
                if (d.getDireccion().getTipoDireccion().getId().equals(TipoDireccionEnum.INSTALACION.getValor())) {
                    dir = d.getDireccion();
                    break;
                }
            }
            if (dir != null) {
                krillCustomer.setAddress(DireccionCCConverter.generarCalle(dir));
                krillCustomer.setCity(dir.getLocalidad().getName());
                krillCustomer.setCountry(dir.getLocalidad().getPaisGEDTO().getName());
                krillCustomer.setPostalcode(dir.getCodPostal());
                krillCustomer.setLongitude(dir.getTxtCoordenadasY());
                krillCustomer.setLatitude(dir.getTxtCoordenadasX());
            }
        }
        krillCustomer.setExternal_id(String.valueOf(clienteDTO.getId()));
        krillCustomer.setName(clienteDTO.getTxtNombre());
        String surname = clienteDTO.getTxtApellido();
        if (!StringUtils.isBlank(clienteDTO.getTxtLastApellido())) {
            if (StringUtils.isBlank(surname)) {
                surname += clienteDTO.getTxtLastApellido();
            } else {
                surname = clienteDTO.getTxtLastApellido();
            }
        }
        krillCustomer.setSurname(surname);
        es.gossan.core.dto.ErrorDTO err = restKrillBusiness.createCustomer(krillCustomer);
        if (Boolean.TRUE.equals(err.getError())) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, err.sumary()));
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        }
    }

    private void actualizarKrill() {
        try {
            KrillCustomerDTO dto = restKrillBusiness.readCustomerFull(codCliente);
            if (clienteDTO.getDirecciones() != null && !clienteDTO.getDirecciones().isEmpty()) {
                DireccionCCDTO dir = null;
                for (DireccionClienteCCDTO d : clienteDTO.getDirecciones()) {
                    if (d.getDireccion().getTipoDireccion().getId().equals(TipoDireccionEnum.INSTALACION.getValor())) {
                        dir = d.getDireccion();
                        break;
                    }
                }
                if (dir != null) {
                    dto.getCustomer().setAddress(DireccionCCConverter.generarCalle(dir));
                    dto.getCustomer().setCity(dir.getLocalidad().getName());
                    dto.getCustomer().setCountry(dir.getLocalidad().getPaisGEDTO().getName());
                    dto.getCustomer().setPostalcode(dir.getCodPostal());

                    dto.getCustomer().setLongitude(dir.getTxtCoordenadasY());
                    dto.getCustomer().setLatitude(dir.getTxtCoordenadasX());
                }
            }
            dto.getCustomer().setName(clienteDTO.getTxtNombre());
            String surname = clienteDTO.getTxtApellido();
            if (!StringUtils.isBlank(clienteDTO.getTxtLastApellido())) {
                if (StringUtils.isBlank(surname)) {
                    surname += clienteDTO.getTxtLastApellido();
                } else {
                    surname = clienteDTO.getTxtLastApellido();
                }
            }
            dto.getCustomer().setSurname(surname);
            try {
                es.gossan.core.dto.ErrorDTO err = restKrillBusiness.updateCustomer(dto.getCustomer());
                if (Boolean.TRUE.equals(err.getError())) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, err.sumary()));
                } else {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public ISistemasProvisionPRBusiness getSistemasProvisionPRBusiness() {
        return sistemasProvisionPRBusiness;
    }

    public void setSistemasProvisionPRBusiness(ISistemasProvisionPRBusiness sistemasProvisionPRBusiness) {
        this.sistemasProvisionPRBusiness = sistemasProvisionPRBusiness;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public ServiciosClienteSageBean getServiciosClienteSage() {
        return serviciosClienteSage;
    }

    public void setServiciosClienteSage(ServiciosClienteSageBean serviciosClienteSage) {
        this.serviciosClienteSage = serviciosClienteSage;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public IAireBusiness getAireBusiness() {
        return aireBusiness;
    }

    public void setAireBusiness(IAireBusiness aireBusiness) {
        this.aireBusiness = aireBusiness;
    }

    public IAleaBusiness getAleaBusiness() {
        return aleaBusiness;
    }

    public void setAleaBusiness(IAleaBusiness aleaBusiness) {
        this.aleaBusiness = aleaBusiness;
    }

    public IRESTKrillBusiness getRestKrillBusiness() {
        return restKrillBusiness;
    }

    public void setRestKrillBusiness(IRESTKrillBusiness restKrillBusiness) {
        this.restKrillBusiness = restKrillBusiness;
    }

    public IClienteAtributoCCBusiness getClienteAtributoCCBusiness() {
        return clienteAtributoCCBusiness;
    }

    public void setClienteAtributoCCBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
    }

    public ClienteCCDTO getClienteDTO() {
        return clienteDTO;
    }

    public void setClienteDTO(ClienteCCDTO clienteDTO) {
        this.clienteDTO = clienteDTO;
    }

    public List<SelectItem> getList() {
        return list;
    }

    public void setList(List<SelectItem> list) {
        this.list = list;
    }

    public boolean isAlta() {
        return alta;
    }

    public void setAlta(boolean alta) {
        this.alta = alta;
    }

    public String getCodCliente() {
        return codCliente;
    }

    public void setCodCliente(String codCliente) {
        this.codCliente = codCliente;
    }

    public Long[] getSelecteds() {
        return selecteds;
    }

    public void setSelecteds(Long[] selecteds) {
        this.selecteds = selecteds;
    }

    public Map<Long, SistemasProvisionPRDTO> getMap() {
        return map;
    }

    public void setMap(Map<Long, SistemasProvisionPRDTO> map) {
        this.map = map;
    }

}
