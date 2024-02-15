package es.gossan.gosbilling.provision.pr.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IServiciosMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.integration.ptv.movil.business.PTVMovilBusiness;
import es.gossan.gosbilling.provision.pr.bean.dto.PantallaServicioPTVPRDTO;
import es.gossan.gosbilling.provision.pr.business.IServicioPTVMovilPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.PTVMovilServicioTipoEnum;
import es.gossan.gosbilling.provision.pr.dto.ServicioPTVMovilPRDTO;
import es.gossan.it.telecom.ptv.rest.movil.client.model.LineasGetBonusPtvResponse;
import es.gossan.it.telecom.ptv.rest.movil.client.model.ObjetoModelo;
import es.gossan.it.telecom.ptv.rest.movil.client.model.Tarifa;

public class ServiciosPTVMovilBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -5395021395430075987L;

    private static final Logger logger = Logger.getLogger(ServiciosPTVMovilBean.class);

    private IServicioPTVMovilPRBusiness servicioPTVMovilPRBusiness;
    private IServiciosMKBusiness serviciosMKBusiness;
    private PTVMovilBusiness pTVMovilBusiness;

    private List<PantallaServicioPTVPRDTO> listPantallaServicioPTV = null;
    private PantallaServicioPTVPRDTO pantallaServicioPTVSelected = null;

    private List<ServiciosMKDTO> listServicio = null;
    private List<SelectItem> listTarifaPTV = null;
    private List<SelectItem> listBonoPTV = null;

    private Long codServicioSelected;
    private String codTarifaPTVSelected;
    private String codBonoVozPTVSelected;
    private String codBonoDatosPTVSelected;
    private String codBonoExtraPTVSelected;

    private Map<Long, String> mapperTxtServicio = null;
    private Map<String, String> mapperTxtTarifaPTV = null;
    private Map<String, String> mapperTxtBonoPTV = null;

    private Optional<LineasGetBonusPtvResponse> lineasGetBonusPtvResponse;

    @Override
    public void init() {
        try {
            listServicio = serviciosMKBusiness.findAll(null);

            cargarMapperTxtServicio();

            lineasGetBonusPtvResponse = pTVMovilBusiness.getBonusPtv();

            cargarMappersTxtPTV();

            cargarTarifasPTV();

            cargarBonosPTV();

            cargarListPantallaServicioPTV();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void cargarListPantallaServicioPTV() throws BusinessException, RuleException {
        List<ServicioPTVMovilPRDTO> listServicioPTV = servicioPTVMovilPRBusiness.findAll(null);
        Long id = 0l;
        listPantallaServicioPTV = new ArrayList<>();
        for (ServicioPTVMovilPRDTO servicioPTV : listServicioPTV) {
            listPantallaServicioPTV.add(new PantallaServicioPTVPRDTO(servicioPTV.getCodServicio(), servicioPTV.getIdPTV(), servicioPTV.getIndTipo(),
                    txtServicio(servicioPTV), txtPTV(servicioPTV), PTVMovilServicioTipoEnum.of(servicioPTV.getIndTipo()).name().replace("_", " "),
                    id++));
        }
    }

    private void cargarMapperTxtServicio() {
        mapperTxtServicio = new HashMap<>();
        for (ServiciosMKDTO servicio : listServicio) {
            mapperTxtServicio.put(servicio.getId(), servicio.getName());
        }
    }

    private void cargarMappersTxtPTV() {
        mapperTxtTarifaPTV = new HashMap<>();
        mapperTxtBonoPTV = new HashMap<>();

        if (lineasGetBonusPtvResponse.isPresent()) {
            if (lineasGetBonusPtvResponse.get().getDetalleTarifas() != null
                    && lineasGetBonusPtvResponse.get().getDetalleTarifas().getTarifa() != null) {

                for (Tarifa iTarifa : lineasGetBonusPtvResponse.get().getDetalleTarifas().getTarifa()) {
                    mapperTxtTarifaPTV.put(iTarifa.getDescripcion().split("@")[0].trim(), iTarifa.getDescripcion().split("@")[0].trim());
                }
            }

            if (lineasGetBonusPtvResponse.get().getDetalleBonos() != null
                    && lineasGetBonusPtvResponse.get().getDetalleBonos().getObjetoModelo() != null) {

                for (ObjetoModelo iObjectoModelo : lineasGetBonusPtvResponse.get().getDetalleBonos().getObjetoModelo()) {
                    mapperTxtBonoPTV.put(iObjectoModelo.getDescripcion().split("@")[0].trim(), iObjectoModelo.getDescripcion().split("@")[0].trim());
                }
            }
        }
    }

    private String txtServicio(ServicioPTVMovilPRDTO servicioPTV) {
        if (mapperTxtServicio.containsKey(servicioPTV.getCodServicio())) {
            return mapperTxtServicio.get(servicioPTV.getCodServicio());
        }
        return "";
    }

    private String txtPTV(ServicioPTVMovilPRDTO servicioPTV) {
        if (servicioPTV.getIndTipo().equals(PTVMovilServicioTipoEnum.BONO_VOZ.ordinal()) //
                || servicioPTV.getIndTipo().equals(PTVMovilServicioTipoEnum.BONO_DATOS.ordinal()) //
                || servicioPTV.getIndTipo().equals(PTVMovilServicioTipoEnum.BONO_EXTRA.ordinal())) {

            if (mapperTxtBonoPTV.containsKey(servicioPTV.getIdPTV())) {
                return mapperTxtBonoPTV.get(servicioPTV.getIdPTV());
            }
        } else if (servicioPTV.getIndTipo().equals(PTVMovilServicioTipoEnum.TARIFA.ordinal())) {

            if (mapperTxtTarifaPTV.containsKey(servicioPTV.getIdPTV())) {
                return mapperTxtTarifaPTV.get(servicioPTV.getIdPTV());
            }
        }
        return "";
    }

    private void cargarTarifasPTV() {
        listTarifaPTV = new ArrayList<>();

        if (lineasGetBonusPtvResponse.isPresent() //
                && lineasGetBonusPtvResponse.get().getDetalleTarifas() != null //
                && lineasGetBonusPtvResponse.get().getDetalleTarifas().getTarifa() != null) {

            for (Tarifa iTarifa : lineasGetBonusPtvResponse.get().getDetalleTarifas().getTarifa()) {
                listTarifaPTV.add(new SelectItem(iTarifa.getDescripcion().split("@")[0].trim(), iTarifa.getDescripcion().split("@")[0].trim()));
            }
        }
    }

    private void cargarBonosPTV() {
        listBonoPTV = new ArrayList<>();

        if (lineasGetBonusPtvResponse.isPresent() //
                && lineasGetBonusPtvResponse.get().getDetalleBonos() != null //
                && lineasGetBonusPtvResponse.get().getDetalleBonos().getObjetoModelo() != null) {

            for (ObjetoModelo iObjetoModelo : lineasGetBonusPtvResponse.get().getDetalleBonos().getObjetoModelo()) {
                listBonoPTV.add(
                        new SelectItem(iObjetoModelo.getDescripcion().split("@")[0].trim(), iObjetoModelo.getDescripcion().split("@")[0].trim()));
            }
        }
    }

    public void guardar() {
        try {
            if (codTarifaPTVSelected != null) {
                servicioPTVMovilPRBusiness
                        .create(new ServicioPTVMovilPRDTO(codServicioSelected, codTarifaPTVSelected, PTVMovilServicioTipoEnum.TARIFA.ordinal()));
            }

            if (codBonoVozPTVSelected != null) {
                servicioPTVMovilPRBusiness
                        .create(new ServicioPTVMovilPRDTO(codServicioSelected, codBonoVozPTVSelected, PTVMovilServicioTipoEnum.BONO_VOZ.ordinal()));
            }

            if (codBonoDatosPTVSelected != null) {
                servicioPTVMovilPRBusiness.create(
                        new ServicioPTVMovilPRDTO(codServicioSelected, codBonoDatosPTVSelected, PTVMovilServicioTipoEnum.BONO_DATOS.ordinal()));
            }

            if (codBonoExtraPTVSelected != null) {
                servicioPTVMovilPRBusiness.create(
                        new ServicioPTVMovilPRDTO(codServicioSelected, codBonoExtraPTVSelected, PTVMovilServicioTipoEnum.BONO_EXTRA.ordinal()));
            }

            cargarListPantallaServicioPTV();

            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void eliminar() {
        try {
            servicioPTVMovilPRBusiness.delete(pantallaServicioPTVSelected);

            cargarListPantallaServicioPTV();

            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public IServiciosMKBusiness getServiciosMKBusiness() {
        return serviciosMKBusiness;
    }

    public void setServiciosMKBusiness(IServiciosMKBusiness serviciosMKBusiness) {
        this.serviciosMKBusiness = serviciosMKBusiness;
    }

    public List<PantallaServicioPTVPRDTO> getListPantallaServicioPTV() {
        return listPantallaServicioPTV;
    }

    public void setListPantallaServicioPTV(List<PantallaServicioPTVPRDTO> listPantallaServicioPTV) {
        this.listPantallaServicioPTV = listPantallaServicioPTV;
    }

    public PantallaServicioPTVPRDTO getPantallaServicioPTVSelected() {
        return pantallaServicioPTVSelected;
    }

    public void setPantallaServicioPTVSelected(PantallaServicioPTVPRDTO pantallaServicioPTVSelected) {
        this.pantallaServicioPTVSelected = pantallaServicioPTVSelected;
    }

    public List<ServiciosMKDTO> getListServicio() {
        return listServicio;
    }

    public void setListServicio(List<ServiciosMKDTO> listServicio) {
        this.listServicio = listServicio;
    }

    public List<SelectItem> getListTarifaPTV() {
        return listTarifaPTV;
    }

    public void setListTarifaPTV(List<SelectItem> listTarifaPTV) {
        this.listTarifaPTV = listTarifaPTV;
    }

    public Long getCodServicioSelected() {
        return codServicioSelected;
    }

    public void setCodServicioSelected(Long codServicioSelected) {
        this.codServicioSelected = codServicioSelected;
    }

    public String getCodTarifaPTVSelected() {
        return codTarifaPTVSelected;
    }

    public void setCodTarifaPTVSelected(String codTarifaPTVSelected) {
        this.codTarifaPTVSelected = codTarifaPTVSelected;
    }

    public String getCodBonoVozPTVSelected() {
        return codBonoVozPTVSelected;
    }

    public void setCodBonoVozPTVSelected(String codBonoVozPTVSelected) {
        this.codBonoVozPTVSelected = codBonoVozPTVSelected;
    }

    public String getCodBonoDatosPTVSelected() {
        return codBonoDatosPTVSelected;
    }

    public void setCodBonoDatosPTVSelected(String codBonoDatosPTVSelected) {
        this.codBonoDatosPTVSelected = codBonoDatosPTVSelected;
    }

    public static long getSerialversionuid() {
        return serialVersionUID;
    }

    public static Logger getLogger() {
        return logger;
    }

    public IServicioPTVMovilPRBusiness getServicioPTVMovilPRBusiness() {
        return servicioPTVMovilPRBusiness;
    }

    public void setServicioPTVMovilPRBusiness(IServicioPTVMovilPRBusiness servicioPTVMovilPRBusiness) {
        this.servicioPTVMovilPRBusiness = servicioPTVMovilPRBusiness;
    }

    public List<SelectItem> getListBonoPTV() {
        return listBonoPTV;
    }

    public void setListBonoPTV(List<SelectItem> listBonoPTV) {
        this.listBonoPTV = listBonoPTV;
    }

    public PTVMovilBusiness getpTVMovilBusiness() {
        return pTVMovilBusiness;
    }

    public void setpTVMovilBusiness(PTVMovilBusiness pTVMovilBusiness) {
        this.pTVMovilBusiness = pTVMovilBusiness;
    }

    public String getCodBonoExtraPTVSelected() {
        return codBonoExtraPTVSelected;
    }

    public void setCodBonoExtraPTVSelected(String codBonoExtraPTVSelected) {
        this.codBonoExtraPTVSelected = codBonoExtraPTVSelected;
    }
}
