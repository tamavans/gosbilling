package es.gossan.gosbilling.callcenter.cl.bean;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.callcenter.cl.business.IBlackListCLBusiness;
import es.gossan.gosbilling.callcenter.cl.dto.BlackListCLDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public class EditarBlackList extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2678830191127353426L;
    private static final Logger logger = Logger.getLogger(EditarBlackList.class);

    private IBlackListCLBusiness blackListCLBusiness;

    private BlackListCLDTO dto = null;

    @Override
    public void init() {
        try {
            dto = blackListCLBusiness
                    .findById(new BlackListCLDTO(Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase()))));
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            dto = new BlackListCLDTO();
        }
    }

    /**
     * TODO Crea/Edita el asistente.
     * 
     * @return
     */
    public String guardar() {
        String retorno = "";

        try {
            if (dto.getId() == null) {
                blackListCLBusiness.create(dto);
            } else {
                blackListCLBusiness.modify(dto);
            }

            retorno = StaticRed.CALL_CENTER_MANAGER_LISTA_NEGRA + StaticRed.JSF_STATIC_REDIRECT;

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

        return retorno;
    }

    public String cancelar() {
        return StaticRed.CALL_CENTER_MANAGER_LISTA_NEGRA + StaticRed.JSF_STATIC_REDIRECT;
    }

    public final IBlackListCLBusiness getBlackListCLBusiness() {
        return blackListCLBusiness;
    }

    public final void setBlackListCLBusiness(IBlackListCLBusiness blackListCLBusiness) {
        this.blackListCLBusiness = blackListCLBusiness;
    }

    /**
     * @return the dto
     */
    public final BlackListCLDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public final void setDto(BlackListCLDTO dto) {
        this.dto = dto;
    }
}
