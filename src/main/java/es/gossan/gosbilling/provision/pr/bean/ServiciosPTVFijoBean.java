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
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IServiciosMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.provision.pr.bean.dto.PantallaServicioPTVFijoPRDTO;
import es.gossan.gosbilling.provision.pr.business.IServicioPTVFijoPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.ServicioPTVFijoPRDTO;

public class ServiciosPTVFijoBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = 4350221775972781390L;

    private static final Logger logger = Logger.getLogger(ServiciosPTVFijoBean.class);

    private IServicioPTVFijoPRBusiness servicioPTVFijoPRBusiness;
    private IServiciosMKBusiness serviciosMKBusiness;

    private List<PantallaServicioPTVFijoPRDTO> listPantallaServicioPTVFijo = null;
    private PantallaServicioPTVFijoPRDTO pantallaServicioPTVFijoSelected = null;

    private List<ServiciosMKDTO> listServicio = null;

    private Long codServicioSelected;

    private Map<Long, String> mapperTxtServicio = null;

    @Override
    public void init() {
        try {
            listServicio = serviciosMKBusiness.findAll(null);

            cargarMapperTxtServicio();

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
        List<ServicioPTVFijoPRDTO> listServicioPTV = servicioPTVFijoPRBusiness.findAll(null);
        Long id = 0l;
        listPantallaServicioPTVFijo = new ArrayList<>();
        for (ServicioPTVFijoPRDTO servicioPTV : listServicioPTV) {
            listPantallaServicioPTVFijo.add(new PantallaServicioPTVFijoPRDTO(servicioPTV.getCodServicio(), txtServicio(servicioPTV), id++));
        }
    }

    private void cargarMapperTxtServicio() {
        mapperTxtServicio = new HashMap<>();
        for (ServiciosMKDTO servicio : listServicio) {
            mapperTxtServicio.put(servicio.getId(), servicio.getName());
        }
    }

    private String txtServicio(ServicioPTVFijoPRDTO servicioPTV) {
        if (mapperTxtServicio.containsKey(servicioPTV.getCodServicio())) {
            return mapperTxtServicio.get(servicioPTV.getCodServicio());
        }
        return "";
    }

    public void guardar() {
        try {
            servicioPTVFijoPRBusiness.create(new ServicioPTVFijoPRDTO(codServicioSelected));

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
            servicioPTVFijoPRBusiness.delete(pantallaServicioPTVFijoSelected);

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

    public List<PantallaServicioPTVFijoPRDTO> getListPantallaServicioPTVFijo() {
        return listPantallaServicioPTVFijo;
    }

    public void setListPantallaServicioPTVFijo(List<PantallaServicioPTVFijoPRDTO> listPantallaServicioPTVFijo) {
        this.listPantallaServicioPTVFijo = listPantallaServicioPTVFijo;
    }

    public PantallaServicioPTVFijoPRDTO getPantallaServicioPTVFijoSelected() {
        return pantallaServicioPTVFijoSelected;
    }

    public void setPantallaServicioPTVFijoSelected(PantallaServicioPTVFijoPRDTO pantallaServicioPTVFijoSelected) {
        this.pantallaServicioPTVFijoSelected = pantallaServicioPTVFijoSelected;
    }

    public List<ServiciosMKDTO> getListServicio() {
        return listServicio;
    }

    public void setListServicio(List<ServiciosMKDTO> listServicio) {
        this.listServicio = listServicio;
    }

    public Long getCodServicioSelected() {
        return codServicioSelected;
    }

    public void setCodServicioSelected(Long codServicioSelected) {
        this.codServicioSelected = codServicioSelected;
    }

    public static long getSerialversionuid() {
        return serialVersionUID;
    }

    public static Logger getLogger() {
        return logger;
    }

    public IServicioPTVFijoPRBusiness getServicioPTVFijoPRBusiness() {
        return servicioPTVFijoPRBusiness;
    }

    public void setServicioPTVFijoPRBusiness(IServicioPTVFijoPRBusiness servicioPTVFijoPRBusiness) {
        this.servicioPTVFijoPRBusiness = servicioPTVFijoPRBusiness;
    }
}
