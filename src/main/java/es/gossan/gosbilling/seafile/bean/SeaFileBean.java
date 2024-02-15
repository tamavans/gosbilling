package es.gossan.gosbilling.seafile.bean;

import java.util.ArrayList;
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
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.jsf.validator.EmailValidator;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.seafile.business.ISeafileBusiness;
import es.gossan.gosbilling.seafile.business.IServicioSeafileBusiness;
import es.gossan.gosbilling.seafile.dto.RequestSeafileDTO;
import es.gossan.gosbilling.seafile.dto.SeafileDTO;
import es.gossan.gosbilling.seafile.dto.ServicioSeafileDTO;

public class SeaFileBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6888100263273320427L;

    private static final Logger logger = Logger.getLogger(SeaFileBean.class);

    private ISeafileBusiness seafileBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IServicioSeafileBusiness servicioSeafileBusiness;
    private IParamGSBusiness paramGSBusiness;

    private List<SelectItem> servicios = new ArrayList<>();
    private AbonadosCCDTO abonado;
    private SeafileDTO dto = null;
    private boolean alta = false;
    private boolean avisoMail = false;
    private String urlBase = "";
    private String tokenId = "";

    @Override
    public void init() {
        try {
            abonado = abonadosCCBusiness
                    .getMinimalById(new AbonadosCCDTO(Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase()))));

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SEAFILE_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                urlBase = param.getValor();
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SEAFILE_TOKEN);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    tokenId = param.getValor();
                }
            }
            param = null;
            if (abonado != null && !StringUtils.isBlank(abonado.getTxtAlias())) {

                if (!EmailValidator.getInstance().validarMail(abonado.getTxtAlias())) {
                    avisoMail = true;
                } else {
                    RequestSeafileDTO request = new RequestSeafileDTO();
                    request.setDto(new SeafileDTO());
                    request.getDto().setEmail(abonado.getTxtAlias());
                    request.setTokenId(tokenId);
                    request.setUrlBase(urlBase);
                    dto = seafileBusiness.infoUser(request);
                    if (dto.getTotal() != null)
                        dto.setStorage(String.valueOf(dto.getTotal() / 1000000));
                    List<ServicioSeafileDTO> list = servicioSeafileBusiness.findAll(null);
                    Map<Long, ServicioSeafileDTO> mapaServicios = new HashMap<>();
                    if (list != null) {
                        for (ServicioSeafileDTO item : list) {
                            mapaServicios.put(item.getId(), item);
                            servicios.add(new SelectItem(item.getStorage(), item.getName()));
                        }
                    }

                    if (StringUtils.isBlank(dto.getStorage())) {
                        alta = true;
                        dto = new SeafileDTO();
                        dto.setEmail(abonado.getTxtAlias());
                        dto.setIs_active(Boolean.TRUE);
                        dto.setStorage(null);

                        List<Long> valores = abonadosCCBusiness.obtenerTodoServiciosOpcionales(abonado);
                        if (valores != null) {
                            for (Long sid : valores) {
                                if (mapaServicios.containsKey(sid)) {
                                    dto.setStorage(mapaServicios.get(sid).getStorage());
                                }
                            }
                        }
                    }
                }
            }
        } catch (BusinessException e) {
            abonado = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            abonado = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public String guardar() {
        String outcome = null;
        try {
            if (alta) {
                RequestSeafileDTO request = new RequestSeafileDTO();
                request.setDto(dto);
                request.setTokenId(tokenId);
                request.setUrlBase(urlBase);
                seafileBusiness.createUser(request);
                outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                        + abonado.getCliente().getId();
            } else {
                RequestSeafileDTO request = new RequestSeafileDTO();
                request.setDto(dto);
                request.setTokenId(tokenId);
                request.setUrlBase(urlBase);
                seafileBusiness.modifyUser(request);
                outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                        + abonado.getCliente().getId();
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

    public String cancelar() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + abonado.getCliente().getId();
    }

    public ISeafileBusiness getSeafileBusiness() {
        return seafileBusiness;
    }

    public void setSeafileBusiness(ISeafileBusiness seafileBusiness) {
        this.seafileBusiness = seafileBusiness;
    }

    public IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public IServicioSeafileBusiness getServicioSeafileBusiness() {
        return servicioSeafileBusiness;
    }

    public void setServicioSeafileBusiness(IServicioSeafileBusiness servicioSeafileBusiness) {
        this.servicioSeafileBusiness = servicioSeafileBusiness;
    }

    public List<SelectItem> getServicios() {
        return servicios;
    }

    public void setServicios(List<SelectItem> servicios) {
        this.servicios = servicios;
    }

    public AbonadosCCDTO getAbonado() {
        return abonado;
    }

    public void setAbonado(AbonadosCCDTO abonado) {
        this.abonado = abonado;
    }

    public SeafileDTO getDto() {
        return dto;
    }

    public void setDto(SeafileDTO dto) {
        this.dto = dto;
    }

    public boolean isAlta() {
        return alta;
    }

    public void setAlta(boolean alta) {
        this.alta = alta;
    }

    public boolean isAvisoMail() {
        return avisoMail;
    }

    public void setAvisoMail(boolean avisoMail) {
        this.avisoMail = avisoMail;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
