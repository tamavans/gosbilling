package es.gossan.gosbilling.comunicaciones.bean;

import java.util.ArrayList;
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
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comunicaciones.business.IComunicacionesBusiness;

public class ComunicacionesBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -598993218212762298L;

    private static final Logger logger = Logger.getLogger(ComunicacionesBean.class);

    private IComunicacionesBusiness comunicacionesBusiness;

    private ProcesoAvanazarIncidencia procesoAvanazarIncidencia;

    private List<SelectItem> list = null;
    private Integer value;
    private String outcome = null; // controla la redirección de los procesos.

    public ComunicacionesBean() {
    }

    @Override
    public void init() {
        list = new ArrayList<SelectItem>();
        for (ProcesosComunicacionEnum p : ProcesosComunicacionEnum.values()) {
            list.add(new SelectItem(p.ordinal(), p.getLabel()));
        }
    }

    public void ejecutar(ActionEvent evt) {
        if (value != null) {
            switch (ProcesosComunicacionEnum.inverse(value)) {
                case PROCESO_GEN_ALARMA_DEVOLUCIONES:
                    ejecutarProcesoGenAvisoDevBanc();
                    break;
                case PROCESO_AVANZAR_INCIDENCIAS:
                    procesoAvanazarIncidencia.abrir();
                    break;

                default:
                    break;
            }
        }
    }

    // Metodos de procesos:...

    /**
     * Genera los avisos y si no hay error redirecciona al panlla de avisos pendientes
     */
    private void ejecutarProcesoGenAvisoDevBanc() {
        outcome = null;
        try {
            comunicacionesBusiness.generarComunicacionesDevoluciones();
            outcome = StaticRed.MOSTRAR_AVISOS_PDTE_ENVIO + "?faces-redirect=true&amp;";
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public String redireccionar() {
        return outcome;
    }

    /**
     * @return the list
     */
    public List<SelectItem> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<SelectItem> list) {
        this.list = list;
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
     * @return the value
     */
    public Integer getValue() {
        return value;
    }

    /**
     * @param value
     *            the value to set
     */
    public void setValue(Integer value) {
        this.value = value;
    }

    /**
     * @return the procesoAvanazarIncidencia
     */
    public ProcesoAvanazarIncidencia getProcesoAvanazarIncidencia() {
        return procesoAvanazarIncidencia;
    }

    /**
     * @param procesoAvanazarIncidencia
     *            the procesoAvanazarIncidencia to set
     */
    public void setProcesoAvanazarIncidencia(ProcesoAvanazarIncidencia procesoAvanazarIncidencia) {
        this.procesoAvanazarIncidencia = procesoAvanazarIncidencia;
    }

}
