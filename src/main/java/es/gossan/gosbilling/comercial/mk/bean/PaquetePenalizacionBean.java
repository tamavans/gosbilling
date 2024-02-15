package es.gossan.gosbilling.comercial.mk.bean;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IPenalizacionCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.PenalizacionCCDTO;
import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public class PaquetePenalizacionBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -7689475163009690817L;

    private static final Logger logger = Logger.getLogger(PaquetePenalizacionBean.class);

    private IPenalizacionCCBusiness penalizacionCCBusiness;
    private IPaquetesMKBusiness paquetesMKBusiness;

    private List<PenalizacionCCDTO> penalizaciones;
    private List<PaquetesMKDTO> list;
    private Map<Long, Long> mapPaquetePenalizacion;

    @Override
    public void init() {
        try {
            penalizaciones = penalizacionCCBusiness.findAll(null);
            list = paquetesMKBusiness.findAll(null);
            mapPaquetePenalizacion = new LinkedHashMap<Long, Long>();

            for (PaquetesMKDTO item : list) {
                if (item.getPenalizacion() == null) {
                    item.setPenalizacion(new PenalizacionCCDTO());
                    mapPaquetePenalizacion.put(item.getId(), null);
                } else {
                    mapPaquetePenalizacion.put(item.getId(), item.getPenalizacion().getId());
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

    public boolean penalizacionModificada(Long codPenalizacionOld, Long codPenalizacionNew) {
        if (codPenalizacionOld == null && codPenalizacionNew == null) {
            return false;
        } else if (codPenalizacionOld == null) {
            return true;
        } else if (codPenalizacionNew == null) {
            return true;
        } else {
            return !codPenalizacionOld.equals(codPenalizacionNew);
        }
    }

    public void guardar() {
        try {
            for (PaquetesMKDTO item : list) {
                if (penalizacionModificada(mapPaquetePenalizacion.get(item.getId()), item.getPenalizacion().getId())) {
                    paquetesMKBusiness.modify(item);
                }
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

    public IPaquetesMKBusiness getPaquetesMKBusiness() {
        return paquetesMKBusiness;
    }

    public void setPaquetesMKBusiness(IPaquetesMKBusiness paquetesMKBusiness) {
        this.paquetesMKBusiness = paquetesMKBusiness;
    }

    public IPenalizacionCCBusiness getPenalizacionCCBusiness() {
        return penalizacionCCBusiness;
    }

    public void setPenalizacionCCBusiness(IPenalizacionCCBusiness penalizacionCCBusiness) {
        this.penalizacionCCBusiness = penalizacionCCBusiness;
    }

    public List<PenalizacionCCDTO> getPenalizaciones() {
        return penalizaciones;
    }

    public void setPenalizaciones(List<PenalizacionCCDTO> penalizaciones) {
        this.penalizaciones = penalizaciones;
    }

    public List<PaquetesMKDTO> getList() {
        return list;
    }

    public void setList(List<PaquetesMKDTO> list) {
        this.list = list;
    }
}
