package es.gossan.gosbilling.home.bean;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import java.time.LocalDate;
import java.time.ZoneId;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.versiones.business.IVersionesBusiness;
import es.gossan.gosbilling.versiones.dto.VersionesDTO;

public class HomeBean extends BasicBean {

    private static final long serialVersionUID = -3777665817129536737L;

    private static Logger logger = Logger.getLogger(HomeBean.class);

    private IParamGSBusiness paramGSBusiness;

    private IVersionesBusiness versionesBusiness;

    private boolean mostrarIncidencias = true;

    private VersionesDTO lastVersion;

    @Override
    public void init() {
        try {
            lastVersion = versionesBusiness.getLastVersion();
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.HOME_INCIDENCIAS_MOSTRAR);
            if (param != null)
                mostrarIncidencias = Integer.parseInt(param.getValor()) == 1;
        } catch (BusinessInternalException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public boolean isMostrarIncidencias() {
        return mostrarIncidencias;
    }

    public boolean mostrarNuevaVersion() {
        LocalDate fechaVersion = lastVersion.getFecDesde().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return LocalDate.now().isBefore(fechaVersion.plusDays(5));
    }

    public String getTextoNuevaVersion() {
        return UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_NUEVA_VERSION, lastVersion.getVersion());
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setVersionesBusiness(IVersionesBusiness versionesBusiness) {
        this.versionesBusiness = versionesBusiness;
    }
}
