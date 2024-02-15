package es.gossan.gosbilling.provision.pr.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IServiciosMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.integration.alea.golix.business.IGolixBusiness;
import es.gossan.gosbilling.provision.pr.bean.dto.PantallaServicioGolixPRDTO;
import es.gossan.gosbilling.provision.pr.business.IServicioGolixPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.ServicioGolixPRDTO;

public class ServicioGolixBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = 9133236977427010684L;

    private static final Logger logger = Logger.getLogger(ServicioGolixBean.class);

    private IServicioGolixPRBusiness servicioGolixPRBusiness;
    private IServiciosMKBusiness serviciosMKBusiness;
    private IGolixBusiness golixBusiness;

    private List<PantallaServicioGolixPRDTO> list = null;
    private List<PantallaServicioGolixPRDTO> filteredItems = null;
    private List<String> templates = null;

    @Override
    public void init() {
        try {
            templates = golixBusiness.templates();

            cargarList();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } finally {
            if (templates == null) {
                templates = new ArrayList<>();
            }
        }
    }

    private Map<Long, ServicioGolixPRDTO> servicioGolixList2Map(List<ServicioGolixPRDTO> listServicioGolix) {
        Map<Long, ServicioGolixPRDTO> mapa = new HashMap<>();

        for (ServicioGolixPRDTO servicioGolixLoop : listServicioGolix) {
            mapa.put(servicioGolixLoop.getServicio().getId(), servicioGolixLoop);
        }

        return mapa;
    }

    private void cargarList() throws BusinessException, RuleException {
        ServicioGolixPRDTO servicioGolix;

        list = new ArrayList<>();

        Map<Long, ServicioGolixPRDTO> mapServicioGolix;
        mapServicioGolix = servicioGolixList2Map(servicioGolixPRBusiness.findAll(null));

        List<ServiciosMKDTO> listServicios = serviciosMKBusiness.findAll(null);

        for (ServiciosMKDTO serviciosLoop : listServicios) {
            servicioGolix = new ServicioGolixPRDTO();

            if (mapServicioGolix.containsKey(serviciosLoop.getId())) {
                servicioGolix = mapServicioGolix.get(serviciosLoop.getId());
            }

            servicioGolix.setServicio(serviciosLoop);

            list.add(servicioGolixToPantallaServicioGolix(servicioGolix));
        }
    }

    public void guardar() {
        try {
            ServicioGolixPRDTO servicioGolix;
            Map<Long, ServicioGolixPRDTO> mapCambios = new HashMap<>();
            List<ServicioGolixPRDTO> listDelete = new ArrayList<>();
            List<ServicioGolixPRDTO> listGuardar = new ArrayList<>();

            for (PantallaServicioGolixPRDTO pantallaServicioGolixLoop : list) {
                servicioGolix = pantallaServicioGolixToServicioGolix(pantallaServicioGolixLoop);

                if (!servicioGolix.equals(pantallaServicioGolixLoop.getOriginal())) {

                    listDelete.add(servicioGolix);

                    if (!(StringUtils.isBlank(pantallaServicioGolixLoop.getTemplate()) //
                            && !pantallaServicioGolixLoop.getbCatv() //
                            && !pantallaServicioGolixLoop.getbIptv() //
                            && !pantallaServicioGolixLoop.getbVoip() //
                            && !pantallaServicioGolixLoop.getbCustom1()//
                            && !pantallaServicioGolixLoop.getbCustom2() //
                            && !pantallaServicioGolixLoop.getbCustom3())) {

                        listGuardar.add(servicioGolix);

                        mapCambios.put(servicioGolix.getServicio().getId(), servicioGolix);
                    } else {
                        mapCambios.put(servicioGolix.getServicio().getId(), new ServicioGolixPRDTO());
                    }
                }
            }

            if (!listDelete.isEmpty()) {
                servicioGolixPRBusiness.deleteAll(listDelete);
            }

            if (!listGuardar.isEmpty()) {
                servicioGolixPRBusiness.createAll(listGuardar);
            }

            // Una vez que se han guardado los cambios, actualizamos para cargar en cada registro el nuevo valor de la propiedad original
            for (PantallaServicioGolixPRDTO pantallaServicioGolixLoop : list) {
                if (mapCambios.containsKey(pantallaServicioGolixLoop.getServicio().getId())) {
                    pantallaServicioGolixLoop.setOriginal(mapCambios.get(pantallaServicioGolixLoop.getServicio().getId()));
                }
            }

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

    private PantallaServicioGolixPRDTO servicioGolixToPantallaServicioGolix(ServicioGolixPRDTO servicioGolix) {
        PantallaServicioGolixPRDTO pantallaServicioGolix = new PantallaServicioGolixPRDTO();

        pantallaServicioGolix.setbCatv(servicioGolix.getbCatv());
        pantallaServicioGolix.setbCustom1(servicioGolix.getbCustom1());
        pantallaServicioGolix.setbCustom2(servicioGolix.getbCustom2());
        pantallaServicioGolix.setbCustom3(servicioGolix.getbCustom3());
        pantallaServicioGolix.setbIptv(servicioGolix.getbIptv());
        pantallaServicioGolix.setbVoip(servicioGolix.getbVoip());
        pantallaServicioGolix.setServicio(servicioGolix.getServicio());
        pantallaServicioGolix.setTemplate(servicioGolix.getTemplate());
        pantallaServicioGolix.setOriginal(UtilsEnum.instance.clone(servicioGolix));

        return pantallaServicioGolix;
    }

    private ServicioGolixPRDTO pantallaServicioGolixToServicioGolix(PantallaServicioGolixPRDTO pantallaServicioGolix) {
        ServicioGolixPRDTO servicioGolix = new ServicioGolixPRDTO();

        servicioGolix.setbCatv(pantallaServicioGolix.getbCatv());
        servicioGolix.setbCustom1(pantallaServicioGolix.getbCustom1());
        servicioGolix.setbCustom2(pantallaServicioGolix.getbCustom2());
        servicioGolix.setbCustom3(pantallaServicioGolix.getbCustom3());
        servicioGolix.setbIptv(pantallaServicioGolix.getbIptv());
        servicioGolix.setbVoip(pantallaServicioGolix.getbVoip());
        servicioGolix.setServicio(pantallaServicioGolix.getServicio());
        servicioGolix.setTemplate(pantallaServicioGolix.getTemplate());

        return servicioGolix;
    }

    public IServicioGolixPRBusiness getServicioGolixPRBusiness() {
        return servicioGolixPRBusiness;
    }

    public void setServicioGolixPRBusiness(IServicioGolixPRBusiness servicioGolixPRBusiness) {
        this.servicioGolixPRBusiness = servicioGolixPRBusiness;
    }

    public List<PantallaServicioGolixPRDTO> getList() {
        return list;
    }

    public void setList(List<PantallaServicioGolixPRDTO> list) {
        this.list = list;
    }

    public IGolixBusiness getGolixBusiness() {
        return golixBusiness;
    }

    public void setGolixBusiness(IGolixBusiness golixBusiness) {
        this.golixBusiness = golixBusiness;
    }

    public List<String> getTemplates() {
        return templates;
    }

    public void setTemplates(List<String> templates) {
        this.templates = templates;
    }

    public IServiciosMKBusiness getServiciosMKBusiness() {
        return serviciosMKBusiness;
    }

    public void setServiciosMKBusiness(IServiciosMKBusiness serviciosMKBusiness) {
        this.serviciosMKBusiness = serviciosMKBusiness;
    }

    public List<PantallaServicioGolixPRDTO> getFilteredItems() {
        return filteredItems;
    }

    public void setFilteredItems(List<PantallaServicioGolixPRDTO> filteredItems) {
        this.filteredItems = filteredItems;
    }
}
