package es.gossan.gosbilling.integration.radius.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoAtributoCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.integration.radius.business.IRadiusBusiness;
import es.gossan.gosbilling.integration.radius.dto.RadiusDTO;
import es.gossan.gosbilling.integration.radius.dto.RadiusServiceDTO;
import es.gossan.gosbilling.integration.radius.dto.RadiusUserGroupDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;

public class ProvisionRadiusBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = 3049211099940301686L;

    private static final Logger logger = Logger.getLogger(ProvisionRadiusBean.class);

    private IAbonadosCCBusiness abonadosCCBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IRadiusBusiness radiusBusiness;
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;

    private RadiusDTO dto = null;
    private AbonadosCCDTO abonado = null;
    private List<SelectItem> selectItemsServices;
    private List<SelectItem> selectItemsUserGroups;

    @Override
    public void init() {
        try {
            String abonadoParameter = JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase());

            dto = new RadiusDTO();

            abonado = new AbonadosCCDTO(Long.parseLong(abonadoParameter));
            abonado = abonadosCCBusiness.findById(abonado);

            abonado.setCliente(clienteCCBusiness.findById(new ClienteCCDTO(abonado.getCliente().getId())));

            dto.setUsername(abonado.getTxtTerminal().replace(" ", "_"));
            dto.setPasswd(UtilsEnum.instance.generarCadenaAleatoria(20));
            dto.setFirstname(abonado.getCliente().getTxtNombre());
            dto.setLastname(abonado.getCliente().getTxtApellido());
            dto.setPhone(!StringUtils.isBlank(abonado.getCliente().getTxtNumtelf1()) ? abonado.getCliente().getTxtNumtelf1()
                    : (!StringUtils.isBlank(abonado.getCliente().getTxtNumtelf2()) ? abonado.getCliente().getTxtNumtelf2() : ""));
            dto.setCity(abonado.getDireccion() != null && abonado.getDireccion().getLocalidad() != null
                    && !StringUtils.isBlank(abonado.getDireccion().getLocalidad().getName()) ? abonado.getDireccion().getLocalidad().getName() : "");
            dto.setZip(abonado.getDireccion() != null && !StringUtils.isBlank(abonado.getDireccion().getCodPostal())
                    ? abonado.getDireccion().getCodPostal()
                    : "");
            dto.setAddress(abonado.getDireccion() != null && !StringUtils.isBlank(abonado.getDireccion().getTxtCalle())
                    ? abonado.getDireccion().getTxtCalle()
                    : "");

            selectItemsServices = new ArrayList<>();
            for (RadiusServiceDTO it : radiusBusiness.services()) {
                selectItemsServices.add(new SelectItem(it.getId(), it.getName()));
            }

            selectItemsUserGroups = new ArrayList<>();
            for (RadiusUserGroupDTO it : radiusBusiness.userGroups()) {
                selectItemsUserGroups.add(new SelectItem(it.getId(), it.getName()));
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
        } catch (Exception e) {
            dto = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
    }

    public String guardar() {
        String outcome = null;
        try {
            AbonadoAtributoCCDTO abonadoAtributo = new AbonadoAtributoCCDTO();

            radiusBusiness.create(dto);

            abonadoAtributo.setAbonado(abonado);
            abonadoAtributo.setAtributo(new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_RADIUS_USER));
            abonadoAtributo.setName(dto.getUsername());

            abonadoAtributoCCBusiness.create(abonadoAtributo);

            abonadoAtributo.setAtributo(new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_RADIUS_PASS));
            abonadoAtributo.setName(dto.getPasswd());

            abonadoAtributoCCBusiness.create(abonadoAtributo);

            outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + abonado.getCliente().getId();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
        return outcome;
    }

    public String volver() {
        String outcome = null;
        try {
            outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + abonado.getCliente().getId();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
        return outcome;
    }

    public IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public IRadiusBusiness getRadiusBusiness() {
        return radiusBusiness;
    }

    public void setRadiusBusiness(IRadiusBusiness radiusBusiness) {
        this.radiusBusiness = radiusBusiness;
    }

    public IAbonadoAtributoCCBusiness getAbonadoAtributoCCBusiness() {
        return abonadoAtributoCCBusiness;
    }

    public void setAbonadoAtributoCCBusiness(IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness) {
        this.abonadoAtributoCCBusiness = abonadoAtributoCCBusiness;
    }

    public RadiusDTO getDto() {
        return dto;
    }

    public void setDto(RadiusDTO dto) {
        this.dto = dto;
    }

    public List<SelectItem> getSelectItemsServices() {
        return selectItemsServices;
    }

    public void setSelectItemsServices(List<SelectItem> selectItemsServices) {
        this.selectItemsServices = selectItemsServices;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public List<SelectItem> getSelectItemsUserGroups() {
        return selectItemsUserGroups;
    }

    public void setSelectItemsUserGroups(List<SelectItem> selectItemsUserGroups) {
        this.selectItemsUserGroups = selectItemsUserGroups;
    }
}
