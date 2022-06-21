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
import es.gossan.gosbilling.integracion.masmovil.IMasMovilBusiness;
import es.gossan.gosbilling.integracion.masmovil.IMasMovilCommunityBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.provision.pr.bean.dto.PantallaServicioMasMovilPRDTO;
import es.gossan.gosbilling.provision.pr.business.IServicioMasMovilPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.MasMovilTarifTypeEnum;
import es.gossan.gosbilling.provision.pr.dto.ServicioMasMovilPRDTO;
import es.gossan.it.masmovil.client.model.AdditionalBonds;
import es.gossan.it.masmovil.client.model.CatalogResponse;
import es.gossan.it.masmovil.client.model.Tariffs;
import es.gossan.it.masmovil.client.model.TariffsProductDetail;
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
    private IParamGSBusiness paramGSBusiness;
    private IMasMovilCommunityBusiness masMovilCommunityBusiness;

    private List<PantallaServicioMasMovilPRDTO> listPantallaServicioMasMovil = null;
    private PantallaServicioMasMovilPRDTO pantallaServicioMasMovilSelected = null;

    private List<ServiciosMKDTO> listServicio = null;
    private List<SelectItem> listTarifas = null;
    private List<SelectItem> listBonos = null;

    private Long codServicioSelected;
    private String codTarifaMasMovilSelected;
    private String codBonoMasMovilSelected;

    private Map<Long, String> mapperTxtServicio = null;
    private Map<String, String> mapperTxtTarifas = null;
    private Map<String, String> mapperTxtBonos = null;
    private Map<String, List<SelectItem>> mapperTarifaBonos = null;

    @Override
    public void init() {
        try {
            listServicio = serviciosMKBusiness.findAll(null);

            cargarMapperTxtServicio();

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

    private void cargarMappersTxtMasMovil() throws RuleException, BusinessException {
        mapperTxtTarifas = new HashMap<>();
        mapperTxtBonos = new HashMap<>();
        mapperTarifaBonos = new HashMap<>();
        listTarifas = new ArrayList<>();

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MASMOVIL_URL);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            Optional<CatalogResponse> optionalCatalogResponse = masMovilCommunityBusiness.getCatalogue();

            if (optionalCatalogResponse.isPresent()) {
                for (Tariffs tariff : optionalCatalogResponse.get().getTariffs()) {
                    for (TariffsProductDetail tariffsProductDetail : tariff.getProductDetail()) {
                        mapperTxtTarifas.put(tariffsProductDetail.getId(), tariffsProductDetail.getName());

                        listTarifas.add(new SelectItem(tariffsProductDetail.getId(), tariffsProductDetail.getName()));

                        List<SelectItem> selectItemBonos = new ArrayList<>();

                        for (AdditionalBonds additionalBonds : tariffsProductDetail.getAdditionalBonds()) {
                            mapperTxtBonos.put(additionalBonds.getId(), additionalBonds.getName());

                            selectItemBonos.add(new SelectItem(additionalBonds.getId(), additionalBonds.getName()));
                        }

                        mapperTarifaBonos.put(tariffsProductDetail.getId(), selectItemBonos);
                    }
                }
            }
        } else {
            for (TarifaTelefoniaDTO tariff : masMovilBusiness.productos("*", false)) {
                mapperTxtTarifas.put(tariff.getNombreTarifa(), tariff.getDescripcion());

                listTarifas.add(new SelectItem(tariff.getNombreTarifa(), tariff.getDescripcion()));

                List<SelectItem> selectItemBonos = new ArrayList<>();

                for (BonoDTO bono : tariff.getBonosOpcionales()) {
                    mapperTxtBonos.put(bono.getId(), bono.getNombre());

                    selectItemBonos.add(new SelectItem(bono.getId(), bono.getNombre()));
                }

                mapperTarifaBonos.put(tariff.getNombreTarifa(), selectItemBonos);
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
            if (mapperTxtBonos.containsKey(servicioMasMovil.getRefMasMovil())) {
                return mapperTxtBonos.get(servicioMasMovil.getRefMasMovil());
            }
        } else if (servicioMasMovil.getIndTarifa().equals(MasMovilTarifTypeEnum.TARIFA.ordinal())) {
            if (mapperTxtTarifas.containsKey(servicioMasMovil.getRefMasMovil())) {
                return mapperTxtTarifas.get(servicioMasMovil.getRefMasMovil());
            }
        }

        return servicioMasMovil.getRefMasMovil();
    }

    public void tarifaChangeListener() {
        try {
            codBonoMasMovilSelected = null;
            listBonos = new ArrayList<>();

            if (!mapperTarifaBonos.containsKey(codTarifaMasMovilSelected)) {
                return;
            }

            listBonos = mapperTarifaBonos.get(codTarifaMasMovilSelected);

        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void guardar() {
        try {
            guardarBono();
            guardarTarifa();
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

    private void guardarBono() throws BusinessException, RuleException {
        if (codBonoMasMovilSelected != null) {
            servicioMasMovilPRBusiness
                    .create(new ServicioMasMovilPRDTO(codServicioSelected, codBonoMasMovilSelected, MasMovilTarifTypeEnum.BONO.ordinal()));
        }
    }

    private void guardarTarifa() throws BusinessException, RuleException {
        servicioMasMovilPRBusiness
                .create(new ServicioMasMovilPRDTO(codServicioSelected, codTarifaMasMovilSelected, MasMovilTarifTypeEnum.TARIFA.ordinal()));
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

    public void setServicioMasMovilPRBusiness(IServicioMasMovilPRBusiness servicioMasMovilPRBusiness) {
        this.servicioMasMovilPRBusiness = servicioMasMovilPRBusiness;
    }

    public void setServiciosMKBusiness(IServiciosMKBusiness serviciosMKBusiness) {
        this.serviciosMKBusiness = serviciosMKBusiness;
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

    public List<SelectItem> getListTarifas() {
        return listTarifas;
    }

    public void setListTarifas(List<SelectItem> listTarifas) {
        this.listTarifas = listTarifas;
    }

    public List<SelectItem> getListBonos() {
        return listBonos;
    }

    public void setListBonos(List<SelectItem> listBonos) {
        this.listBonos = listBonos;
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

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setMasMovilCommunityBusiness(IMasMovilCommunityBusiness masMovilCommunityBusiness) {
        this.masMovilCommunityBusiness = masMovilCommunityBusiness;
    }
}
