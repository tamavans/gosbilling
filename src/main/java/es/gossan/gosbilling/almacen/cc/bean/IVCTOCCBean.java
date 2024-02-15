package es.gossan.gosbilling.almacen.cc.bean;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.almacen.cc.business.IIVCTOCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVCTOModeloCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVCTOTipoInstalacionCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOModeloCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOTipoInstalacionCCDTO;
import es.gossan.gosbilling.direccion.cc.bean.ListenerDireccionCC;
import es.gossan.gosbilling.direccion.cc.bean.ManagerDireccionCCBean;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

public class IVCTOCCBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 647757001631967413L;
    private static final Logger logger = Logger.getLogger(IVCTOCCBean.class);

    private IIVCTOModeloCCBusiness ivCTOModeloCCBusiness;
    private IIVCTOTipoInstalacionCCBusiness ivCTOTipoInstalacionCCBusiness;
    private IIVCTOCCBusiness ivCTOCCBusiness;
    private ManagerDireccionCCBean managerDireccionCC;

    private IVCTOCCDTO dto;
    private List<SelectItem> modelos = null;
    private List<SelectItem> tiposInstalacion = null;
    private boolean mode = true;

    @Override
    public void init() {
        dto = new IVCTOCCDTO();
        dto.setModelo(new IVCTOModeloCCDTO());
        dto.setTipoInstalacion(new IVCTOTipoInstalacionCCDTO());
        dto.setDireccion(new DireccionCCDTO());
        String sid = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        if (!StringUtils.isBlank(sid)) {
            try {
                dto.setId(Long.parseLong(sid));
                dto = ivCTOCCBusiness.findById(dto);
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }
        mode = dto.getId() == null;
        try {
            modelos = UtilsEnum.instance.parser2SelectItem(ivCTOModeloCCBusiness.findAll(null));
            tiposInstalacion = UtilsEnum.instance.parser2SelectItem(ivCTOTipoInstalacionCCBusiness.findAll(null));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }

        managerDireccionCC.setNotificacionDirecta(new ListenerDireccionCC() {

            @Override
            public void guardarDireccion(DireccionCCDTO dir) {
                dto.setDireccion(dir);
            }

            @Override
            public long getIDBean() {
                return IVCTOCCBean.serialVersionUID;
            }
        });

    }

    public String save() {
        String outcome = null;
        try {
            if (mode) { // Alta
                ivCTOCCBusiness.create(dto);
            } else {
                ivCTOCCBusiness.modify(dto);
            }
            outcome = StaticRed.GESTION_CTO + StaticRed.JSF_STATIC_REDIRECT;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
        return outcome;
    }

    public String volver() {
        return StaticRed.GESTION_CTO + StaticRed.JSF_STATIC_REDIRECT;
    }

    public void abrirGestorDirecciones() {

        if (dto.getDireccion() != null && dto.getDireccion().getLocalidad() != null && dto.getDireccion().getLocalidad().getId() != null) {
            dto.getDireccion().getTipoDireccion().setId(TipoDireccionEnum.PROVEEDOR.getValor());
            managerDireccionCC.inicializarDireccion(dto.getDireccion());
            managerDireccionCC.mostrar(false);
        } else {
            managerDireccionCC.getDireccion().getTipoDireccion().setId(TipoDireccionEnum.PROVEEDOR.getValor());
            managerDireccionCC.mostrar(true);
        }
    }

    public ManagerDireccionCCBean getManagerDireccionCC() {
        return managerDireccionCC;
    }

    public void setManagerDireccionCC(ManagerDireccionCCBean managerDireccionCC) {
        this.managerDireccionCC = managerDireccionCC;
    }

    public IIVCTOModeloCCBusiness getIvCTOModeloCCBusiness() {
        return ivCTOModeloCCBusiness;
    }

    public void setIvCTOModeloCCBusiness(IIVCTOModeloCCBusiness ivCTOModeloCCBusiness) {
        this.ivCTOModeloCCBusiness = ivCTOModeloCCBusiness;
    }

    public IIVCTOTipoInstalacionCCBusiness getIvCTOTipoInstalacionCCBusiness() {
        return ivCTOTipoInstalacionCCBusiness;
    }

    public void setIvCTOTipoInstalacionCCBusiness(IIVCTOTipoInstalacionCCBusiness ivCTOTipoInstalacionCCBusiness) {
        this.ivCTOTipoInstalacionCCBusiness = ivCTOTipoInstalacionCCBusiness;
    }

    public IIVCTOCCBusiness getIvCTOCCBusiness() {
        return ivCTOCCBusiness;
    }

    public void setIvCTOCCBusiness(IIVCTOCCBusiness ivCTOCCBusiness) {
        this.ivCTOCCBusiness = ivCTOCCBusiness;
    }

    public IVCTOCCDTO getDto() {
        return dto;
    }

    public void setDto(IVCTOCCDTO dto) {
        this.dto = dto;
    }

    public List<SelectItem> getModelos() {
        return modelos;
    }

    public void setModelos(List<SelectItem> modelos) {
        this.modelos = modelos;
    }

    public List<SelectItem> getTiposInstalacion() {
        return tiposInstalacion;
    }

    public void setTiposInstalacion(List<SelectItem> tiposInstalacion) {
        this.tiposInstalacion = tiposInstalacion;
    }

    public boolean isMode() {
        return mode;
    }

    public void setMode(boolean mode) {
        this.mode = mode;
    }

}
