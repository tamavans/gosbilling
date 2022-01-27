/**
 * 
 */
package es.gossan.gosbilling.direccion.cc.bean;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.faces.application.FacesMessage;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.context.RequestContext;
import org.springframework.context.annotation.Scope;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.gosbilling.direccion.cc.business.ITipoCalleCCBusiness;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.direccion.cc.dto.TipoCalleCCDTO;
import es.gossan.gosbilling.direccion.ge.business.ILocalidadGEBusiness;
import es.gossan.gosbilling.direccion.ge.business.IPaisGEBusiness;
import es.gossan.gosbilling.direccion.ge.business.IProvinciaGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.ProvinciaGEDTO;
import es.gossan.gosbilling.integration.alea.golix.business.IGolixBusiness;
import es.gossan.it.golix.client.model.CadenaId;

@Scope("view")
public class ManagerDireccionGolixBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = 8571470054527218106L;

    private static final String DEFAULT_POSTAL_CODE = "00000";

    private static final Logger logger = Logger.getLogger(ManagerDireccionGolixBean.class);

    private IGolixBusiness golixBusiness;
    private IPaisGEBusiness paisGEBusiness;
    private IProvinciaGEBusiness provinciaGEBusiness;
    private ILocalidadGEBusiness localidadGEBusiness;
    private ITipoCalleCCBusiness tipoCalleCCBusiness;

    private DireccionCCDTO direccion;
    private String idHogar;

    private boolean visible;
    private List<String> listTiposVias;
    private List<String> listNumeros;
    private Map<String, CadenaId> mapUnidades;

    private String provinciaSelected;
    private String poblacionSelected;
    private String tipoViaSelected;
    private String calleSelected;
    private String numeroSelected;
    private String unidadSelected;

    private ListenerDireccionGolix listenerDireccionGolix;

    public void init() {
        visible = false;
        listenerDireccionGolix = null;
    }

    public final void inicializarDireccion(DireccionCCDTO direccion, String idHogar, ListenerDireccionGolix listenerDireccion) {
        try {
            this.direccion = direccion;
            this.idHogar = idHogar;
            this.listenerDireccionGolix = listenerDireccion;

            if (StringUtils.isNoneBlank(idHogar)) {
                provinciaSelected = direccion.getLocalidad().getProvinciaGEDTO().getName();
                poblacionSelected = direccion.getLocalidad().getName();
                tipoViaSelected = direccion.getTipoCalle().getName();
                calleSelected = direccion.getTxtCalle();
                numeroSelected = direccion.getTxtNumero();
                unidadSelected = StringUtils.trim(direccion.getTxtPlanta());

                listTiposVias = golixBusiness.sugiereTipoVia(provinciaSelected, poblacionSelected);
                listNumeros = golixBusiness.sugiereNumeros(provinciaSelected, poblacionSelected, tipoViaSelected, calleSelected);
                List<CadenaId> listUnidades = golixBusiness.sugiereUnidad(provinciaSelected, poblacionSelected, tipoViaSelected, calleSelected,
                        numeroSelected);

                mapUnidades = new LinkedHashMap<>();
                for (CadenaId iCadenaId : listUnidades) {
                    mapUnidades.put(iCadenaId.getCadena().trim(), iCadenaId);
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    public List<String> completeProvincia(String provincia) {
        List<String> result = new ArrayList<>();

        try {
            return golixBusiness.sugiereProvincia(provincia);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }

        return result;
    }

    public void itemSelectProvincia() {
        poblacionSelected = null;
        listTiposVias = null;
        tipoViaSelected = null;
        calleSelected = null;
        listNumeros = null;
        numeroSelected = null;
        mapUnidades = null;
        unidadSelected = null;
    }

    public List<String> completePoblacion(String poblacion) {
        List<String> result = new ArrayList<>();

        try {
            return golixBusiness.sugierePoblacion(provinciaSelected, poblacion);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }

        return result;
    }

    public void itemSelectPoblacion() {
        listTiposVias = new ArrayList<>();

        try {
            listTiposVias = golixBusiness.sugiereTipoVia(provinciaSelected, poblacionSelected);

            tipoViaSelected = null;
            calleSelected = null;
            listNumeros = null;
            numeroSelected = null;
            mapUnidades = null;
            unidadSelected = null;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    public List<String> completeTipoVia(String tipoVia) {
        List<String> result = new ArrayList<>();

        for (String iTipoVia : listTiposVias) {
            if (iTipoVia.toLowerCase().contains(tipoVia.toLowerCase())) {
                result.add(iTipoVia);
            }
        }

        return result;
    }

    public void itemSelectTipoVia() {
        calleSelected = null;
        listNumeros = null;
        numeroSelected = null;
        mapUnidades = null;
        unidadSelected = null;
    }

    public List<String> completeCalle(String calle) {
        List<String> result = new ArrayList<>();

        try {
            result = golixBusiness.sugiereCalleFull(provinciaSelected, poblacionSelected, tipoViaSelected, calle);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }

        return result;
    }

    public void itemSelectCalle() {
        listNumeros = new ArrayList<>();

        try {
            listNumeros = golixBusiness.sugiereNumeros(provinciaSelected, poblacionSelected, tipoViaSelected, calleSelected);

            numeroSelected = null;
            mapUnidades = null;
            unidadSelected = null;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    public List<String> completeNumero(String numero) {
        List<String> result = new ArrayList<>();

        for (String iNumero : listNumeros) {
            if (iNumero.toLowerCase().contains(numero.toLowerCase())) {
                result.add(iNumero);
            }
        }

        return result;
    }

    public void itemSelectNumero() {
        mapUnidades = new LinkedHashMap<>();

        try {
            List<CadenaId> listUnidades = golixBusiness.sugiereUnidad(provinciaSelected, poblacionSelected, tipoViaSelected, calleSelected,
                    numeroSelected);

            for (CadenaId iCadenaId : listUnidades) {
                mapUnidades.put(iCadenaId.getCadena().trim(), iCadenaId);
            }

            unidadSelected = null;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    public List<String> completeUnidad(String unidad) {
        List<String> result = new ArrayList<>();

        for (Map.Entry<String, CadenaId> iEntry : mapUnidades.entrySet()) {
            if (iEntry.getKey().toLowerCase().contains(unidad.toLowerCase())) {
                result.add(iEntry.getKey());
            }
        }

        return result;
    }

    public void mostrar() {
        visible = true;
    }

    public void cerrar() {
        visible = false;
    }

    public void guardarDireccion() {
        try {
            LocalidadGEDTO localidad = new LocalidadGEDTO();
            localidad.setName(poblacionSelected);

            List<LocalidadGEDTO> listLocalidad = localidadGEBusiness.find(localidad);

            if (listLocalidad != null && !listLocalidad.isEmpty()) {
                localidad = listLocalidad.get(0);
            } else {
                ProvinciaGEDTO provincia = new ProvinciaGEDTO();
                provincia.setName(provinciaSelected);

                List<ProvinciaGEDTO> listProvincia = provinciaGEBusiness.find(provincia);

                if (listProvincia != null && !listProvincia.isEmpty()) {
                    provincia = listProvincia.get(0);
                } else {
                    List<PaisGEDTO> listPaisDefault = paisGEBusiness.obtenerPaisDefault();

                    if (listPaisDefault == null || listPaisDefault.isEmpty()) {
                        throw new RuleException("No existe una pais por defecto");
                    }

                    provincia.setPaisGEDTO(listPaisDefault.get(0));

                    provincia = provinciaGEBusiness.create(provincia);
                }

                localidad.setPaisGEDTO(provincia.getPaisGEDTO());
                localidad.setProvinciaGEDTO(provincia);
                localidad.setPostalCode(DEFAULT_POSTAL_CODE);

                localidad = localidadGEBusiness.create(localidad);
            }

            TipoCalleCCDTO tipoCalle = new TipoCalleCCDTO();
            tipoCalle.setName(tipoViaSelected);

            List<TipoCalleCCDTO> listTipoCalle = tipoCalleCCBusiness.find(tipoCalle);

            if (listTipoCalle != null && !listTipoCalle.isEmpty()) {
                tipoCalle = listTipoCalle.get(0);
            } else {
                tipoCalle = tipoCalleCCBusiness.create(tipoCalle);
            }

            direccion.setLocalidad(localidad);
            direccion.setCodPostal(localidad.getPostalCode());
            direccion.setTipoCalle(tipoCalle);
            direccion.setTxtCalle(calleSelected);
            direccion.setTxtNumero(numeroSelected);

            for (Map.Entry<String, CadenaId> iEntry : mapUnidades.entrySet()) {
                if (iEntry.getKey().toLowerCase().contains(unidadSelected.toLowerCase())) {
                    direccion.setTxtPlanta(iEntry.getValue().getCadena());
                    idHogar = iEntry.getValue().getId();
                }
            }

            if (validarDireccion()) {
                if (listenerDireccionGolix != null) {
                    listenerDireccionGolix.guardarDireccion(direccion, idHogar);
                    listenerDireccionGolix = null;
                }
                RequestContext.getCurrentInstance().addCallbackParam("errorValidacion", false);
                cerrar();
            } else {
                RequestContext.getCurrentInstance().addCallbackParam("errorValidacion", true);
            }
        } catch (BusinessException | RuleException e) {
            e.printStackTrace();
        }
    }

    private boolean validarDireccion() {

        boolean valido = true;

        if (StringUtils.isBlank(direccion.getLocalidad().getPaisGEDTO().getName())) {
            JSFUtils.instance.addMessage(FacesMessage.SEVERITY_WARN, FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_VAL_PAIS);
            valido = false;
        }

        if (StringUtils.isBlank(direccion.getLocalidad().getProvinciaGEDTO().getName())) {
            JSFUtils.instance.addMessage(FacesMessage.SEVERITY_WARN, FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_VAL_PROV);
            valido = false;
        }

        if (StringUtils.isBlank(direccion.getLocalidad().getName())) {
            JSFUtils.instance.addMessage(FacesMessage.SEVERITY_WARN, FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_VAL_LOC);
            valido = false;
        }

        if (StringUtils.isBlank(direccion.getCodPostal())) {
            JSFUtils.instance.addMessage(FacesMessage.SEVERITY_WARN, FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_VAL_CP);
            valido = false;
        }

        if (StringUtils.isBlank(direccion.getTipoCalle().getName())) {
            JSFUtils.instance.addMessage(FacesMessage.SEVERITY_WARN, FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_VAL_TCALL);
            valido = false;
        }

        if (StringUtils.isBlank(direccion.getTxtCalle())) {
            JSFUtils.instance.addMessage(FacesMessage.SEVERITY_WARN, FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_VAL_CALL);
            valido = false;
        }

        if (StringUtils.isBlank(direccion.getTxtPlanta())) {
            JSFUtils.instance.addMessage(FacesMessage.SEVERITY_WARN, FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_VAL_PLANTA);
            valido = false;
        }

        return valido;
    }

    public DireccionCCDTO getDireccion() {
        return direccion;
    }

    public void setDireccion(DireccionCCDTO direccion) {
        this.direccion = direccion;
    }

    public String getProvinciaSelected() {
        return provinciaSelected;
    }

    public void setProvinciaSelected(String provinciaSelected) {
        this.provinciaSelected = provinciaSelected;
    }

    public String getPoblacionSelected() {
        return poblacionSelected;
    }

    public void setPoblacionSelected(String poblacionSelected) {
        this.poblacionSelected = poblacionSelected;
    }

    public String getTipoViaSelected() {
        return tipoViaSelected;
    }

    public void setTipoViaSelected(String tipoViaSelected) {
        this.tipoViaSelected = tipoViaSelected;
    }

    public String getCalleSelected() {
        return calleSelected;
    }

    public void setCalleSelected(String calleSelected) {
        this.calleSelected = calleSelected;
    }

    public String getNumeroSelected() {
        return numeroSelected;
    }

    public void setNumeroSelected(String numeroSelected) {
        this.numeroSelected = numeroSelected;
    }

    public String getUnidadSelected() {
        return unidadSelected;
    }

    public void setUnidadSelected(String unidadSelected) {
        this.unidadSelected = unidadSelected;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public void setGolixBusiness(IGolixBusiness golixBusiness) {
        this.golixBusiness = golixBusiness;
    }

    public void setPaisGEBusiness(IPaisGEBusiness paisGEBusiness) {
        this.paisGEBusiness = paisGEBusiness;
    }

    public void setProvinciaGEBusiness(IProvinciaGEBusiness provinciaGEBusiness) {
        this.provinciaGEBusiness = provinciaGEBusiness;
    }

    public void setLocalidadGEBusiness(ILocalidadGEBusiness localidadGEBusiness) {
        this.localidadGEBusiness = localidadGEBusiness;
    }

    public void setTipoCalleCCBusiness(ITipoCalleCCBusiness tipoCalleCCBusiness) {
        this.tipoCalleCCBusiness = tipoCalleCCBusiness;
    }
}
