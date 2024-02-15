package es.gossan.gosbilling.integration.alea.felix.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.alea.felix.rest.dto.ProductPackageTemplateDTO;
import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.WrapperDTO;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.integration.alea.felix.business.IAleaBusiness;
import es.gossan.gosbilling.provision.pr.business.IFelixTemplatePRBusiness;
import es.gossan.gosbilling.provision.pr.dto.FelixTemplatePRDTO;

public class ManagerFelixTemplateBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 129706323913287308L;
    private static final Logger logger = Logger.getLogger(ManagerFelixTemplateBean.class);

    private IAleaBusiness aleaBusiness;
    private IFelixTemplatePRBusiness felixTemplatePRBusiness;

    private List<WrapperDTO<FelixTemplatePRDTO, Boolean>> list = null;

    @Override
    public void init() {
        list = new ArrayList<>();
        Map<Long, WrapperDTO<FelixTemplatePRDTO, Boolean>> mapCache = new HashMap<>();
        try {
            aleaBusiness.configure(new ClienteCCDTO(-9999999l)); 
            // se cogen los paquetes de la configuración por defecto, ponemos un cliente que no
                                                                 // exista
            List<ProductPackageTemplateDTO> templates = aleaBusiness.obtenerProductPackageTemplate();
            WrapperDTO<FelixTemplatePRDTO, Boolean> wdto = null;
            if (templates != null && !templates.isEmpty()) {
                for (ProductPackageTemplateDTO t : templates) {
                    wdto = new WrapperDTO<FelixTemplatePRDTO, Boolean>(new FelixTemplatePRDTO(new Long(t.getId()), t.getLabel()), Boolean.FALSE);
                    list.add(wdto);
                    mapCache.put(wdto.getDto().getId(), wdto);
                }
            }
            if (list != null && !list.isEmpty()) {
                List<FelixTemplatePRDTO> elist = felixTemplatePRBusiness.findAll(null);
                if (elist != null) {
                    for (FelixTemplatePRDTO ft : elist) {
                        wdto = mapCache.get(ft.getId());
                        if (wdto != null) {
                            wdto.getDto().setGossanName(ft.getGossanName());
                            wdto.setValue(Boolean.TRUE);
                        }
                    }
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(e.getMessage(), e.getArgs())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

    }

    public String save() {
        String outcome = null;
        FacesContext fc = FacesContext.getCurrentInstance();
        if (list != null && !list.isEmpty()) {
            List<FelixTemplatePRDTO> outbox = new ArrayList<>();
            for (WrapperDTO<FelixTemplatePRDTO, Boolean> w : list) {
                if (Boolean.TRUE.equals(w.getValue())) {
                    outbox.add(w.getDto());
                }
            }
            try {
                felixTemplatePRBusiness.saveAll(outbox);
                fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                outcome = StaticRed.HOME + StaticRed.JSF_STATIC_REDIRECT;
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(e.getMessage(), e.getArgs())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
        return outcome;
    }

    public IAleaBusiness getAleaBusiness() {
        return aleaBusiness;
    }

    public void setAleaBusiness(IAleaBusiness aleaBusiness) {
        this.aleaBusiness = aleaBusiness;
    }

    public IFelixTemplatePRBusiness getFelixTemplatePRBusiness() {
        return felixTemplatePRBusiness;
    }

    public void setFelixTemplatePRBusiness(IFelixTemplatePRBusiness felixTemplatePRBusiness) {
        this.felixTemplatePRBusiness = felixTemplatePRBusiness;
    }

    public List<WrapperDTO<FelixTemplatePRDTO, Boolean>> getList() {
        return list;
    }

    public void setList(List<WrapperDTO<FelixTemplatePRDTO, Boolean>> list) {
        this.list = list;
    }

}
