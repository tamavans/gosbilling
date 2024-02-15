/**
 * 
 */
package es.gossan.gosbilling.direccion.ge.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.event.ActionEvent;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.gosbilling.direccion.ge.business.IPaisGEBusiness;
import es.gossan.gosbilling.direccion.ge.business.IProvinciaGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.ProvinciaGEDTO;
import es.gossan.gosbilling.facturas.bi.business.IZonaImpositivaBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ZonaImpositivaBIDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerProvinciaGEBean extends CRUDBean<ProvinciaGEDTO, IProvinciaGEBusiness> {

    /**
     * serial uid.
     */
    private static final long serialVersionUID = -1635316152852847917L;

    private static final Logger log = Logger.getLogger(ManagerProvinciaGEBean.class);
    /**
     * contiene las operaciones de negocio relativas a paises
     */
    private IPaisGEBusiness paisGEBusiness;
    private IZonaImpositivaBIBusiness zonaImpositivaBIBusiness;

    /**
     * listado de paises disponibles.
     */
    private List<PaisGEDTO> countries;
    private List<ZonaImpositivaBIDTO> zonasImpositivas;

    private List<ProvinciaGEDTO> filterValue;

    /**
     * {@inheritDoc}
     */
    @Override
    public void init() {
        try {
            countries = paisGEBusiness.findAll(null);
            zonasImpositivas = zonaImpositivaBIBusiness.findAll(null);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }

        setDto(new ProvinciaGEDTO());
        getDto().setPaisGEDTO(new PaisGEDTO());
        getDto().setZonaImpositiva(new ZonaImpositivaBIDTO());

        setCriteria(new ProvinciaGEDTO());
        setList(new ArrayList<ProvinciaGEDTO>());
        super.find();

    }

    /**
     * {@inheritDoc}
     */
    public void saveOrUpdate() {
        if (getDto().getOrder() != null && getDto().getOrder().intValue() == 0) {
            getDto().setOrder(null);
        }

        super.saveOrUpdate();
    }

    public void clean(ActionEvent event) {
        FormReset.instance.cleanFields(event);
        setDto(new ProvinciaGEDTO());
        getDto().setPaisGEDTO(new PaisGEDTO());
        getDto().setZonaImpositiva(new ZonaImpositivaBIDTO());
    }

    @Override
    public void prepareModify() {
        super.prepareModify();
        if (getDto().getZonaImpositiva() == null)
            getDto().setZonaImpositiva(new ZonaImpositivaBIDTO());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void success(OPERATIONS ope) {
        switch (ope) {
            case SAVE:
            case UPDATE:
                find();
                setDto(new ProvinciaGEDTO());
                getDto().setPaisGEDTO(new PaisGEDTO());
                getDto().setZonaImpositiva(new ZonaImpositivaBIDTO());
                break;

            case DELETE:
                setDto(new ProvinciaGEDTO());
                getDto().setPaisGEDTO(new PaisGEDTO());
                getDto().setZonaImpositiva(new ZonaImpositivaBIDTO());
                find();
                break;

            default:
                break;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void fail(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Logger getLogger() {
        return log;
    }

    /**
     * @return the paisGEBusiness
     */
    public IPaisGEBusiness getPaisGEBusiness() {
        return paisGEBusiness;
    }

    /**
     * @param paisGEBusiness
     *            the paisGEBusiness to set
     */
    public void setPaisGEBusiness(IPaisGEBusiness paisGEBusiness) {
        this.paisGEBusiness = paisGEBusiness;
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
     * @return the filterValue
     */
    public List<ProvinciaGEDTO> getFilterValue() {
        return filterValue;
    }

    /**
     * @param filterValue
     *            the filterValue to set
     */
    public void setFilterValue(List<ProvinciaGEDTO> filterValue) {
        this.filterValue = filterValue;
    }

    public final IZonaImpositivaBIBusiness getZonaImpositivaBIBusiness() {
        return zonaImpositivaBIBusiness;
    }

    public final void setZonaImpositivaBIBusiness(IZonaImpositivaBIBusiness zonaImpositivaBIBusiness) {
        this.zonaImpositivaBIBusiness = zonaImpositivaBIBusiness;
    }

    public final List<ZonaImpositivaBIDTO> getzonasImpositivas() {
        return zonasImpositivas;
    }

    public final void setzonasImpositivas(List<ZonaImpositivaBIDTO> zonasImpositivas) {
        this.zonasImpositivas = zonasImpositivas;
    }
}
