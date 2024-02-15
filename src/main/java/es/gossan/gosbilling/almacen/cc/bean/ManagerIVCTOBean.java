package es.gossan.gosbilling.almacen.cc.bean;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.almacen.cc.business.IIVCTOCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVCTOModeloCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOModeloCCDTO;
import es.gossan.gosbilling.direccion.cc.business.ICallCallesCCBusiness;
import es.gossan.gosbilling.direccion.cc.dto.CallCallesCCDTO;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.direccion.ge.business.ILocalidadGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

public class ManagerIVCTOBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 647757001631967413L;
    private static final String COMODINLIKE = "%";
    private static final Logger logger = Logger.getLogger(ManagerIVCTOBean.class);

    private ICallCallesCCBusiness callCallesCCBusiness;
    private ILocalidadGEBusiness localidadGEBusiness;
    private IIVCTOModeloCCBusiness ivCTOModeloCCBusiness;
    private IIVCTOCCBusiness ivCTOCCBusiness;

    private List<IVCTOCCDTO> list;
    private IVCTOCCDTO filter;
    private IVCTOCCDTO selected;
    private List<SelectItem> modelos = null;

    @Override
    public void init() {
        filter = new IVCTOCCDTO();
        filter.setDireccion(new DireccionCCDTO());
        filter.getDireccion().setLocalidad(new LocalidadGEDTO());
        filter.setModelo(new IVCTOModeloCCDTO());
        list = null;

        try {
            modelos = UtilsEnum.instance.parser2SelectItem(ivCTOModeloCCBusiness.findAll(null));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    public void search() {
        try {

            IVCTOCCDTO auxFilter = new IVCTOCCDTO();
            auxFilter.setDireccion(new DireccionCCDTO());
            auxFilter.getDireccion().setLocalidad(filter.getDireccion().getLocalidad());
            auxFilter.setModelo(filter.getModelo());
            if (!StringUtils.isBlank(filter.getTxtReferencia()))
                auxFilter.setTxtReferencia(COMODINLIKE + filter.getTxtReferencia() + COMODINLIKE);
            if (!StringUtils.isBlank(filter.getDireccion().getTxtCalle()))
                auxFilter.getDireccion().setTxtCalle(COMODINLIKE + filter.getDireccion().getTxtCalle() + COMODINLIKE);
            list = ivCTOCCBusiness.find(auxFilter);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public String altaCTO() {
        return StaticRed.ALTA_CTO + StaticRed.JSF_STATIC_REDIRECT;
    }

    public String getionarPuertosCTO() {
        if (selected != null)
            return StaticRed.GESTION_LISTADO_CTO + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "=" + selected.getId();
        return null;
    }

    public String modifyCTO() {
        if (selected != null)
            return StaticRed.ALTA_CTO + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "=" + selected.getId();
        return null;
    }

    public void delete() {
        if (selected != null)
            try {
                ivCTOCCBusiness.delete(selected);
                list.remove(selected);
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
            }
    }

    public List<LocalidadGEDTO> completeTown(String query) {
        List<LocalidadGEDTO> results = null;

        try {
            LocalidadGEDTO filtro = new LocalidadGEDTO();
            if (!StringUtils.isBlank(query)) {
                filtro.setName(UtilsEnum.instance.comodinUnico(query + COMODINLIKE));
            }
            results = localidadGEBusiness.obtenerCombo(filtro);
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
        }

        return results;
    }

    public List<String> completeStreet(String query) {
        List<String> results = null;

        try {
            if (!StringUtils.isBlank(query)) {
                results = new ArrayList<>();
                List<CallCallesCCDTO> elist = callCallesCCBusiness.find(new CallCallesCCDTO(UtilsEnum.instance.comodinUnico(query + COMODINLIKE)));
                if (elist != null && !elist.isEmpty()) {
                    for (CallCallesCCDTO item : elist) {
                        results.add(item.getName());
                    }
                }
            }
        } catch (BusinessException | RuleException be) {
            logger.error(be.getMessage(), be);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
        }

        return results;
    }

    public ICallCallesCCBusiness getCallCallesCCBusiness() {
        return callCallesCCBusiness;
    }

    public void setCallCallesCCBusiness(ICallCallesCCBusiness callCallesCCBusiness) {
        this.callCallesCCBusiness = callCallesCCBusiness;
    }

    public ILocalidadGEBusiness getLocalidadGEBusiness() {
        return localidadGEBusiness;
    }

    public void setLocalidadGEBusiness(ILocalidadGEBusiness localidadGEBusiness) {
        this.localidadGEBusiness = localidadGEBusiness;
    }

    public List<IVCTOCCDTO> getList() {
        return list;
    }

    public void setList(List<IVCTOCCDTO> list) {
        this.list = list;
    }

    public IVCTOCCDTO getFilter() {
        return filter;
    }

    public void setFilter(IVCTOCCDTO filter) {
        this.filter = filter;
    }

    public IVCTOCCDTO getSelected() {
        return selected;
    }

    public void setSelected(IVCTOCCDTO selected) {
        this.selected = selected;
    }

    public List<SelectItem> getModelos() {
        return modelos;
    }

    public void setModelos(List<SelectItem> modelos) {
        this.modelos = modelos;
    }

    public IIVCTOModeloCCBusiness getIvCTOModeloCCBusiness() {
        return ivCTOModeloCCBusiness;
    }

    public void setIvCTOModeloCCBusiness(IIVCTOModeloCCBusiness ivCTOModeloCCBusiness) {
        this.ivCTOModeloCCBusiness = ivCTOModeloCCBusiness;
    }

    public IIVCTOCCBusiness getIvCTOCCBusiness() {
        return ivCTOCCBusiness;
    }

    public void setIvCTOCCBusiness(IIVCTOCCBusiness ivCTOCCBusiness) {
        this.ivCTOCCBusiness = ivCTOCCBusiness;
    }

}
