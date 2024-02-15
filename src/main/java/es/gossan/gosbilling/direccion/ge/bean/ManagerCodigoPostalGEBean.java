package es.gossan.gosbilling.direccion.ge.bean;

import java.util.List;

import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.direccion.ge.business.ICodigoPostalGEBusiness;
import es.gossan.gosbilling.direccion.ge.business.ILocalidadGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.CodigoPostalGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.provision.pr.business.IFelixPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.FelixPRDTO;

public class ManagerCodigoPostalGEBean extends CRUDBean<CodigoPostalGEDTO, ICodigoPostalGEBusiness> {

    /**
     * 
     */
    private static final long serialVersionUID = 716784194948370142L;
    private static final Logger log = Logger.getLogger(ManagerCodigoPostalGEBean.class);

    private IFelixPRBusiness felixPRBusiness;
    private ILocalidadGEBusiness localidadGEBusiness;

    private List<SelectItem> listFelix;
    private List<CodigoPostalGEDTO> filters;

    private LocalidadGEDTO localidad;

    @Override
    public void init() {
        try {
            localidad = localidadGEBusiness
                    .findById(new LocalidadGEDTO(Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_LOCALIDAD.name().toLowerCase()))));

            listFelix = UtilsEnum.instance.parser2SelectItem(felixPRBusiness.findAll(new FelixPRDTO()));

            CodigoPostalGEDTO codigoPostal = new CodigoPostalGEDTO();

            codigoPostal.setLocalidadGEDTO(localidad);

            super.setCriteria(codigoPostal);
        } catch (NumberFormatException | BusinessException | RuleException e) {
            log.error(e.getMessage(), e);
        }

        reset();
        find();
    }

    public void clean(ActionEvent event) {
        FormReset.instance.cleanFields(event);
        reset();
    }

    @Override
    public void success(OPERATIONS ope) {
        switch (ope) {
            case SAVE:
            case UPDATE:
            case DELETE:
                reset();
                find();
                break;

            default:
                break;
        }
    }

    private void reset() {
        super.setDto(new CodigoPostalGEDTO());
        super.getDto().setLocalidadGEDTO(localidad);
        super.getDto().setFelixPRDTO(new FelixPRDTO());
    }

    @Override
    public void fail(OPERATIONS ope) {
    }

    public void prepareModify() {
        if (super.getSelected() != null) {

            super.getSelected().setId(1l);

            if (super.getSelected().getFelixPRDTO() == null) {
                super.getSelected().setFelixPRDTO(new FelixPRDTO());
            }

            super.setDto(super.getSelected());
            super.setSelected(null);
        }
    }

    public String volver() {
        return StaticRed.EDITAR_LOCALIDAD + StaticRed.JSF_STATIC_REDIRECT;
    }

    @Override
    public Logger getLogger() {
        return log;
    }

    public void setFelixPRBusiness(IFelixPRBusiness felixPRBusiness) {
        this.felixPRBusiness = felixPRBusiness;
    }

    public void setLocalidadGEBusiness(ILocalidadGEBusiness localidadGEBusiness) {
        this.localidadGEBusiness = localidadGEBusiness;
    }

    public List<SelectItem> getListFelix() {
        return listFelix;
    }

    public void setListFelix(List<SelectItem> listFelix) {
        this.listFelix = listFelix;
    }

    public List<CodigoPostalGEDTO> getFilters() {
        return filters;
    }

    public void setFilters(List<CodigoPostalGEDTO> filters) {
        this.filters = filters;
    }

    public LocalidadGEDTO getLocalidad() {
        return localidad;
    }

    public void setLocalidad(LocalidadGEDTO localidad) {
        this.localidad = localidad;
    }
}
