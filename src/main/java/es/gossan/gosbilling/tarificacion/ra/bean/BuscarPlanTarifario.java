package es.gossan.gosbilling.tarificacion.ra.bean;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.model.StreamedContent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.file.GosStreamedContent;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.ge.business.IProductoGEBusiness;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;
import es.gossan.gosbilling.llamadas.ra.business.ICarrierRABusiness;
import es.gossan.gosbilling.llamadas.ra.dto.CarrierRADTO;
import es.gossan.gosbilling.tarificacion.ra.business.IPlanTarifRABusiness;
import es.gossan.gosbilling.tarificacion.ra.business.ITipPlanTarifRABusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.PlanTarifRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.TipPlanTarifRADTO;

/**
 * Busca los planes tarifario y permite su exportación.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class BuscarPlanTarifario extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2028665182775330769L;

    private Logger logger = Logger.getLogger(BuscarPlanTarifario.class);

    private IPlanTarifRABusiness planTarifRABusiness;
    private IProductoGEBusiness productoGEBusiness;
    private ITipPlanTarifRABusiness tipPlanTarifRABusiness;
    private ICarrierRABusiness carrierRABusiness;

    private List<PlanTarifRADTO> list = null;
    private PlanTarifRADTO filtro = null;
    private PlanTarifRADTO selected = null;
    private List<SelectItem> productos;
    private List<SelectItem> tipoPlan;
    private Integer size;
    private StreamedContent file;
    private Boolean carrier;

    @Override
    public void init() {
        filtro = new PlanTarifRADTO();
        filtro.setProducto(new ProductoGEDTO());
        filtro.setTipPlanTarifRADTO(new TipPlanTarifRADTO());

        carrier = Boolean.FALSE;
        try {
            carrier = !StringUtils.isEmpty(JSFUtils.instance.getParameter(AttributeEnum.CARRIER.name().toLowerCase()));
            if (!carrier) {
                productos = UtilsEnum.instance.parser2SelectItem(productoGEBusiness.findAll(null));
                tipoPlan = new ArrayList<SelectItem>();
                List<TipPlanTarifRADTO> ilist = tipPlanTarifRABusiness.findAll(null);
                if (ilist != null && !ilist.isEmpty()) {
                    for (TipPlanTarifRADTO item : ilist) {
                        tipoPlan.add(new SelectItem(item.getTipPlanTarif(), item.getName()));
                    }
                }
                ilist = null;
            } else {
                List<CarrierRADTO> clist = carrierRABusiness.findAll(null);
                if (clist != null && !clist.isEmpty()) {
                    list = new ArrayList<PlanTarifRADTO>();
                    PlanTarifRADTO p = null;
                    for (CarrierRADTO item : clist) {
                        p = new PlanTarifRADTO(String.valueOf(item.getId()));
                        p.setName(item.getName());
                        list.add(p);
                    }
                }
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

    public void buscar(ActionEvent evt) {
        try {
            size = 0;
            if (!StringUtils.isBlank(filtro.getCodPlantarif())) {
                filtro.setCodPlantarif("%" + filtro.getCodPlantarif() + "%");
            }
            if (!StringUtils.isBlank(filtro.getName())) {
                filtro.setName("%" + filtro.getName() + "%");
            }
            list = planTarifRABusiness.find(filtro);

            if (list != null && !list.isEmpty()) {
                size = list.size();
            } else {
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SEARCH_EMPTY)));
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

    public void exportarFichero(ActionEvent evt) {
        if (selected != null) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddhhmm");
                InputStream is = planTarifRABusiness.exportarPlanTarifario(selected);
                file = new GosStreamedContent(is, sdf.format(new Date()) + ".txt", "text/plain");
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
    }

    public void exportarFicheroEXCEL(ActionEvent evt) {
        if (selected != null) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddhhmm");
                InputStream is = planTarifRABusiness.exportarPlanTarifarioEXCEL(selected);
                file = new GosStreamedContent(is, sdf.format(new Date()) + ".xls", "application/vnd.ms-excel");
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
    }

    public String editarPlanTarifario() {
        if (selected != null && !StringUtils.isBlank(selected.getCodPlantarif())) {
            return StaticRed.EDITAR_PLAN_TARIFARIO + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                    + selected.getCodPlantarif();
        }
        return null;
    }

    /**
     * @return the planTarifRABusiness
     */
    public IPlanTarifRABusiness getPlanTarifRABusiness() {
        return planTarifRABusiness;
    }

    /**
     * @param planTarifRABusiness
     *            the planTarifRABusiness to set
     */
    public void setPlanTarifRABusiness(IPlanTarifRABusiness planTarifRABusiness) {
        this.planTarifRABusiness = planTarifRABusiness;
    }

    /**
     * @return the productoGEBusiness
     */
    public IProductoGEBusiness getProductoGEBusiness() {
        return productoGEBusiness;
    }

    /**
     * @param productoGEBusiness
     *            the productoGEBusiness to set
     */
    public void setProductoGEBusiness(IProductoGEBusiness productoGEBusiness) {
        this.productoGEBusiness = productoGEBusiness;
    }

    /**
     * @return the tipPlanTarifRABusiness
     */
    public ITipPlanTarifRABusiness getTipPlanTarifRABusiness() {
        return tipPlanTarifRABusiness;
    }

    /**
     * @param tipPlanTarifRABusiness
     *            the tipPlanTarifRABusiness to set
     */
    public void setTipPlanTarifRABusiness(ITipPlanTarifRABusiness tipPlanTarifRABusiness) {
        this.tipPlanTarifRABusiness = tipPlanTarifRABusiness;
    }

    /**
     * @return the list
     */
    public List<PlanTarifRADTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<PlanTarifRADTO> list) {
        this.list = list;
    }

    /**
     * @return the filtro
     */
    public PlanTarifRADTO getFiltro() {
        return filtro;
    }

    /**
     * @param filtro
     *            the filtro to set
     */
    public void setFiltro(PlanTarifRADTO filtro) {
        this.filtro = filtro;
    }

    /**
     * @return the selected
     */
    public PlanTarifRADTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(PlanTarifRADTO selected) {
        this.selected = selected;
    }

    /**
     * @return the productos
     */
    public List<SelectItem> getProductos() {
        return productos;
    }

    /**
     * @param productos
     *            the productos to set
     */
    public void setProductos(List<SelectItem> productos) {
        this.productos = productos;
    }

    /**
     * @return the tipoPlan
     */
    public List<SelectItem> getTipoPlan() {
        return tipoPlan;
    }

    /**
     * @param tipoPlan
     *            the tipoPlan to set
     */
    public void setTipoPlan(List<SelectItem> tipoPlan) {
        this.tipoPlan = tipoPlan;
    }

    /**
     * @return the size
     */
    public Integer getSize() {
        return size;
    }

    /**
     * @param size
     *            the size to set
     */
    public void setSize(Integer size) {
        this.size = size;
    }

    /**
     * @return the file
     */
    public StreamedContent getFile() {
        return file;
    }

    /**
     * @param file
     *            the file to set
     */
    public void setFile(StreamedContent file) {
        this.file = file;
    }

    /**
     * @return the carrierRABusiness
     */
    public ICarrierRABusiness getCarrierRABusiness() {
        return carrierRABusiness;
    }

    /**
     * @param carrierRABusiness
     *            the carrierRABusiness to set
     */
    public void setCarrierRABusiness(ICarrierRABusiness carrierRABusiness) {
        this.carrierRABusiness = carrierRABusiness;
    }

    /**
     * @return the carrier
     */
    public Boolean getCarrier() {
        return carrier;
    }

    /**
     * @param carrier
     *            the carrier to set
     */
    public void setCarrier(Boolean carrier) {
        this.carrier = carrier;
    }

}
