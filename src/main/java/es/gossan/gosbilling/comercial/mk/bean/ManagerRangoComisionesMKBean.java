package es.gossan.gosbilling.comercial.mk.bean;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IRangoComisionesMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IServiciosMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PlanComisionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.RangoComisionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerRangoComisionesMKBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 8304815618093494135L;
    /**
     * log4classs
     */
    public static final Logger logger = Logger.getLogger(ManagerRangoComisionesMKBean.class);

    private IPaquetesMKBusiness paquetesMKBusiness;
    private IServiciosMKBusiness serviciosMKBusiness;
    private IRangoComisionesMKBusiness rangoComisionesMKBusiness;

    private PlanComisionesMKDTO plan;
    private RangoComisionesMKDTO dto;
    private RangoComisionesMKDTO selected;
    private List<SelectItem> paquetes = null;
    private List<SelectItem> servicios = null;
    private List<SelectItem> tipoValor = null;
    private List<RangoComisionesMKDTO> rangos = null;

    @Override
    public void init() {

        String sid = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        if (!StringUtils.isBlank(sid)) {
            try {
                plan = new PlanComisionesMKDTO();
                plan.setId(Long.parseLong(sid));
            } catch (Exception ex) {
                plan.setId(null);
            }
        }

        try {
            paquetes = UtilsEnum.instance.parser2SelectItem(paquetesMKBusiness.find(new PaquetesMKDTO(null, null, null, null, null, 1)));
            rangos = rangoComisionesMKBusiness.find(new RangoComisionesMKDTO(plan));

            tipoValor = Arrays.asList(
                    new SelectItem(Constantes.RangoComisiones.IMPORTE,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMERCIAL_TIPO_VALORES_IMPORTE)),
                    new SelectItem(Constantes.RangoComisiones.PORCENTAJE,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMERCIAL_TIPO_VALORES_PORCENTAJE)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }

        reset();
    }

    public void reset() {
        dto = new RangoComisionesMKDTO(plan);
        dto.setPaquete(new PaquetesMKDTO());
        dto.setServicio(new ServiciosMKDTO());
        if (paquetes != null && !paquetes.isEmpty()) {
            dto.getPaquete().setId((Long) paquetes.get(0).getValue());
            handlePackage();
        }
    }

    public void prepareUpdate() {
        if (selected != null)
            dto = selected;
        if (dto.getServicio() == null) {
            dto.setServicio(new ServiciosMKDTO());
        }
    }

    public void handlePackage() {
        try {
            servicios = UtilsEnum.instance.parser2SelectItem(
                    serviciosMKBusiness.find(new ServiciosMKDTO().setPaqueteObject(dto.getPaquete().getId()).setVigenciaObject(true)));
            dto.setServicio(new ServiciosMKDTO());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void guardar() {
        try {
            if (dto.getId() == null) {

                if (dto.getPaquete() != null && dto.getPaquete().getId() != null) {
                    for (SelectItem si : paquetes) {
                        if (dto.getPaquete().getId().equals((Long) si.getValue())) {
                            dto.getPaquete().setName(si.getLabel());
                        }
                    }
                }

                if (dto.getServicio() != null && dto.getServicio().getId() != null) {
                    for (SelectItem si : servicios) {
                        if (dto.getServicio().getId().equals((Long) si.getValue())) {
                            dto.getServicio().setName(si.getLabel());
                        }
                    }
                }

                rangoComisionesMKBusiness.create(dto);
                if (rangos == null) {
                    rangos = new ArrayList<>();
                }
                rangos.add(dto);
                reset();
                Collections.sort(rangos, new Comparator<RangoComisionesMKDTO>() {

                    @Override
                    public int compare(RangoComisionesMKDTO i1, RangoComisionesMKDTO i2) {
                        int x = i1.getPaquete().getId().compareTo(i2.getPaquete().getId());
                        if (x == 0) {
                            if ((i1.getServicio() == null || i1.getServicio().getId() == null) && i2.getServicio() != null
                                    && i2.getServicio().getId() != null) {
                                x = -1;
                            } else {
                                if ((i2.getServicio() == null || i2.getServicio().getId() == null) && i1.getServicio() != null
                                        && i1.getServicio().getId() != null) {
                                    x = 1;
                                } else {
                                    if (i2.getServicio() == null || i1.getServicio().getId() == null && i2.getServicio() == null
                                            || i2.getServicio().getId() == null) {
                                        x = i1.getNumMin().compareTo(i2.getNumMin());
                                    } else {
                                        x = i1.getServicio().getId().compareTo(i2.getServicio().getId());
                                        if (x == 0) {
                                            x = i1.getNumMin().compareTo(i2.getNumMin());
                                        }
                                    }
                                }
                            }
                        }
                        return x;
                    }
                });
                /*
                 * 
                 * (i1, i2) -> { int x = i1.getPaquete().getId().compareTo(i2.getPaquete().getId()); if (x == 0) { if ((i1.getServicio() == null ||
                 * i1.getServicio().getId() == null) && i2.getServicio() != null && i2.getServicio().getId() != null) { x = -1; } else { if
                 * ((i2.getServicio() == null || i2.getServicio().getId() == null) && i1.getServicio() != null && i1.getServicio().getId() != null) {
                 * x = 1; } else { x = i1.getServicio().getId().compareTo(i2.getServicio().getId()); if (x == 0) { x =
                 * i1.getNumMin().compareTo(i2.getNumMin()); } } } } return x; }
                 * 
                 * 
                 */
            } else {
                rangoComisionesMKBusiness.modify(dto);
                reset();
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void eliminar() {
        if (selected != null) {
            try {
                rangoComisionesMKBusiness.delete(selected);
                if (rangos != null)
                    rangos.remove(selected);
                reset();
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public String volver() {
        return StaticRed.BUSCAR_PLAN + StaticRed.JSF_STATIC_REDIRECT;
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

    public IRangoComisionesMKBusiness getRangoComisionesMKBusiness() {
        return rangoComisionesMKBusiness;
    }

    public void setRangoComisionesMKBusiness(IRangoComisionesMKBusiness rangoComisionesMKBusiness) {
        this.rangoComisionesMKBusiness = rangoComisionesMKBusiness;
    }

    public PlanComisionesMKDTO getPlan() {
        return plan;
    }

    public void setPlan(PlanComisionesMKDTO plan) {
        this.plan = plan;
    }

    public RangoComisionesMKDTO getDto() {
        return dto;
    }

    public void setDto(RangoComisionesMKDTO dto) {
        this.dto = dto;
    }

    public List<SelectItem> getPaquetes() {
        return paquetes;
    }

    public void setPaquetes(List<SelectItem> paquetes) {
        this.paquetes = paquetes;
    }

    public List<SelectItem> getServicios() {
        return servicios;
    }

    public void setServicios(List<SelectItem> servicios) {
        this.servicios = servicios;
    }

    public List<RangoComisionesMKDTO> getRangos() {
        return rangos;
    }

    public void setRangos(List<RangoComisionesMKDTO> rangos) {
        this.rangos = rangos;
    }

    public RangoComisionesMKDTO getSelected() {
        return selected;
    }

    public void setSelected(RangoComisionesMKDTO selected) {
        this.selected = selected;
    }

    public List<SelectItem> getTipoValor() {
        return tipoValor;
    }

    public void setTipoValor(List<SelectItem> tipoValor) {
        this.tipoValor = tipoValor;
    }

}
