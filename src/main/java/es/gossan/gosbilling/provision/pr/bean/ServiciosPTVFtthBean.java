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
import es.gossan.gosbilling.integration.ptv.ftth.business.PTVFtthBusiness;
import es.gossan.gosbilling.provision.pr.bean.dto.PantallaServicioPTVFtthPRDTO;
import es.gossan.gosbilling.provision.pr.business.IServicioPTVFtthPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.ServicioPTVFtthPRDTO;
import es.gossan.it.telecom.ptv.ftth.client.model.ResponseGetRates;

public class ServiciosPTVFtthBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -4029272476912838737L;

    private static final Logger logger = Logger.getLogger(ServiciosPTVFtthBean.class);

    private IServicioPTVFtthPRBusiness servicioPTVFtthPRBusiness;
    private IServiciosMKBusiness serviciosMKBusiness;
    private PTVFtthBusiness pTVFtthBusiness;

    private List<PantallaServicioPTVFtthPRDTO> listPantallaServicioPTV = null;
    private PantallaServicioPTVFtthPRDTO pantallaServicioPTVSelected = null;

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

    private Optional<List<ResponseGetRates>> tarifas;

    @Override
    public void init() {
        try {
            listServicio = serviciosMKBusiness.findAll(null);

            cargarMapperTxtServicio();

            tarifas = pTVFtthBusiness.getRates();

            cargarMappersTxtPTV();

            cargarTarifasPTV();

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
        List<ServicioPTVFtthPRDTO> listServicioPTV = servicioPTVFtthPRBusiness.findAll(null);
        Long id = 0l;
        listPantallaServicioPTV = new ArrayList<>();
        for (ServicioPTVFtthPRDTO servicioPTV : listServicioPTV) {
            listPantallaServicioPTV.add(new PantallaServicioPTVFtthPRDTO(servicioPTV.getCodServicio(), servicioPTV.getIdPTV(),
                    txtServicio(servicioPTV), txtPTV(servicioPTV), id++));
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

        if (tarifas.isPresent()) {
            for (ResponseGetRates iResponseGetRates : tarifas.get()) {
                mapperTxtTarifaPTV.put(iResponseGetRates.getCodigo(), iResponseGetRates.getDescripcion());
            }
        }
    }

    private String txtServicio(ServicioPTVFtthPRDTO servicioPTV) {
        if (mapperTxtServicio.containsKey(servicioPTV.getCodServicio())) {
            return mapperTxtServicio.get(servicioPTV.getCodServicio());
        }
        return "";
    }

    private String txtPTV(ServicioPTVFtthPRDTO servicioPTV) {
        if (mapperTxtTarifaPTV.containsKey(servicioPTV.getIdPTV())) {
            return mapperTxtTarifaPTV.get(servicioPTV.getIdPTV());
        }

        return "";
    }

    private void cargarTarifasPTV() {
        listTarifaPTV = new ArrayList<>();
        if (tarifas.isPresent()) {
            for (ResponseGetRates iResponseGetRates : tarifas.get()) {
                listTarifaPTV.add(new SelectItem(iResponseGetRates.getCodigo(), iResponseGetRates.getDescripcion()));
            }
        }
    }

    public void guardar() {
        try {
            servicioPTVFtthPRBusiness.create(new ServicioPTVFtthPRDTO(codServicioSelected, codTarifaPTVSelected));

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
            servicioPTVFtthPRBusiness.delete(pantallaServicioPTVSelected);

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

    public PTVFtthBusiness getpTVFtthBusiness() {
        return pTVFtthBusiness;
    }

    public void setpTVFtthBusiness(PTVFtthBusiness pTVFtthBusiness) {
        this.pTVFtthBusiness = pTVFtthBusiness;
    }

    public List<PantallaServicioPTVFtthPRDTO> getListPantallaServicioPTV() {
        return listPantallaServicioPTV;
    }

    public void setListPantallaServicioPTV(List<PantallaServicioPTVFtthPRDTO> listPantallaServicioPTV) {
        this.listPantallaServicioPTV = listPantallaServicioPTV;
    }

    public PantallaServicioPTVFtthPRDTO getPantallaServicioPTVSelected() {
        return pantallaServicioPTVSelected;
    }

    public void setPantallaServicioPTVSelected(PantallaServicioPTVFtthPRDTO pantallaServicioPTVSelected) {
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

    public IServicioPTVFtthPRBusiness getServicioPTVFtthPRBusiness() {
        return servicioPTVFtthPRBusiness;
    }

    public void setServicioPTVFtthPRBusiness(IServicioPTVFtthPRBusiness servicioPTVFtthPRBusiness) {
        this.servicioPTVFtthPRBusiness = servicioPTVFtthPRBusiness;
    }
}
