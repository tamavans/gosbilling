package es.gossan.gosbilling.ge.bean;

import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.ge.business.IBancosGEBusiness;
import es.gossan.gosbilling.ge.dto.BancosGEDTO;

public class ManagerBancosBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -5743517620523590230L;

    private static final Logger logger = Logger.getLogger(ManagerBancosBean.class);

    private IBancosGEBusiness bancosGEBusiness;

    private List<BancosGEDTO> list;
    private BancosGEDTO dto;
    private BancosGEDTO selected;

    private boolean popupEdicion = false;

    @Override
    public void init() {
        dto = new BancosGEDTO();
        selected = null;
        popupEdicion = false;

        try {
            list = bancosGEBusiness.findAll(null);
        } catch (RuleException re) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, re.getMessage()));
            logger.debug(re.getMessage(), re);
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
        }
    }

    public void delete(ActionEvent evt) {
        if (selected != null) {
            try {
                bancosGEBusiness.delete(selected);
                list.remove(selected);
                selected = null;
            } catch (RuleException re) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, re.getMessage()));
                logger.debug(re.getMessage(), re);
            } catch (BusinessException be) {
                logger.error(be.getMessage(), be);
            }
        }
    }

    public void guardar(ActionEvent evt) {
        boolean encontrado = false;
        BancosGEDTO original = null;
        if (list != null && !list.isEmpty()) {
            for (BancosGEDTO item : list) {
                if (StringUtils.equalsIgnoreCase(item.getCodBanco(), dto.getCodBanco())) {
                    original = item;
                    encontrado = true;
                    break;
                }
            }
        }
        if (selected != null || !encontrado) {
            try {
                if (!encontrado) {
                    bancosGEBusiness.create(dto);
                    list.add(dto);
                } else {
                    bancosGEBusiness.modify(dto);
                    try {
                        BeanUtils.copyProperties(original, dto);
                    } catch (Exception e) {
                        logger.error(e.getMessage(), e);
                    }
                    selected = null;

                }
                dto = new BancosGEDTO();
                popupEdicion = false;
            } catch (RuleException re) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, re.getMessage()));
                logger.debug(re.getMessage(), re);
            } catch (BusinessException be) {
                logger.error(be.getMessage(), be);
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.BUSINESS_BANCO_GE_CODIGO_REPETIDO)));
        }
    }

    public void cerrar() {
        popupEdicion = false;
    }

    public void prepareAlta(ActionEvent evt) {
        popupEdicion = true;
        dto = new BancosGEDTO();
        selected = null;
    }

    public void prepareEditar(ActionEvent evt) {
        if (selected != null) {
            dto = new BancosGEDTO();
            // copiamos xq es más rápido que clonar, todos los atrib son primitivos si se añden objetos complejos hacer clone !
            try {
                BeanUtils.copyProperties(dto, selected);
                popupEdicion = true;
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    /**
     * @return the bancosGEBusiness
     */
    public final IBancosGEBusiness getBancosGEBusiness() {
        return bancosGEBusiness;
    }

    /**
     * @param bancosGEBusiness
     *            the bancosGEBusiness to set
     */
    public final void setBancosGEBusiness(IBancosGEBusiness bancosGEBusiness) {
        this.bancosGEBusiness = bancosGEBusiness;
    }

    /**
     * @return the list
     */
    public final List<BancosGEDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public final void setList(List<BancosGEDTO> list) {
        this.list = list;
    }

    /**
     * @return the dto
     */
    public final BancosGEDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public final void setDto(BancosGEDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the selected
     */
    public final BancosGEDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public final void setSelected(BancosGEDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the popupEdicion
     */
    public final boolean isPopupEdicion() {
        return popupEdicion;
    }

    /**
     * @param popupEdicion
     *            the popupEdicion to set
     */
    public final void setPopupEdicion(boolean popupEdicion) {
        this.popupEdicion = popupEdicion;
    }

}
