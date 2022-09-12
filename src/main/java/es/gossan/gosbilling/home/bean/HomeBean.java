package es.gossan.gosbilling.home.bean;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class HomeBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -3777665817129536737L;

    private static Logger logger = Logger.getLogger(HomeBean.class);

    private IParamGSBusiness paramGSBusiness;

    private boolean mostrarIncidencias = true;

    @Override
    public void init() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.HOME_INCIDENCIAS_MOSTRAR);
            if (param != null)
                mostrarIncidencias = Integer.parseInt(param.getValor()) == 1;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public boolean isMostrarIncidencias() {
        return mostrarIncidencias;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
