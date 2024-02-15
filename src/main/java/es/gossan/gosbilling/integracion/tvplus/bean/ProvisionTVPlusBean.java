package es.gossan.gosbilling.integracion.tvplus.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoAtributoCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoServicioCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoServicioCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.integracion.tvplus.business.ITVPlusBusiness;
import es.gossan.gosbilling.integracion.tvplus.dto.ParamValuesTVPlusDTO;
import es.gossan.gosbilling.integracion.tvplus.dto.PlanTVPlusDTO;
import es.gossan.gosbilling.integracion.tvplus.dto.UserTVPlusDTO;
import es.gossan.gosbilling.integracion.tvplus.dto.UserTVPlusReadDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;

public class ProvisionTVPlusBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 5502518015910929716L;

    private static final Logger logger = Logger.getLogger(ProvisionTVPlusBean.class);

    private ITVPlusBusiness tvPlusBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;

    private UserTVPlusDTO dto;
    private Long codAbonado = null;
    private Long codCliente;
    private List<PlanTVPlusDTO> planes = null;
    private List<SelectItem> estados = null;
    private boolean modificacion = false;
    private Date fecBaja = null;

    @Override
    public void init() {
        dto = new UserTVPlusDTO();

        try {
            planes = tvPlusBusiness.getPlans();

            String id = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());

            if (StringUtils.isBlank(id)) {
                // la generan ellos --> dto.setPassword(UtilsEnum.instance.generarCadenaAleatoria(12));

                String sCodAbonado = JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase());
                if (!StringUtils.isBlank(sCodAbonado)) {
                    dto = new UserTVPlusDTO();

                    dto.setUsername(StringUtils.substringAfterLast(UUID.randomUUID().toString(), "-"));
                    AbonadosCCDTO abonado = abonadosCCBusiness.findById(new AbonadosCCDTO(Long.parseLong(sCodAbonado)));
                    if (abonado != null) {
                        codAbonado = abonado.getId();
                        dto.setCity(abonado.getDireccion().getLocalidad().getName());
                        dto.setPostcode(abonado.getDireccion().getCodPostal());
                        codCliente = abonado.getCliente().getId();
                        ClienteCCDTO cliente = clienteCCBusiness.clienteBasicoPorID(new ClienteCCDTO(codCliente));
                        if (cliente != null) {
                            dto.setName(cliente.getName());
                            dto.setDni(cliente.getTxtIndfiscal());
                            dto.setMobile(cliente.getTxtNumtelf1());
                            dto.setEmail(cliente.getTxtEmail());
                        }
                        List<AbonadoServicioCCDTO> list = abonadoServicioCCBusiness
                                .obtenerServiciosVigentesAbonados(new AbonadoServicioCCDTO(abonado));
                        if (list != null) {
                            for (AbonadoServicioCCDTO i : list) {
                                for (PlanTVPlusDTO p : planes) {
                                    if (StringUtils.equalsIgnoreCase(p.getName(), i.getServicio().getName())) {
                                        dto.setPlan(p.getCode());
                                        break;
                                    }
                                }
                                if (!StringUtils.isBlank(dto.getPlan())) {
                                    break;
                                }
                            }
                        }
                        list = null;
                        if (StringUtils.isBlank(dto.getPlan()) && abonado.getPaquete() != null && abonado.getPaquete().getId() != null) {
                            PaqueteServicioMKDTO pfiltro = new PaqueteServicioMKDTO();
                            pfiltro.setPaquete(abonado.getPaquete());
                            List<PaqueteServicioMKDTO> plist = paqueteServicioMKBusiness.find(pfiltro);
                            if (plist != null && !plist.isEmpty()) {
                                for (PaqueteServicioMKDTO pServ : plist) {
                                    if (Boolean.FALSE.equals(pServ.getbIndOpcional())) {
                                        for (PlanTVPlusDTO p : planes) {
                                            if (StringUtils.equalsIgnoreCase(p.getName(), pServ.getServicio().getName())) {
                                                dto.setPlan(p.getCode());
                                                break;
                                            }
                                        }
                                    }
                                    if (!StringUtils.isBlank(dto.getPlan())) {
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                dto.setId(id);
                dto = obtenerUsuario(dto.getId());
                modificacion = true;
                List<ParamValuesTVPlusDTO> svalues = tvPlusBusiness.statusUser();
                if (svalues != null && !svalues.isEmpty()) {
                    estados = new ArrayList<>();
                    for (ParamValuesTVPlusDTO item : svalues) {
                        estados.add(new SelectItem(item.getCode(), item.getName()));
                    }

                    Collections.sort(estados, new Comparator<SelectItem>() {

                        @Override
                        public int compare(SelectItem o1, SelectItem o2) {
                            if (o1 == o2)
                                return 0;
                            if (o1 == null)
                                return -1;
                            if (o2 == null)
                                return 1;
                            if (o1.getLabel() == null)
                                return -1;
                            if (o2.getLabel() == null)
                                return 1;
                            return o1.getLabel().compareTo(o2.getLabel());
                        }

                    });
                }
                codCliente = Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase()));
                codAbonado = Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase()));
            }

        } catch (BusinessException e) {
            dto = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            dto = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void generarUsername() {
        dto.setUsername(StringUtils.substringAfterLast(UUID.randomUUID().toString(), "-"));
    }

    public UserTVPlusDTO obtenerUsuario(String user) throws BusinessException {
        UserTVPlusDTO dto = null;
        UserTVPlusReadDTO uread = new UserTVPlusReadDTO();
        uread.setId(user);
        uread = tvPlusBusiness.getUser(uread);
        if (uread != null) {
            dto = new UserTVPlusDTO();
            dto.setId(uread.getId());
            dto.setCity(uread.getCity());
            dto.setDni(uread.getDni());
            dto.setEmail(uread.getEmail());
            dto.setMobile(uread.getMobile());
            dto.setName(uread.getName());
            dto.setPassword(uread.getPassword());
            dto.setPlanExpires(uread.getPlanExpires());
            dto.setPostcode(uread.getPostcode());
            dto.setUsername(uread.getUsername());
            dto.setStatus(uread.getStatus());
            dto.setPlan(null);
            if (uread.getPlan() != null && !StringUtils.isBlank(uread.getPlan().getCode())) {
                dto.setPlan(uread.getPlan().getCode());
            }
        }
        return dto;
    }

    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + String.valueOf(codCliente);
    }

    public String guardar() {
        String outcome = null;
        try {

            if (validar()) {
                if (fecBaja == null) {
                    dto.setPlanExpires(null);
                } else {
                    // dto.setPlanExpires(new SimpleDateFormat("dd-MM-yyyy").format(fecBaja));
                    dto.setPlanExpires(fecBaja);
                }
                if (!modificacion) {
                    dto = tvPlusBusiness.createUser(dto);
                    AbonadoAtributoCCDTO atributo = new AbonadoAtributoCCDTO(new AbonadosCCDTO(codAbonado));
                    atributo.setAtributo(new AtributosDTO(Constantes.ATRIBUTO_TV_PLUS_ID));
                    atributo.setName(dto.getId());
                    abonadoAtributoCCBusiness.create(atributo);
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_CREATE)));
                } else {
                    UserTVPlusDTO tvmodify = new UserTVPlusDTO();
                    try {
                        BeanUtils.copyProperties(tvmodify, dto);
                        tvmodify.setDni(null);
                    } catch (Exception e) {
                        tvmodify = dto;
                        logger.error(e.getMessage(), e);
                    }
                    tvPlusBusiness.updateUser(tvmodify);
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_UPDATE)));
                }
                outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                        + String.valueOf(codCliente);
            }
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
        return outcome;
    }

    private boolean validar() {
        boolean ok = true;

        if (StringUtils.isBlank(dto.getUsername())) {
            ok = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_TVPLUS_VAL_USERNAME)));
        }

        // if (StringUtils.isBlank(dto.getName())) {
        // ok = false;
        // FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
        // UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_TVPLUS_VAL_NAME)));
        // }

        if (StringUtils.isBlank(dto.getEmail())) {
            ok = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_TVPLUS_VAL_EMAIL)));
        }

        // if (StringUtils.isBlank(dto.getPassword())) {
        // ok = false;
        // FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
        // UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_TVPLUS_VAL_PASSWORD)));
        // }

        if (StringUtils.isBlank(dto.getDni())) {
            ok = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_TVPLUS_VAL_DNI)));
        }
        //
        // if (StringUtils.isBlank(dto.getPostcode())) {
        // ok = false;
        // FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
        // UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_TVPLUS_VAL_POSTCODE)));
        // }
        //
        // if (StringUtils.isBlank(dto.getCity())) {
        // ok = false;
        // FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
        // UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_TVPLUS_VAL_CITY)));
        // }
        //
        // if (StringUtils.isBlank(dto.getMobile())) {
        // ok = false;
        // FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
        // UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_TVPLUS_VAL_MOBILE)));
        // }

        if (StringUtils.isBlank(dto.getPlan())) {
            ok = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_TVPLUS_VAL_PLAN)));
        }

        return ok;
    }

    public String eliminarCliente() {
        try {
            tvPlusBusiness.deleteUser(dto);

            abonadoAtributoCCBusiness
                    .delete(new AbonadoAtributoCCDTO(new AbonadosCCDTO(codAbonado), new AtributosDTO(Constantes.ATRIBUTO_TV_PLUS_ID)));
        } catch (BusinessException | RuleException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            logger.error(e.getMessage(), e);
        }
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + codCliente;
    }

    public ITVPlusBusiness getTvPlusBusiness() {
        return tvPlusBusiness;
    }

    public void setTvPlusBusiness(ITVPlusBusiness tvPlusBusiness) {
        this.tvPlusBusiness = tvPlusBusiness;
    }

    public IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public UserTVPlusDTO getDto() {
        return dto;
    }

    public void setDto(UserTVPlusDTO dto) {
        this.dto = dto;
    }

    public List<PlanTVPlusDTO> getPlanes() {
        return planes;
    }

    public void setPlanes(List<PlanTVPlusDTO> planes) {
        this.planes = planes;
    }

    public Date getFecBaja() {
        return fecBaja;
    }

    public void setFecBaja(Date fecBaja) {
        this.fecBaja = fecBaja;
    }

    public IAbonadoServicioCCBusiness getAbonadoServicioCCBusiness() {
        return abonadoServicioCCBusiness;
    }

    public void setAbonadoServicioCCBusiness(IAbonadoServicioCCBusiness abonadoServicioCCBusiness) {
        this.abonadoServicioCCBusiness = abonadoServicioCCBusiness;
    }

    public IPaqueteServicioMKBusiness getPaqueteServicioMKBusiness() {
        return paqueteServicioMKBusiness;
    }

    public void setPaqueteServicioMKBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
    }

    public boolean isModificacion() {
        return modificacion;
    }

    public void setModificacion(boolean modificacion) {
        this.modificacion = modificacion;
    }

    public IAbonadoAtributoCCBusiness getAbonadoAtributoCCBusiness() {
        return abonadoAtributoCCBusiness;
    }

    public void setAbonadoAtributoCCBusiness(IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness) {
        this.abonadoAtributoCCBusiness = abonadoAtributoCCBusiness;
    }

    public List<SelectItem> getEstados() {
        return estados;
    }

    public void setEstados(List<SelectItem> estados) {
        this.estados = estados;
    }

}
