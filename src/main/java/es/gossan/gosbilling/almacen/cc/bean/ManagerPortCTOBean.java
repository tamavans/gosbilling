package es.gossan.gosbilling.almacen.cc.bean;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVCTOAbonadoCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVCTOCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.EstadosPuertosCTOEnum;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOAbonadoCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOCCDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

public class ManagerPortCTOBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1677734729832244813L;
    private static Logger logger = Logger.getLogger(ManagerPortCTOBean.class);

    private IAbonadosCCBusiness abonadosCCBusiness;
    private IIVCTOAbonadoCCBusiness ivCTOAbonadoCCBusiness;
    private IIVCTOCCBusiness ivCTOCCBusiness;

    private List<IVCTOAbonadoCCDTO> list = null;
    private List<SelectItem> estados = null;
    private IVCTOCCDTO dto = null;

    @Override
    public void init() {
        dto = null;
        list = null;

        try {
            dto = ivCTOCCBusiness.findById(new IVCTOCCDTO(Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase()))));
        } catch (Exception ex) {
            dto = null;
            logger.error(ex.getMessage(), ex);
        }

        if (dto != null) {
            try {
                list = ivCTOAbonadoCCBusiness.find(new IVCTOAbonadoCCDTO().add(dto));
                if (list != null && !list.isEmpty()) {
                    for (IVCTOAbonadoCCDTO ab : list) {
                        if (ab.getEstado() != null && ab.getEstado().intValue() == EstadosPuertosCTOEnum.OCUPADO.valor() && ab.getAbonado() != null
                                && ab.getAbonado().getId() != null)
                            ab.setAbonado(abonadosCCBusiness.findById(ab.getAbonado()));
                    }
                }
                estados = new ArrayList<>();
                for (EstadosPuertosCTOEnum e : EstadosPuertosCTOEnum.values()) {
                    estados.add(new SelectItem(e.valor(), UtilsMessagesEnum.instance
                            .getMessage("es.gossan.gossbilling.cto.listado.puertos.list.estado_" + String.valueOf(e.valor()))));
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

    }

    public String save() {
        try {
            if (list != null && !list.isEmpty()) {
                ivCTOAbonadoCCBusiness.saveAll(list);
                return StaticRed.GESTION_CTO + StaticRed.JSF_STATIC_REDIRECT;
            }
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
        return null;
    }

    public String volver() {
        return StaticRed.GESTION_CTO + StaticRed.JSF_STATIC_REDIRECT;
    }

    public IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public IIVCTOAbonadoCCBusiness getIvCTOAbonadoCCBusiness() {
        return ivCTOAbonadoCCBusiness;
    }

    public void setIvCTOAbonadoCCBusiness(IIVCTOAbonadoCCBusiness ivCTOAbonadoCCBusiness) {
        this.ivCTOAbonadoCCBusiness = ivCTOAbonadoCCBusiness;
    }

    public List<IVCTOAbonadoCCDTO> getList() {
        return list;
    }

    public void setList(List<IVCTOAbonadoCCDTO> list) {
        this.list = list;
    }

    public IVCTOCCDTO getDto() {
        return dto;
    }

    public void setDto(IVCTOCCDTO dto) {
        this.dto = dto;
    }

    public IIVCTOCCBusiness getIvCTOCCBusiness() {
        return ivCTOCCBusiness;
    }

    public void setIvCTOCCBusiness(IIVCTOCCBusiness ivCTOCCBusiness) {
        this.ivCTOCCBusiness = ivCTOCCBusiness;
    }

    public List<SelectItem> getEstados() {
        return estados;
    }

    public void setEstados(List<SelectItem> estados) {
        this.estados = estados;
    }

}
