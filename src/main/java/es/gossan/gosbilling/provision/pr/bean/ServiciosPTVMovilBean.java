package es.gossan.gosbilling.provision.pr.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IServiciosMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.integration.ptv.business.PTVBusiness;
import es.gossan.gosbilling.provision.pr.bean.dto.PantallaServicioPTVPRDTO;
import es.gossan.gosbilling.provision.pr.business.IServicioPTVMovilPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.PTVMovilServicioTipoEnum;
import es.gossan.gosbilling.provision.pr.dto.ServicioPTVMovilPRDTO;
import es.gossan.it.telecom.ptv.model.GetBonosResponse;
import es.gossan.it.telecom.ptv.model.GetTarifasResponse;

public class ServiciosPTVMovilBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -5395021395430075987L;

    private static final Logger logger = Logger.getLogger(ServiciosPTVMovilBean.class);

    private IServicioPTVMovilPRBusiness servicioPTVMovilPRBusiness;
    private IServiciosMKBusiness serviciosMKBusiness;
    private PTVBusiness pTVBusiness;

    private List<PantallaServicioPTVPRDTO> listPantallaServicioPTV = null;
    private PantallaServicioPTVPRDTO pantallaServicioPTVSelected = null;

    private List<ServiciosMKDTO> listServicio = null;
    private List<SelectItem> listTarifaPTV = null;
    private List<SelectItem> listBonoVozPTV = null;
    private List<SelectItem> listBonoDatosPTV = null;

    private Long codServicioSelected;
    private String codTarifaPTVSelected;
    private String codBonoVozPTVSelected;
    private String codBonoDatosPTVSelected;

    private Map<Long, String> mapperTxtServicio = null;
    private Map<String, String> mapperTxtTarifaPTV = null;
    private Map<String, String> mapperTxtBonoVozPTV = null;
    private Map<String, String> mapperTxtBonoDatosPTV = null;

    private Optional<List<GetTarifasResponse>> tarifas;
    private Optional<List<GetBonosResponse>> bonos;

    @Override
    public void init() {
        try {
            listServicio = serviciosMKBusiness.findAll(null);

            cargarMapperTxtServicio();

            tarifas = pTVBusiness.getTarifas();
            bonos = pTVBusiness.getBonos();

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
        mapperTxtBonoVozPTV = new HashMap<>();
        mapperTxtBonoDatosPTV = new HashMap<>();

        if (tarifas.isPresent()) {
            for (GetTarifasResponse iGetTarifasResponse : tarifas.get()) {
                mapperTxtTarifaPTV.put(iGetTarifasResponse.getDescripcion(), iGetTarifasResponse.getNombre());
            }
        }

        if (bonos.isPresent()) {
            for (GetBonosResponse iGetBonosResponse : bonos.get()) {
                if (iGetBonosResponse.getTipoBono().equals("voz")) {
                    mapperTxtBonoVozPTV.put(iGetBonosResponse.getCodigoBono(), iGetBonosResponse.getNombreBono());
                } else if (iGetBonosResponse.getTipoBono().equals("datos")) {
                    mapperTxtBonoDatosPTV.put(iGetBonosResponse.getCodigoBono(), iGetBonosResponse.getNombreBono());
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
        if (servicioPTV.getIndTipo().equals(PTVMovilServicioTipoEnum.BONO_VOZ.ordinal())) {
            if (mapperTxtBonoVozPTV.containsKey(servicioPTV.getIdPTV())) {
                return mapperTxtBonoVozPTV.get(servicioPTV.getIdPTV());
            }
        } else if (servicioPTV.getIndTipo().equals(PTVMovilServicioTipoEnum.BONO_DATOS.ordinal())) {
            if (mapperTxtBonoDatosPTV.containsKey(servicioPTV.getIdPTV())) {
                return mapperTxtBonoDatosPTV.get(servicioPTV.getIdPTV());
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
        if (tarifas.isPresent()) {
            for (GetTarifasResponse iGetTarifasResponse : tarifas.get()) {
                listTarifaPTV.add(new SelectItem(iGetTarifasResponse.getDescripcion(), iGetTarifasResponse.getNombre().trim()));
            }
        }
    }

    private void cargarBonosPTV() {
        listBonoVozPTV = new ArrayList<>();
        listBonoDatosPTV = new ArrayList<>();
        if (bonos.isPresent()) {
            for (GetBonosResponse iGetBonosResponse : bonos.get()) {
                if (iGetBonosResponse.getTipoBono().equals("voz")) {
                    listBonoVozPTV.add(new SelectItem(iGetBonosResponse.getCodigoBono(), iGetBonosResponse.getNombreBono()));
                } else if (iGetBonosResponse.getTipoBono().equals("datos")) {
                    listBonoDatosPTV.add(new SelectItem(iGetBonosResponse.getCodigoBono(), iGetBonosResponse.getNombreBono()));
                }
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

    public PTVBusiness getpTVBusiness() {
        return pTVBusiness;
    }

    public void setpTVBusiness(PTVBusiness pTVBusiness) {
        this.pTVBusiness = pTVBusiness;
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

    public List<SelectItem> getListBonoVozPTV() {
        return listBonoVozPTV;
    }

    public void setListBonoVozPTV(List<SelectItem> listBonoVozPTV) {
        this.listBonoVozPTV = listBonoVozPTV;
    }

    public List<SelectItem> getListBonoDatosPTV() {
        return listBonoDatosPTV;
    }

    public void setListBonoDatosPTV(List<SelectItem> listBonoDatosPTV) {
        this.listBonoDatosPTV = listBonoDatosPTV;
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
}
