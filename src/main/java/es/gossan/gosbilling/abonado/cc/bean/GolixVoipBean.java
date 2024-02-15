package es.gossan.gosbilling.abonado.cc.bean;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.integration.alea.golix.business.IGolixBusiness;
import es.gossan.it.golix.client.model.ConfigurationVoIpDTO;
import es.gossan.it.golix.client.model.DialContextDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public final class GolixVoipBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -4605453962979739096L;

    private static Logger logger = Logger.getLogger(GolixVoipBean.class);

    private IGolixBusiness golixBusiness;

    private List<DialContextDTO> listDialContext;
    private ConfigurationVoIpDTO configurationVoIp;

    private GolixVoipBean() {

    }

    @Override
    public void init() {
        try {
            listDialContext = golixBusiness.felixDialConext();
            configurationVoIp = golixBusiness.configurationVoIp();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void setGolixBusiness(IGolixBusiness golixBusiness) {
        this.golixBusiness = golixBusiness;
    }

    public List<DialContextDTO> getListDialContext() {
        return listDialContext;
    }

    public void setListDialContext(List<DialContextDTO> listDialContext) {
        this.listDialContext = listDialContext;
    }

    public ConfigurationVoIpDTO getConfigurationVoIp() {
        return configurationVoIp;
    }

    public void setConfigurationVoIp(ConfigurationVoIpDTO configurationVoIp) {
        this.configurationVoIp = configurationVoIp;
    }
}
