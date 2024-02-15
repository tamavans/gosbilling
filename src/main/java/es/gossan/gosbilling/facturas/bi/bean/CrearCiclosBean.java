package es.gossan.gosbilling.facturas.bi.bean;

import java.util.ArrayList;
import java.util.List;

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
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.facturas.bi.business.ICiclosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;

public class CrearCiclosBean extends BasicBean {

    /**
     * serail uid
     */
    private static final long serialVersionUID = -5296977200521487684L;

    private static final Logger logger = Logger.getLogger(CrearCiclosBean.class);

    private ICiclosBIBusiness ciclosBIBusiness;

    private List<SelectItem> periodicidad;
    private CiclosBIDTO dto;
    private boolean alta = true;

    @Override
    public void init() {
        periodicidad = new ArrayList<SelectItem>();
        for (TiposCicloEnum item : TiposCicloEnum.values()) {
            if (item.isVisible()) {
                periodicidad.add(new SelectItem(item.getValor(), item.getLabel()));
            }
        }
        dto = processRequest();
        if (dto != null && dto.getId() != null) {
            try {
                dto = ciclosBIBusiness.findById(dto);
            } catch (RuleException e) {
                dto = new CiclosBIDTO();
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            } catch (BusinessException e) {
                dto = new CiclosBIDTO();
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        } else {
            dto = new CiclosBIDTO();
            dto.setPeriodicidad(TiposCicloEnum.MENSUAL.getValor());
        }

        alta = dto.getId() == null;
    }

    private CiclosBIDTO processRequest() {
        CiclosBIDTO item = new CiclosBIDTO();

        String ids = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        if (StringUtils.isBlank(ids)) {
            item = null;
        } else {
            try {
                item.setId(Long.parseLong(ids));
            } catch (Exception ex) {
                item = null;
            }
        }
        return item;
    }

    public String crear() {
        String outcome = null;
        try {
            ciclosBIBusiness.create(dto);
            outcome = StaticRed.BUSCAR_CICLOS_BI + StaticRed.JSF_STATIC_REDIRECT;
        } catch (RuleException e) {
            outcome = null;
            dto = new CiclosBIDTO();
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (BusinessException e) {
            outcome = null;
            dto = new CiclosBIDTO();
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
        return outcome;
    }

    public String modificar() {
        String outcome = null;
        try {
            ciclosBIBusiness.modify(dto);
            outcome = StaticRed.BUSCAR_CICLOS_BI + StaticRed.JSF_STATIC_REDIRECT;
        } catch (RuleException e) {
            outcome = null;
            dto = new CiclosBIDTO();
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (BusinessException e) {
            outcome = null;
            dto = new CiclosBIDTO();
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
        return outcome;
    }

    public String volver() {
        return StaticRed.BUSCAR_CICLOS_BI + StaticRed.JSF_STATIC_REDIRECT;
    }

    /**
     * @return the ciclosBIBusiness
     */
    public ICiclosBIBusiness getCiclosBIBusiness() {
        return ciclosBIBusiness;
    }

    /**
     * @param ciclosBIBusiness
     *            the ciclosBIBusiness to set
     */
    public void setCiclosBIBusiness(ICiclosBIBusiness ciclosBIBusiness) {
        this.ciclosBIBusiness = ciclosBIBusiness;
    }

    /**
     * @return the periodicidad
     */
    public List<SelectItem> getPeriodicidad() {
        return periodicidad;
    }

    /**
     * @param periodicidad
     *            the periodicidad to set
     */
    public void setPeriodicidad(List<SelectItem> periodicidad) {
        this.periodicidad = periodicidad;
    }

    /**
     * @return the dto
     */
    public CiclosBIDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(CiclosBIDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the alta
     */
    public boolean isAlta() {
        return alta;
    }

    /**
     * @param alta
     *            the alta to set
     */
    public void setAlta(boolean alta) {
        this.alta = alta;
    }

}
