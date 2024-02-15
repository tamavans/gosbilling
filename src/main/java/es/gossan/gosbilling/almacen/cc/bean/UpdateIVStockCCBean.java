package es.gossan.gosbilling.almacen.cc.bean;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFOutCome;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.almacen.cc.business.IIVStocksCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVAlmacenCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksCCDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public class UpdateIVStockCCBean extends BasicBean {

    /**
     * SERIAL UID
     */
    private static final long serialVersionUID = -4605605962720984219L;
    /**
     * log4classs
     */
    public static final Logger logger = Logger.getLogger(UpdateIVStockCCBean.class);

    /**
     * Actualizar Stock
     */
    private IIVStocksCCBusiness ivStocksCCBusiness;
    private IVStocksCCDTO dto;

    @Override
    public void init() {
        dto = processRequest();
        if (dto != null) {
            try {
                dto = ivStocksCCBusiness.findById(dto);
                dto.setSinRef(ivStocksCCBusiness.calcularSinReferencia(dto));
                dto.setLibre(ivStocksCCBusiness.calcularLibres(dto));
                dto.setAsignados(ivStocksCCBusiness.calcularAsignados(dto));
                dto.setTotal(ivStocksCCBusiness.calcularTotal(dto));
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        } else {
            dto = new IVStocksCCDTO();
        }
    }

    private IVStocksCCDTO processRequest() {
        IVStocksCCDTO item = null;
        String sid = null;

        try {
            sid = JSFUtils.instance.getParameter(AttributeEnum.ID_ALMACEN.name().toLowerCase());
            if (!StringUtils.isBlank(sid)) {
                item = new IVStocksCCDTO();
                item.setAlmacen(new IVAlmacenCCDTO());
                item.getAlmacen().setId(Long.parseLong(sid));

                sid = JSFUtils.instance.getParameter(AttributeEnum.ID_ARTICULO.name().toLowerCase());
                if (!StringUtils.isBlank(sid)) {
                    item.setArticulo(new IVArticulosCCDTO());
                    item.getArticulo().setId(Long.parseLong(sid));
                } else {
                    item = null;
                }
            }
        } catch (Exception ex) {
            item = null;
        }

        return item;
    }

    public String update() {
        try {
            ivStocksCCBusiness.modify(dto);
            return JSFOutCome.MENU_CC_VI_STOCK_MANAGER.name();
        } catch (BusinessException e) {
            // Error de sistema
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            // Error de sistema
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
        return null;
    }

    public String volver() {
        return StaticRed.BUSCAR_STOCK + StaticRed.JSF_STATIC_REDIRECT;
    }

    /**
     * @return the ivStocksCCBusiness
     */
    public IIVStocksCCBusiness getIvStocksCCBusiness() {
        return ivStocksCCBusiness;
    }

    /**
     * @param ivStocksCCBusiness
     *            the ivStocksCCBusiness to set
     */
    public void setIvStocksCCBusiness(IIVStocksCCBusiness ivStocksCCBusiness) {
        this.ivStocksCCBusiness = ivStocksCCBusiness;
    }

    /**
     * @return the dto
     */
    public IVStocksCCDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(IVStocksCCDTO dto) {
        this.dto = dto;
    }

}
