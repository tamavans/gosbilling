package es.gossan.gosbilling.provision.pr.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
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
import es.gossan.it.masmovil.client.model.Promotions;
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
    private List<SelectItem> listTarifasType = null;
    private List<SelectItem> listBonos = null;
    private List<SelectItem> listPromos = null;

    private Long codServicioSelected;
    private String codTarifaMasMovilSelected;
    private String codTarifaTypeMasMovilSelected;
    private String codBonoMasMovilSelected;
    private String codPromoMasMovilSelected;

    private Map<Long, String> mapperTxtServicio = null;
    private Map<String, String> mapperTxtTarifas = null;
    private Map<String, String> mapperTxtBonos = null;
    private Map<String, String> mapperTxtPromos = null;
    private Map<String, List<SelectItem>> mapperTarifaTypes = null;
    private Map<String, List<SelectItem>> mapperTarifaBonos = null;
    private Map<String, List<SelectItem>> mapperTarifaPromos = null;

    /**
     * Se apunta si al menos se ha hecho un insert de una tarifa, bono o promocion para mostrar un mensaje de confirmación que no sea de error o
     * duplicidad
     */
    private boolean estadoInsertado = false;

    /**
     * Establecer el orden a mostrar los registros por el tipo de servicio (TARIFA, BONO, PROMOCION)
     */
    private Map<Integer, Integer> order = null;

    @Override
    public void init() {
        try {
            order = new HashMap<>();
            order.put(MasMovilTarifTypeEnum.TARIFA.ordinal(), 0);
            order.put(MasMovilTarifTypeEnum.BONO.ordinal(), 1);
            order.put(MasMovilTarifTypeEnum.PROMOCION.ordinal(), 2);

            listServicio = serviciosMKBusiness.findAll(null);

            cargarMapperTxtServicio();

            cargarMappersTxtMasMovil();

            ordenarSelectItems(listTarifas);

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

        Collections.sort(listPantallaServicioMasMovil, new Comparator<PantallaServicioMasMovilPRDTO>() {

            @Override
            public int compare(PantallaServicioMasMovilPRDTO o1, PantallaServicioMasMovilPRDTO o2) {

                if (o1.getTxtServicio() == null) {
                    return -1;
                }

                if (o2.getTxtServicio() == null) {
                    return 1;
                }

                int servicio = o1.getTxtServicio().compareTo(o2.getTxtServicio());

                // Si los literales de servicio son iguales se establece el orden por el tipo según el orden establecido en el mapa de orden
                if (servicio == 0) {
                    if (order.getOrDefault(o1.getIndTarifa(), -1) < order.getOrDefault(o2.getIndTarifa(), -1)) {
                        return -1;
                    }

                    if (order.getOrDefault(o1.getIndTarifa(), -1) > order.getOrDefault(o2.getIndTarifa(), -1)) {
                        return 1;
                    }

                    if (order.getOrDefault(o1.getIndTarifa(), -1) == order.getOrDefault(o2.getIndTarifa(), -1)) {
                        return 0;
                    }
                }

                return servicio;
            }

        });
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
        mapperTxtPromos = new HashMap<>();
        mapperTarifaTypes = new HashMap<>();
        mapperTarifaBonos = new HashMap<>();
        mapperTarifaPromos = new HashMap<>();
        listTarifasType = new ArrayList<>();
        listTarifas = new ArrayList<>();

        List<SelectItem> listTarifasTodas = new ArrayList<>();

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MASMOVIL_URL);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            Optional<CatalogResponse> optionalCatalogResponse = masMovilCommunityBusiness.getCatalogue();

            if (optionalCatalogResponse.isPresent()) {
                for (Tariffs tariff : optionalCatalogResponse.get().getTariffs()) {
                    listTarifas = new ArrayList<>();

                    for (TariffsProductDetail tariffsProductDetail : tariff.getProductDetail()) {
                        mapperTxtTarifas.put(tariffsProductDetail.getId(), tariffsProductDetail.getName().trim());

                        SelectItem tarifaItem = new SelectItem(tariffsProductDetail.getId(), tariffsProductDetail.getName().trim());
                        listTarifas.add(tarifaItem);
                        listTarifasTodas.add(tarifaItem);

                        List<SelectItem> selectItemBonos = new ArrayList<>();

                        if (tariffsProductDetail.getAdditionalBonds() != null && !tariffsProductDetail.getAdditionalBonds().isEmpty()) {
                            for (AdditionalBonds additionalBonds : tariffsProductDetail.getAdditionalBonds()) {
                                mapperTxtBonos.put(additionalBonds.getId(), additionalBonds.getName().trim());

                                selectItemBonos.add(new SelectItem(additionalBonds.getId(), additionalBonds.getName().trim()));
                            }

                            ordenarSelectItems(selectItemBonos);

                            mapperTarifaBonos.put(tariffsProductDetail.getId(), selectItemBonos);
                        }

                        List<SelectItem> selectItemPromos = new ArrayList<>();

                        if (tariffsProductDetail.getPromotions() != null && !tariffsProductDetail.getPromotions().isEmpty()) {
                            for (Promotions promo : tariffsProductDetail.getPromotions()) {
                                mapperTxtPromos.put(promo.getId(), promo.getNombre().trim());

                                selectItemPromos.add(new SelectItem(promo.getId(), promo.getNombre().trim()));
                            }

                            ordenarSelectItems(selectItemPromos);

                            mapperTarifaPromos.put(tariffsProductDetail.getId(), selectItemPromos);
                        }
                    }

                    listTarifasType.add(new SelectItem(tariff.getLabel(), tariff.getLabel()));

                    ordenarSelectItems(listTarifas);

                    mapperTarifaTypes.put(tariff.getLabel(), listTarifas);

                    listTarifas = new ArrayList<>();
                }

                ordenarSelectItems(listTarifasTodas);
                mapperTarifaTypes.put(null, listTarifasTodas);

                listTarifas = listTarifasTodas;
            }
        } else {
            for (TarifaTelefoniaDTO tariff : masMovilBusiness.productos("*", false)) {
                mapperTxtTarifas.put(tariff.getNombreTarifa(), tariff.getDescripcion().trim());

                listTarifas.add(new SelectItem(tariff.getNombreTarifa(), tariff.getDescripcion().trim()));

                List<SelectItem> selectItemBonos = new ArrayList<>();

                if (tariff.getBonosOpcionales() != null && !tariff.getBonosOpcionales().isEmpty()) {
                    for (BonoDTO bono : tariff.getBonosOpcionales()) {
                        mapperTxtBonos.put(bono.getId(), bono.getNombre().trim());

                        selectItemBonos.add(new SelectItem(bono.getId(), bono.getNombre()));
                    }
                    ordenarSelectItems(selectItemBonos);

                    mapperTarifaBonos.put(tariff.getNombreTarifa(), selectItemBonos);
                }
            }
        }
    }

    private void ordenarSelectItems(List<SelectItem> selectItemList) {
        Collections.sort(selectItemList, new Comparator<SelectItem>() {

            @Override
            public int compare(SelectItem o1, SelectItem o2) {
                return o1.getLabel().compareTo(o2.getLabel());
            }

        });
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
        } else if (servicioMasMovil.getIndTarifa().equals(MasMovilTarifTypeEnum.PROMOCION.ordinal())) {
            if (mapperTxtPromos.containsKey(servicioMasMovil.getRefMasMovil())) {
                return mapperTxtPromos.get(servicioMasMovil.getRefMasMovil());
            }
        }

        return servicioMasMovil.getRefMasMovil();
    }

    public void tarifaChangeListener() {
        try {
            codBonoMasMovilSelected = null;
            codPromoMasMovilSelected = null;
            listBonos = new ArrayList<>();
            listPromos = new ArrayList<>();

            if (mapperTarifaBonos.containsKey(codTarifaMasMovilSelected)) {
                listBonos = mapperTarifaBonos.get(codTarifaMasMovilSelected);
            }

            if (mapperTarifaPromos.containsKey(codTarifaMasMovilSelected)) {
                listPromos = mapperTarifaPromos.get(codTarifaMasMovilSelected);
            }

        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void tarifaTypeChangeListener() {
        try {
            codTarifaMasMovilSelected = null;
            // codTarifaTypeMasMovilSelected = null;
            codBonoMasMovilSelected = null;
            codPromoMasMovilSelected = null;

            listTarifas = new ArrayList<>();
            listBonos = new ArrayList<>();
            listPromos = new ArrayList<>();

            if (mapperTarifaTypes.containsKey(codTarifaTypeMasMovilSelected)) {
                listTarifas = mapperTarifaTypes.get(codTarifaTypeMasMovilSelected);
            }

        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void guardar() {
        this.estadoInsertado = false;
        try {
            guardarBono();
            guardarPromo();
            guardarTarifa();
            cargarListPantallaServicioMasMovil();

            if (this.estadoInsertado) {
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
                this.estadoInsertado = true;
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

    private void guardarPromo() {
        try {
            if (codPromoMasMovilSelected != null) {
                servicioMasMovilPRBusiness
                        .create(new ServicioMasMovilPRDTO(codServicioSelected, codPromoMasMovilSelected, MasMovilTarifTypeEnum.PROMOCION.ordinal()));
                this.estadoInsertado = true;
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
            this.estadoInsertado = true;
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

    public List<SelectItem> getListPromos() {
        return listPromos;
    }

    public void setListPromos(List<SelectItem> listPromos) {
        this.listPromos = listPromos;
    }

    public String getCodPromoMasMovilSelected() {
        return codPromoMasMovilSelected;
    }

    public void setCodPromoMasMovilSelected(String codPromoMasMovilSelected) {
        this.codPromoMasMovilSelected = codPromoMasMovilSelected;
    }

    public List<SelectItem> getListTarifasType() {
        return listTarifasType;
    }

    public String getCodTarifaTypeMasMovilSelected() {
        return codTarifaTypeMasMovilSelected;
    }

    public void setCodTarifaTypeMasMovilSelected(String codTarifaTypeMasMovilSelected) {
        this.codTarifaTypeMasMovilSelected = codTarifaTypeMasMovilSelected;
    }
}
