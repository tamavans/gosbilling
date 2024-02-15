package es.gossan.gosbilling.callcenter.cl.bean;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.callcenter.cl.business.IBlackListCLBusiness;
import es.gossan.gosbilling.callcenter.cl.dto.BlackListCLDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public class ManagerBlackList extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4241927767966948516L;
    private static final Logger logger = Logger.getLogger(ManagerBlackList.class);

    private IBlackListCLBusiness blackListCLBusiness;

    private BlackListCLDTO selected;
    private List<BlackListCLDTO> list;
    private BlackListCLDTO filter = new BlackListCLDTO();

    public void init() {
        try {
            list = blackListCLBusiness.findAll(null);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void delete() {
        try {
            blackListCLBusiness.delete(selected);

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

    public String nuevaEntrada() {
        return StaticRed.CALL_CENTER_EDITAR_LISTA_NEGRA + StaticRed.JSF_STATIC_REDIRECT;
    }

    public String editar() {
        return StaticRed.CALL_CENTER_EDITAR_LISTA_NEGRA + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                + String.valueOf(selected.getId());
    }

    public void search() {
        BlackListCLDTO auxFilter = new BlackListCLDTO();

        try {
            if (filter.getTxtNombre() != null) {
                auxFilter.setTxtNombre("%" + filter.getTxtNombre() + "%");
            }

            if (filter.getTxtApellidos() != null) {
                auxFilter.setTxtApellidos("%" + filter.getTxtApellidos() + "%");
            }

            if (filter.getTxtIdentificadorFiscal() != null) {
                auxFilter.setTxtIdentificadorFiscal("%" + filter.getTxtIdentificadorFiscal() + "%");
            }

            list = blackListCLBusiness.find(auxFilter);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void clean() {
        filter = new BlackListCLDTO();

        try {
            list = blackListCLBusiness.findAll(null);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    /**
     * @return the selected
     */
    public final BlackListCLDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public final void setSelected(BlackListCLDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the list
     */
    public final List<BlackListCLDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public final void setList(List<BlackListCLDTO> list) {
        this.list = list;
    }

    public BlackListCLDTO getFilter() {
        return filter;
    }

    public void setFilter(BlackListCLDTO filter) {
        this.filter = filter;
    }

    public final IBlackListCLBusiness getBlackListCLBusiness() {
        return blackListCLBusiness;
    }

    public final void setBlackListCLBusiness(IBlackListCLBusiness blackListCLBusiness) {
        this.blackListCLBusiness = blackListCLBusiness;
    }
}
