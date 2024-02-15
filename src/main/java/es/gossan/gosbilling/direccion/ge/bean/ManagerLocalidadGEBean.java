/**
 * 
 */
package es.gossan.gosbilling.direccion.ge.bean;

import java.util.List;

import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.direccion.ge.business.ILocalidadGEBusiness;
import es.gossan.gosbilling.direccion.ge.business.IPaisGEBusiness;
import es.gossan.gosbilling.direccion.ge.business.IProvinciaGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.ProvinciaGEDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerLocalidadGEBean extends CRUDBean<LocalidadGEDTO, ILocalidadGEBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -3872130144946897896L;

    /**
     * Logger
     */
    private static final Logger log = Logger.getLogger(ManagerLocalidadGEBean.class);
    /**
     * contiene las operaciones de negocio relativas a paises
     */
    private IPaisGEBusiness paisGEBusiness;
    /**
     * contiene las operaciones de negocio relativas a paises
     */
    private IProvinciaGEBusiness provinciaGEBusiness;
    /**
     * listado de paises disponibles.
     */
    private List<SelectItem> countries;
    /**
     * listado de paises disponibles.
     */
    private List<SelectItem> provincies;

    private List<LocalidadGEDTO> filters;

    @Override
    public void init() {
        reset();
        typeSearch = MODE_FIND.ALL;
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

    /**
     * 
     */
    private void reset() {
        try {
            countries = UtilsEnum.instance.parser2SelectItem(paisGEBusiness.findAll(null));
            if (countries != null && !countries.isEmpty()) {
                ProvinciaGEDTO filter = new ProvinciaGEDTO();
                filter.setPaisGEDTO(new PaisGEDTO((Long) countries.get(0).getValue(), null, null));
                provincies = UtilsEnum.instance.parser2SelectItem(provinciaGEBusiness.find(filter));
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        super.setDto(new LocalidadGEDTO());
        super.getDto().setPaisGEDTO(new PaisGEDTO());
        super.getDto().setProvinciaGEDTO(new ProvinciaGEDTO());
    }

    @Override
    public void fail(OPERATIONS ope) {
    }

    public void obtenerProvincias() {
        try {
            ProvinciaGEDTO filter = new ProvinciaGEDTO();
            filter.setPaisGEDTO(new PaisGEDTO());
            filter.getPaisGEDTO().setId(getDto().getPaisGEDTO().getId());
            if (getDto().getProvinciaGEDTO() == null)
                getDto().setProvinciaGEDTO(new ProvinciaGEDTO());
            provincies = UtilsEnum.instance.parser2SelectItem(provinciaGEBusiness.find(filter));
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    public void prepareModify() {
        if (getSelected() != null) {
            setDto(getSelected());
            setSelected(null);
            obtenerProvincias();
        }
    }

    public String assignZipCode() {
        return StaticRed.EDITAR_CODIGO_POSTAL + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_LOCALIDAD.name().toLowerCase() + "="
                + getSelected().getId();
    }

    @Override
    public Logger getLogger() {
        return log;
    }

    /**
     * @return the PaisGEBusiness
     */
    public IPaisGEBusiness getPaisGEBusiness() {
        return paisGEBusiness;
    }

    /**
     * @param PaisGEBusiness
     *            the PaisGEBusiness to set
     */
    public void setPaisGEBusiness(IPaisGEBusiness paisGEBusiness) {
        this.paisGEBusiness = paisGEBusiness;
    }

    /**
     * @return the ProvinciaGEBusiness
     */
    public IProvinciaGEBusiness getProvinciaGEBusiness() {
        return provinciaGEBusiness;
    }

    /**
     * @param ProvinciaGEBusiness
     *            the ProvinciaGEBusiness to set
     */
    public void setProvinciaGEBusiness(IProvinciaGEBusiness provinciaGEBusiness) {
        this.provinciaGEBusiness = provinciaGEBusiness;
    }

    /**
     * @return the countries
     */
    public List<SelectItem> getCountries() {
        return countries;
    }

    /**
     * @param countries
     *            the countries to set
     */
    public void setCountries(List<SelectItem> countries) {
        this.countries = countries;
    }

    /**
     * @return the provincies
     */
    public List<SelectItem> getProvincies() {
        return provincies;
    }

    /**
     * @param provincies
     *            the provincies to set
     */
    public void setProvincies(List<SelectItem> provincies) {
        this.provincies = provincies;
    }

    /**
     * @return the filters
     */
    public List<LocalidadGEDTO> getFilters() {
        return filters;
    }

    /**
     * @param filters
     *            the filters to set
     */
    public void setFilters(List<LocalidadGEDTO> filters) {
        this.filters = filters;
    }

}
