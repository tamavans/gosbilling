package es.gossan.core.utils.bean;

import java.util.List;

import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.exception.NotYetImplemented;
import es.gossan.gosbilling.direccion.ge.business.LocalidadGEBusiness;
import es.gossan.gosbilling.direccion.ge.business.PaisGEBusiness;
import es.gossan.gosbilling.direccion.ge.business.ProvinciaGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.ProvinciaGEDTO;

public class LocationBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2992852136834891254L;

    public static final Logger log = Logger.getLogger(LocationBean.class);

    // Negocio
    private PaisGEBusiness paisGEBusiness;
    private ProvinciaGEBusiness provinciaGEBusiness;
    private LocalidadGEBusiness localidadGEBusiness;

    private List<PaisGEDTO> countries;
    private List<ProvinciaGEDTO> provinces;
    private List<LocalidadGEDTO> towns;

    @Override
    public void init() {
        try {
            countries = paisGEBusiness.findAll(null);
            provinces = null;
            towns = null;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    public void selectCountry() {
        throw new NotYetImplemented("Pendiente de implementar");
    }

    public void selectProvince() {
        throw new NotYetImplemented("Pendiente de implementar");
    }

    /**
     * @return the countries
     */
    public List<PaisGEDTO> getCountries() {
        return countries;
    }

    /**
     * @param countries
     *            the countries to set
     */
    public void setCountries(List<PaisGEDTO> countries) {
        this.countries = countries;
    }

    /**
     * @return the provinces
     */
    public List<ProvinciaGEDTO> getProvinces() {
        return provinces;
    }

    /**
     * @param provinces
     *            the provinces to set
     */
    public void setProvinces(List<ProvinciaGEDTO> provinces) {
        this.provinces = provinces;
    }

    /**
     * @return the towns
     */
    public List<LocalidadGEDTO> getTowns() {
        return towns;
    }

    /**
     * @param towns
     *            the towns to set
     */
    public void setTowns(List<LocalidadGEDTO> towns) {
        this.towns = towns;
    }

    /**
     * @return the paisGEBusiness
     */
    public PaisGEBusiness getPaisGEBusiness() {
        return paisGEBusiness;
    }

    /**
     * @param paisGEBusiness
     *            the paisGEBusiness to set
     */
    public void setPaisGEBusiness(PaisGEBusiness paisGEBusiness) {
        this.paisGEBusiness = paisGEBusiness;
    }

    /**
     * @return the provinciaGEBusiness
     */
    public ProvinciaGEBusiness getProvinciaGEBusiness() {
        return provinciaGEBusiness;
    }

    /**
     * @param provinciaGEBusiness
     *            the provinciaGEBusiness to set
     */
    public void setProvinciaGEBusiness(ProvinciaGEBusiness provinciaGEBusiness) {
        this.provinciaGEBusiness = provinciaGEBusiness;
    }

    /**
     * @return the localidadGEBusiness
     */
    public LocalidadGEBusiness getLocalidadGEBusiness() {
        return localidadGEBusiness;
    }

    /**
     * @param localidadGEBusiness
     *            the localidadGEBusiness to set
     */
    public void setLocalidadGEBusiness(LocalidadGEBusiness localidadGEBusiness) {
        this.localidadGEBusiness = localidadGEBusiness;
    }

}
