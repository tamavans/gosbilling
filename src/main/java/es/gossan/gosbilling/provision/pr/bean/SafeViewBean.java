package es.gossan.gosbilling.provision.pr.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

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
import es.gossan.gosbilling.abonado.cc.business.IAbonadoArticuloCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.comercial.mk.business.IServiciosMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.provision.pr.business.IEjecucionesPRBusiness;
import es.gossan.gosbilling.provision.pr.business.IProvisionPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.EjecucionesPRDTO;
import es.gossan.gosbilling.provision.pr.dto.ProvisionPRDTO;

public class SafeViewBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 306156459939711393L;
    private static final Logger logger = Logger.getLogger(SafeViewBean.class);

    private IProvisionPRBusiness provisionPRBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness;
    private IServiciosMKBusiness serviciosMKBusiness;
    private IEjecucionesPRBusiness ejecucionesPRBusiness;

    private Long codCliente = null;
    private Long codAbonado = null;
    private ProvisionPRDTO dto;
    private ProvisionPRDTO selected;
    private EjecucionesPRDTO ejecucion;
    private List<ProvisionPRDTO> list = null;
    private List<ServiciosMKDTO> servicios = null;
    private List<AbonadoArticuloCCDTO> articulos = null;
    private List<SelectItem> tipoOperacion = null;

    private boolean mostrarEjecucion;

    @Override
    public void init() {
        dto = null;
        mostrarEjecucion = false;
        try {
            codAbonado = Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase()));
            codCliente = Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase()));
        } catch (Exception e) {
            codAbonado = codCliente = null;
        }

        if (codAbonado != null && codCliente != null) {
            try {
                dto = new ProvisionPRDTO();
                list = provisionPRBusiness.find(new ProvisionPRDTO().setProvisionPRDTOObjet(codAbonado));

                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PR_PROVISION_SERVICIOS);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    String[] sservices = StringUtils.split(param.getValor(), ",");
                    if (sservices != null && sservices.length > 0) {
                        ServiciosMKDTO filtro = new ServiciosMKDTO();
                        filtro.setListServ(new ArrayList<Long>());
                        for (String item : sservices) {
                            if (!StringUtils.isBlank(item)) {
                                try {
                                    filtro.getListServ().add(Long.parseLong(StringUtils.trim(item)));
                                } catch (Exception ex) {
                                    logger.error(ex.getMessage(), ex);
                                }
                            }
                        }
                        servicios = serviciosMKBusiness.find(filtro);
                    }
                }
                param = null;

                articulos = abonadoArticuloCCBusiness.find(new AbonadoArticuloCCDTO().setAbonadoObject(new AbonadosCCDTO(codAbonado)));

                tipoOperacion = new ArrayList<SelectItem>();
                tipoOperacion.add(new SelectItem(1, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBO_ALTA)));
                tipoOperacion.add(new SelectItem(2, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBO_BAJA)));
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                dto = null;
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                dto = null;
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public void add(ActionEvent evt) {
        try {
            dto.setCodAbonado(codAbonado);
            provisionPRBusiness.create(dto);
            this.list.add(dto);
            dto = new ProvisionPRDTO();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void remove(ActionEvent evt) {
        if (selected != null) {
            try {
                provisionPRBusiness.delete(selected);
                list.remove(selected);
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public void preRemove(ActionEvent evt) {
        selected = (ProvisionPRDTO) evt.getComponent().getAttributes().get("ele");
    }

    public void cerarPopupEjecucion(ActionEvent evt) {
        mostrarEjecucion = false;
    }

    public void abrirEjecucion(ActionEvent evt) {
        ProvisionPRDTO ele = (ProvisionPRDTO) evt.getComponent().getAttributes().get("ele");
        if (ele != null) {
            try {
                ejecucion = ejecucionesPRBusiness.findById(new EjecucionesPRDTO().setIdObject(ele.getId()));
                mostrarEjecucion = true;
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + String.valueOf(codCliente);
    }

    /**
     * @return the provisionPRBusiness
     */
    public final IProvisionPRBusiness getProvisionPRBusiness() {
        return provisionPRBusiness;
    }

    /**
     * @param provisionPRBusiness
     *            the provisionPRBusiness to set
     */
    public final void setProvisionPRBusiness(IProvisionPRBusiness provisionPRBusiness) {
        this.provisionPRBusiness = provisionPRBusiness;
    }

    /**
     * @return the codCliente
     */
    public final Long getCodCliente() {
        return codCliente;
    }

    /**
     * @param codCliente
     *            the codCliente to set
     */
    public final void setCodCliente(Long codCliente) {
        this.codCliente = codCliente;
    }

    /**
     * @return the codAbonado
     */
    public final Long getCodAbonado() {
        return codAbonado;
    }

    /**
     * @param codAbonado
     *            the codAbonado to set
     */
    public final void setCodAbonado(Long codAbonado) {
        this.codAbonado = codAbonado;
    }

    /**
     * @return the dto
     */
    public final ProvisionPRDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public final void setDto(ProvisionPRDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the list
     */
    public final List<ProvisionPRDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public final void setList(List<ProvisionPRDTO> list) {
        this.list = list;
    }

    /**
     * @return the servicios
     */
    public final List<ServiciosMKDTO> getServicios() {
        return servicios;
    }

    /**
     * @param servicios
     *            the servicios to set
     */
    public final void setServicios(List<ServiciosMKDTO> servicios) {
        this.servicios = servicios;
    }

    /**
     * @return the articulos
     */
    public final List<AbonadoArticuloCCDTO> getArticulos() {
        return articulos;
    }

    /**
     * @param articulos
     *            the articulos to set
     */
    public final void setArticulos(List<AbonadoArticuloCCDTO> articulos) {
        this.articulos = articulos;
    }

    /**
     * @return the tipoOperacion
     */
    public final List<SelectItem> getTipoOperacion() {
        return tipoOperacion;
    }

    /**
     * @param tipoOperacion
     *            the tipoOperacion to set
     */
    public final void setTipoOperacion(List<SelectItem> tipoOperacion) {
        this.tipoOperacion = tipoOperacion;
    }

    /**
     * @return the paramGSBusiness
     */
    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    /**
     * @return the abonadoArticuloCCBusiness
     */
    public final IAbonadoArticuloCCBusiness getAbonadoArticuloCCBusiness() {
        return abonadoArticuloCCBusiness;
    }

    /**
     * @param abonadoArticuloCCBusiness
     *            the abonadoArticuloCCBusiness to set
     */
    public final void setAbonadoArticuloCCBusiness(IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness) {
        this.abonadoArticuloCCBusiness = abonadoArticuloCCBusiness;
    }

    /**
     * @return the serviciosMKBusiness
     */
    public final IServiciosMKBusiness getServiciosMKBusiness() {
        return serviciosMKBusiness;
    }

    /**
     * @param serviciosMKBusiness
     *            the serviciosMKBusiness to set
     */
    public final void setServiciosMKBusiness(IServiciosMKBusiness serviciosMKBusiness) {
        this.serviciosMKBusiness = serviciosMKBusiness;
    }

    /**
     * @return the ejecucionesPRBusiness
     */
    public final IEjecucionesPRBusiness getEjecucionesPRBusiness() {
        return ejecucionesPRBusiness;
    }

    /**
     * @param ejecucionesPRBusiness
     *            the ejecucionesPRBusiness to set
     */
    public final void setEjecucionesPRBusiness(IEjecucionesPRBusiness ejecucionesPRBusiness) {
        this.ejecucionesPRBusiness = ejecucionesPRBusiness;
    }

    /**
     * @return the ejecucion
     */
    public final EjecucionesPRDTO getEjecucion() {
        return ejecucion;
    }

    /**
     * @return the mostrarEjecucion
     */
    public final boolean isMostrarEjecucion() {
        return mostrarEjecucion;
    }

    /**
     * @param mostrarEjecucion
     *            the mostrarEjecucion to set
     */
    public final void setMostrarEjecucion(boolean mostrarEjecucion) {
        this.mostrarEjecucion = mostrarEjecucion;
    }

    /**
     * @param ejecucion
     *            the ejecucion to set
     */
    public final void setEjecucion(EjecucionesPRDTO ejecucion) {
        this.ejecucion = ejecucion;
    }

}
