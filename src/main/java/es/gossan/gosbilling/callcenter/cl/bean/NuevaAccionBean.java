package es.gossan.gosbilling.callcenter.cl.bean;

import java.util.ArrayList;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.callcenter.cl.business.IAccionAsignacionesCLBusiness;
import es.gossan.gosbilling.callcenter.cl.dto.AccionAsignacionesCLDTO;
import es.gossan.gosbilling.callcenter.cl.dto.AccionCLDTO;
import es.gossan.gosbilling.callcenter.cl.dto.AsistenteCLDTO;
import es.gossan.gosbilling.callcenter.cl.dto.PantallaCLDTO;
import es.gossan.gosbilling.param.sp.business.IAsignacionesSPBusiness;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;

public class NuevaAccionBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 4508926253453249905L;
    private static final Logger logger = Logger.getLogger(NuevaAccionBean.class);

    private NuevaPantallaBean nuevaPantallaBean;
    private IAsignacionesSPBusiness asignacionesSPBusiness;
    private IAccionAsignacionesCLBusiness accionAsignacionesCLBusiness;

    private AccionCLDTO accion;
    private boolean editAction = false;
    private CallBackAction cba;
    private String update;
    private List<AsignacionesSPDTO> asignaciones;
    private AsignacionesSPDTO[] asigSelected;

    @Override
    public void init() {
        accion = new AccionCLDTO();// evitar null al renderizar la pantalla
        accion.setIndTexto(0);

        try {
            asignaciones = asignacionesSPBusiness.findAll(null);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void abrirDialog(CallBackAction cba, PantallaCLDTO pantalla, AccionCLDTO accion, String update) {
        List<AsignacionesSPDTO> elist = new ArrayList<AsignacionesSPDTO>();

        this.cba = cba;

        if (accion == null) {
            this.accion = new AccionCLDTO();
            this.accion.setIndTexto(0);
            this.accion.setPantallaCLDTO(pantalla);
        } else {
            this.accion = accion;
        }

        if (this.accion.getAsignaciones() != null && !this.accion.getAsignaciones().isEmpty()) {
            for (AccionAsignacionesCLDTO item : this.accion.getAsignaciones()) {
                elist.add(new AsignacionesSPDTO(item.getCodAsignacion()));
            }
        }

        asigSelected = elist.toArray(new AsignacionesSPDTO[] {});

        this.update = update;
        this.editAction = true;
    }

    public void asociarPantalla(ActionEvent evt) {
        nuevaPantallaBean.abrirDialog(new CallBackAction() {
            @Override
            public void action() {
                accion.setSiguientePantalla(nuevaPantallaBean.getSiguientePantalla());
            }
        }, new AsistenteCLDTO(accion.getPantallaCLDTO().getCodAsistente()), accion.getPantallaCLDTO(), ":formEditarPantalla:updateSigPantalla");
    }

    public void cerrar(ActionEvent evt) {
        editAction = false;
    }

    public void guardar(ActionEvent evt) {
        List<AccionAsignacionesCLDTO> accionAsignaciones = new ArrayList<AccionAsignacionesCLDTO>();

        if (StringUtils.isBlank(accion.getTxtNombre())) {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.BUSINESS_PANTALLA_ASISTENTE_VAL_ACTION_NAME)));
        } else {

            if (this.asigSelected != null && this.asigSelected.length > 0) {
                for (AsignacionesSPDTO item : asigSelected) {
                    accionAsignaciones.add(new AccionAsignacionesCLDTO(null, item.getId()));
                }

                accion.setAsignaciones(accionAsignaciones);
            } else {
                accion.setAsignaciones(null);
            }

            editAction = false;
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
            if (cba != null) {
                cba.action();
            }
        }
    }

    /**
     * @return the nuevaPantallaBean
     */
    public final NuevaPantallaBean getNuevaPantallaBean() {
        return nuevaPantallaBean;
    }

    /**
     * @param nuevaPantallaBean
     *            the nuevaPantallaBean to set
     */
    public final void setNuevaPantallaBean(NuevaPantallaBean nuevaPantallaBean) {
        this.nuevaPantallaBean = nuevaPantallaBean;
    }

    /**
     * @return the accion
     */
    public final AccionCLDTO getAccion() {
        return accion;
    }

    /**
     * @param accion
     *            the accion to set
     */
    public final void setAccion(AccionCLDTO accion) {
        this.accion = accion;
    }

    /**
     * @return the editAction
     */
    public final boolean isEditAction() {
        return editAction;
    }

    /**
     * @param editAction
     *            the editAction to set
     */
    public final void setEditAction(boolean editAction) {
        this.editAction = editAction;
    }

    /**
     * @return the update
     */
    public final String getUpdate() {
        return update;
    }

    /**
     * @param update
     *            the update to set
     */
    public final void setUpdate(String update) {
        this.update = update;
    }

    public final List<AsignacionesSPDTO> getAsignaciones() {
        return asignaciones;
    }

    public final AsignacionesSPDTO[] getAsigSelected() {
        return asigSelected;
    }

    public final void setAsignaciones(List<AsignacionesSPDTO> asignaciones) {
        this.asignaciones = asignaciones;
    }

    public final void setAsigSelected(AsignacionesSPDTO[] asigSelected) {
        this.asigSelected = asigSelected;
    }

    public final IAsignacionesSPBusiness getAsignacionesSPBusiness() {
        return asignacionesSPBusiness;
    }

    public final void setAsignacionesSPBusiness(IAsignacionesSPBusiness asignacionesSPBusiness) {
        this.asignacionesSPBusiness = asignacionesSPBusiness;
    }

    public final IAccionAsignacionesCLBusiness getAccionAsignacionesCLBusiness() {
        return accionAsignacionesCLBusiness;
    }

    public final void setAccionAsignacionesCLBusiness(IAccionAsignacionesCLBusiness accionAsignacionesCLBusiness) {
        this.accionAsignacionesCLBusiness = accionAsignacionesCLBusiness;
    }
}
