package es.gossan.gosbilling.provision.pr.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import es.gossan.gosbilling.integracion.masmovil.IMasMovilBusiness;
import es.gossan.gosbilling.provision.pr.bean.dto.PantallaServicioMasMovilPRDTO;
import es.gossan.gosbilling.provision.pr.business.IServicioMasMovilPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.MasMovilTarifTypeEnum;
import es.gossan.gosbilling.provision.pr.dto.ServicioMasMovilPRDTO;
import es.gossan.services.dto.telefonia.movil.BonoDTO;
import es.gossan.services.dto.telefonia.movil.TarifaTelefoniaDTO;

public class ServiciosMasmovilBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = 6463274450761565486L;

    private static final Logger logger = Logger.getLogger(ServiciosMasmovilBean.class);

    private IServicioMasMovilPRBusiness servicioMasMovilPRBusiness;
    private IServiciosMKBusiness serviciosMKBusiness;
    private IMasMovilBusiness masMovilBusiness;

    private List<PantallaServicioMasMovilPRDTO> listPantallaServicioMasMovil = null;
    private PantallaServicioMasMovilPRDTO pantallaServicioMasMovilSelected = null;

    private List<ServiciosMKDTO> listServicio = null;
    private List<SelectItem> listTarifaMasMovil = null;
    private List<SelectItem> listBonoMasMovil = null;

    private Long codServicioSelected;
    private String codTarifaMasMovilSelected;
    private String codBonoMasMovilSelected;

    private Map<Long, String> mapperTxtServicio = null;
    private Map<String, String> mapperTxtTarifaMasMovil = null;
    private Map<String, String> mapperTxtBonoMasMovil = null;
    private Map<String, List<BonoDTO>> mapperTarifaBonosMasMovil = null;

    private List<TarifaTelefoniaDTO> catalogMasMovil;

    private boolean estadoInsertado = false;

    @Override
    public void init() {
        try {
            listServicio = serviciosMKBusiness.findAll(null);

            cargarMapperTxtServicio();

            catalogMasMovil = masMovilBusiness.productos("*", false);

            cargarMappersTxtMasMovil();

            cargarListPantallaServicioMasMovil();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void cargarListPantallaServicioMasMovil() throws BusinessException, RuleException {
        List<ServicioMasMovilPRDTO> listServicioMasMovil = servicioMasMovilPRBusiness.findAll(null);
        Long id = 0l;
        listPantallaServicioMasMovil = new ArrayList<>();
        for (ServicioMasMovilPRDTO servicioMasMovil : listServicioMasMovil) {
            listPantallaServicioMasMovil.add(new PantallaServicioMasMovilPRDTO(servicioMasMovil.getCodServicio(), servicioMasMovil.getRefMasMovil(),
                    servicioMasMovil.getIndTarifa(), txtServicio(servicioMasMovil), txtMasMovil(servicioMasMovil),
                    MasMovilTarifTypeEnum.of(servicioMasMovil.getIndTarifa()).name(), id++));
        }
    }

    private void cargarMapperTxtServicio() {
        mapperTxtServicio = new HashMap<>();
        for (ServiciosMKDTO servicio : listServicio) {
            mapperTxtServicio.put(servicio.getId(), servicio.getName());
        }
    }

    private void cargarMappersTxtMasMovil() {
        mapperTxtTarifaMasMovil = new HashMap<>();
        mapperTxtBonoMasMovil = new HashMap<>();
        mapperTarifaBonosMasMovil = new HashMap<>();
        listTarifaMasMovil = new ArrayList<>();

        for (TarifaTelefoniaDTO tariff : catalogMasMovil) {
            mapperTxtTarifaMasMovil.put(tariff.getNombreTarifa(), tariff.getDescripcion());
            mapperTarifaBonosMasMovil.put(tariff.getNombreTarifa(), tariff.getBonosOpcionales());
            listTarifaMasMovil.add(new SelectItem(tariff.getNombreTarifa(), tariff.getDescripcion()));
            for (BonoDTO bono : tariff.getBonosOpcionales()) {
                mapperTxtBonoMasMovil.put(bono.getId(), bono.getNombre());
            }
        }
    }

    private String txtServicio(ServicioMasMovilPRDTO servicioMasMovil) {
        if (mapperTxtServicio.containsKey(servicioMasMovil.getCodServicio())) {
            return mapperTxtServicio.get(servicioMasMovil.getCodServicio());
        }
        return "";
    }

    private String txtMasMovil(ServicioMasMovilPRDTO servicioMasMovil) {
        if (servicioMasMovil.getIndTarifa().equals(MasMovilTarifTypeEnum.BONO.ordinal())) {
            if (mapperTxtBonoMasMovil.containsKey(servicioMasMovil.getRefMasMovil())) {
                return mapperTxtBonoMasMovil.get(servicioMasMovil.getRefMasMovil());
            }
        } else if (servicioMasMovil.getIndTarifa().equals(MasMovilTarifTypeEnum.TARIFA.ordinal())) {
            if (mapperTxtTarifaMasMovil.containsKey(servicioMasMovil.getRefMasMovil())) {
                return mapperTxtTarifaMasMovil.get(servicioMasMovil.getRefMasMovil());
            }
        }

        return servicioMasMovil.getRefMasMovil();
    }

    public void tarifaChangeListener() {
        try {
            codBonoMasMovilSelected = null;
            listBonoMasMovil = new ArrayList<>();

            if (!mapperTarifaBonosMasMovil.containsKey(codTarifaMasMovilSelected)) {
                return;
            }

            for (BonoDTO bono : mapperTarifaBonosMasMovil.get(codTarifaMasMovilSelected)) {
                listBonoMasMovil.add(new SelectItem(bono.getId(), bono.getNombre()));
            }

        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void guardar() {
        estadoInsertado = false;
        try {
            guardarBono();
            guardarTarifa();
            cargarListPantallaServicioMasMovil();

            if (estadoInsertado) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void guardarBono() {
        try {
            if (codBonoMasMovilSelected != null) {
                servicioMasMovilPRBusiness
                        .create(new ServicioMasMovilPRDTO(codServicioSelected, codBonoMasMovilSelected, MasMovilTarifTypeEnum.BONO.ordinal()));
                estadoInsertado = estadoInsertado || true;
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void guardarTarifa() {
        try {
            servicioMasMovilPRBusiness
                    .create(new ServicioMasMovilPRDTO(codServicioSelected, codTarifaMasMovilSelected, MasMovilTarifTypeEnum.TARIFA.ordinal()));
            estadoInsertado = estadoInsertado || true;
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
            servicioMasMovilPRBusiness.delete(pantallaServicioMasMovilSelected);

            cargarListPantallaServicioMasMovil();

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

    public IServicioMasMovilPRBusiness getServicioMasMovilPRBusiness() {
        return servicioMasMovilPRBusiness;
    }

    public void setServicioMasMovilPRBusiness(IServicioMasMovilPRBusiness servicioMasMovilPRBusiness) {
        this.servicioMasMovilPRBusiness = servicioMasMovilPRBusiness;
    }

    public IServiciosMKBusiness getServiciosMKBusiness() {
        return serviciosMKBusiness;
    }

    public void setServiciosMKBusiness(IServiciosMKBusiness serviciosMKBusiness) {
        this.serviciosMKBusiness = serviciosMKBusiness;
    }

    public IMasMovilBusiness getMasMovilBusiness() {
        return masMovilBusiness;
    }

    public void setMasMovilBusiness(IMasMovilBusiness masMovilBusiness) {
        this.masMovilBusiness = masMovilBusiness;
    }

    public List<PantallaServicioMasMovilPRDTO> getListPantallaServicioMasMovil() {
        return listPantallaServicioMasMovil;
    }

    public void setListPantallaServicioMasMovil(List<PantallaServicioMasMovilPRDTO> listPantallaServicioMasMovil) {
        this.listPantallaServicioMasMovil = listPantallaServicioMasMovil;
    }

    public PantallaServicioMasMovilPRDTO getPantallaServicioMasMovilSelected() {
        return pantallaServicioMasMovilSelected;
    }

    public void setPantallaServicioMasMovilSelected(PantallaServicioMasMovilPRDTO pantallaServicioMasMovilSelected) {
        this.pantallaServicioMasMovilSelected = pantallaServicioMasMovilSelected;
    }

    public List<ServiciosMKDTO> getListServicio() {
        return listServicio;
    }

    public void setListServicio(List<ServiciosMKDTO> listServicio) {
        this.listServicio = listServicio;
    }

    public List<SelectItem> getListTarifaMasMovil() {
        return listTarifaMasMovil;
    }

    public void setListTarifaMasMovil(List<SelectItem> listTarifaMasMovil) {
        this.listTarifaMasMovil = listTarifaMasMovil;
    }

    public List<SelectItem> getListBonoMasMovil() {
        return listBonoMasMovil;
    }

    public void setListBonoMasMovil(List<SelectItem> listBonoMasMovil) {
        this.listBonoMasMovil = listBonoMasMovil;
    }

    public Long getCodServicioSelected() {
        return codServicioSelected;
    }

    public void setCodServicioSelected(Long codServicioSelected) {
        this.codServicioSelected = codServicioSelected;
    }

    public String getCodTarifaMasMovilSelected() {
        return codTarifaMasMovilSelected;
    }

    public void setCodTarifaMasMovilSelected(String codTarifaMasMovilSelected) {
        this.codTarifaMasMovilSelected = codTarifaMasMovilSelected;
    }

    public String getCodBonoMasMovilSelected() {
        return codBonoMasMovilSelected;
    }

    public void setCodBonoMasMovilSelected(String codBonoMasMovilSelected) {
        this.codBonoMasMovilSelected = codBonoMasMovilSelected;
    }
}
