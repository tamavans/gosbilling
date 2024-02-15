package es.gossan.gosbilling.comunicaciones.bean;

import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comunicaciones.business.IComunicacionesBusiness;
import es.gossan.gosbilling.comunicaciones.dto.ComunicacionesDTO;
import es.gossan.gosbilling.param.sp.business.ITrabajosSPBusiness;

public class ProcesoAvanazarIncidencia extends BasicBean {

    /**
     * serial uid
     * 
     */
    private static final long serialVersionUID = 4900621269279009732L;
    private static Logger logger = Logger.getLogger(ProcesoAvanazarIncidencia.class);

    private IComunicacionesBusiness comunicacionesBusiness;
    private ITrabajosSPBusiness trabajosSPBusiness;

    private List<SelectItem> trabajos;
    private ComunicacionesDTO dto = null;
    private boolean resultado = false;
    private boolean visible = false;
    private String info = "";

    @Override
    public void init() {
        try {
            resultado = false;
            dto = new ComunicacionesDTO();
            trabajos = UtilsEnum.instance.parser2SelectItem(trabajosSPBusiness.findAll(null));
        } catch (BusinessException e) {
            dto = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            dto = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void ejecutar(ActionEvent evt) {
        try {
            if (dto.getNumdias() == null || dto.getNumdias() <= 0) {
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_AVANZAR_INCIDENCIAS_VALIDAR)));
            } else {
                long contador = 0;
                contador = comunicacionesBusiness.avanzarIncidenciasEnBloque(dto);
                resultado = true;
                info = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_AVANZAR_INCIDENCIAS_INFO,
                        String.valueOf(contador));
            }
        } catch (BusinessException e) {
            dto = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void abrir() {
        this.visible = true;
        this.resultado = false;
        this.info = "";
        this.dto = new ComunicacionesDTO();
    }

    public void cerrar(ActionEvent evt) {
        this.visible = false;
        this.resultado = true;
    }

    /**
     * @return the comunicacionesBusiness
     */
    public IComunicacionesBusiness getComunicacionesBusiness() {
        return comunicacionesBusiness;
    }

    /**
     * @param comunicacionesBusiness
     *            the comunicacionesBusiness to set
     */
    public void setComunicacionesBusiness(IComunicacionesBusiness comunicacionesBusiness) {
        this.comunicacionesBusiness = comunicacionesBusiness;
    }

    /**
     * @return the trabajosSPBusiness
     */
    public ITrabajosSPBusiness getTrabajosSPBusiness() {
        return trabajosSPBusiness;
    }

    /**
     * @param trabajosSPBusiness
     *            the trabajosSPBusiness to set
     */
    public void setTrabajosSPBusiness(ITrabajosSPBusiness trabajosSPBusiness) {
        this.trabajosSPBusiness = trabajosSPBusiness;
    }

    /**
     * @return the trabajos
     */
    public List<SelectItem> getTrabajos() {
        return trabajos;
    }

    /**
     * @param trabajos
     *            the trabajos to set
     */
    public void setTrabajos(List<SelectItem> trabajos) {
        this.trabajos = trabajos;
    }

    /**
     * @return the dto
     */
    public ComunicacionesDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(ComunicacionesDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the resultado
     */
    public boolean isResultado() {
        return resultado;
    }

    /**
     * @param resultado
     *            the resultado to set
     */
    public void setResultado(boolean resultado) {
        this.resultado = resultado;
    }

    /**
     * @return the info
     */
    public String getInfo() {
        return info;
    }

    /**
     * @param info
     *            the info to set
     */
    public void setInfo(String info) {
        this.info = info;
    }

    /**
     * @return the visible
     */
    public boolean isVisible() {
        return visible;
    }

    /**
     * @param visible
     *            the visible to set
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

}
