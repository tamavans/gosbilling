package es.gossan.gosbilling.tarificacion.ra.bean;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.jsf.utils.WrapperDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.llamadas.ra.business.ICarrierRABusiness;
import es.gossan.gosbilling.llamadas.ra.dto.CarrierRADTO;
import es.gossan.gosbilling.tarificacion.ra.business.IAsigImportesRABusiness;
import es.gossan.gosbilling.tarificacion.ra.business.IPlanTarifRABusiness;
import es.gossan.gosbilling.tarificacion.ra.business.IRedondeoRABusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.AsigImportesRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.PlanTarifRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.RedondeoRADTO;

public class EditarPlanTarifBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -8106278609787567285L;

    private static final Logger logger = Logger.getLogger(EditarPlanTarifBean.class);

    private IAsigImportesRABusiness asigImportesRABusiness;
    private IRedondeoRABusiness redondeoRABusiness;
    private IPlanTarifRABusiness planTarifRABusiness;
    private ICarrierRABusiness carrierRABusiness;

    private PlanTarifRADTO plan;
    private List<AsigImportesRADTO> list;
    private List<AsigImportesRADTO> filteredItems;
    private boolean sales = true;
    private boolean error = false;

    @Override
    public void init() {
        String codPlanTarif = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());

        list = null;

        if (!StringUtils.isBlank(codPlanTarif)) {
            try {

                try {
                    plan = planTarifRABusiness.findById(new PlanTarifRADTO(codPlanTarif));
                } catch (RuleException re) {
                    plan = null;
                }
                if (plan == null) {
                    CarrierRADTO c = new CarrierRADTO(Long.parseLong(codPlanTarif));
                    c = carrierRABusiness.findById(c);
                    plan = new PlanTarifRADTO(String.valueOf(c.getId()));
                    plan.setName(c.getName());
                    plan.setProducto(c.getProducto());
                    sales = false;
                }

                list = asigImportesRABusiness.find(new AsigImportesRADTO(StringUtils.trim(codPlanTarif)));
                if (list != null && !list.isEmpty()) {
                    // recuperar para cada plan el redondeo;
                    // cachemamoss el redonde se comparte por tipo de llamada y tarifa para cada plan
                    Map<String, WrapperDTO<RedondeoRADTO, Boolean>> map = new HashMap<String, WrapperDTO<RedondeoRADTO, Boolean>>();
                    List<RedondeoRADTO> lred = null;
                    String key = null;

                    long idcount = 0;
                    for (AsigImportesRADTO i : list) {

                        if (StringUtils.equalsIgnoreCase("IPR", i.getTarifa().getCodTarifa())) {
                            i.getTarifa().setName(
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_PLAN_TARIFARIO_CO_TARIFA_IPRV));
                        } else {
                            if (StringUtils.equalsIgnoreCase("PRV", i.getTarifa().getCodTarifa())) {
                                i.getTarifa().setName(
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_PLAN_TARIFARIO_CO_TARIFA_PRV));

                            } else {
                                if (StringUtils.equalsIgnoreCase("LOC", i.getTarifa().getCodTarifa())) {
                                    i.getTarifa()
                                            .setName(
                                                    UtilsMessagesEnum.instance
                                                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_PLAN_TARIFARIO_CO_TARIFA_LOC));
                                } else {
                                    if (StringUtils.equalsIgnoreCase("LCI", i.getTarifa().getCodTarifa())) {
                                        i.getTarifa().setName(
                                                UtilsMessagesEnum.instance
                                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_PLAN_TARIFARIO_CO_TARIFA_LCI));
                                    } else {
                                        i.getTarifa().setName(i.getTarifa().getCodTarifa());
                                    }
                                }
                            }
                        }

                        if (StringUtils.isBlank(i.getTipollamada().getName())) {
                            error = true;
                            throw new RuleException(
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_PLAN_TARIFARIO_FALTA_TIP_LLAMADA),
                                    new BusinessException("FALTA TIPO LLAMADA", UtilsEnum.instance.toStringObject(i)));
                        }

                        i.setId(++idcount);
                        key = getHashKey(i, true);
                        if (!map.containsKey(key)) {
                            lred = redondeoRABusiness.find(new RedondeoRADTO(i.getProducto(), i.getPlantarif(), i.getTipollamada(), i.getTarifa(), i
                                    .getCodVigencia()));
                            if (lred != null && !lred.isEmpty()) {
                                i.setRedondeo(new WrapperDTO<RedondeoRADTO, Boolean>(lred.get(0), false));
                                map.put(key, i.getRedondeo());
                            } else {
                                key = getHashKey(i, false);
                                try {
                                    if (!map.containsKey(key)) {
                                        lred = redondeoRABusiness.find(new RedondeoRADTO(i.getProducto(), i.getPlantarif(), i.getTipollamada(), null,
                                                i.getCodVigencia()));
                                        i.setRedondeo(new WrapperDTO<RedondeoRADTO, Boolean>(new RedondeoRADTO(), false));

                                        if (lred != null && !lred.isEmpty()) {
                                            map.put(key, new WrapperDTO<RedondeoRADTO, Boolean>(lred.get(0), false));
                                            BeanUtils.copyProperties(i.getRedondeo().getDto(), lred.get(0));
                                            // el imp generico marca en el negocio si se inserta o actualiza
                                            i.getRedondeo().getDto().setImpGenerico(i.getRedondeo().getDto().getImpEstablecimiento());
                                        } else {
                                            throw new Exception("No existe establecimiento de llamada: ");
                                        }
                                    } else {
                                        i.setRedondeo(new WrapperDTO<RedondeoRADTO, Boolean>(new RedondeoRADTO(), false));
                                        BeanUtils.copyProperties(i.getRedondeo().getDto(), map.get(key).getDto());
                                        // el imp generico marca en el negocio si se inserta o actualiza
                                        i.getRedondeo().getDto().setImpGenerico(i.getRedondeo().getDto().getImpEstablecimiento());
                                    }
                                } catch (Exception ex) {
                                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception(ex.getMessage()
                                            + UtilsEnum.instance.toStringObject(i), ex));
                                }
                            }
                        } else {
                            i.setRedondeo(map.get(key));
                        }
                    }
                }

            } catch (BusinessException e) {
                list = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                list = null;
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    private String getHashKey(AsigImportesRADTO a, boolean incluirTarifa) {
        if (a == null)
            return null;
        return String.valueOf(a.getProducto().getId()) + a.getPlantarif().getCodPlantarif() + String.valueOf(a.getTipollamada().getId())
                + ((incluirTarifa) ? a.getTarifa().getCodTarifa() : "-sinTarifa");
    }

    public String guardar() {
        String outcome = null;

        if (list != null && !list.isEmpty()) {
            // validamos que los importes sean >=0 y que estén informados.
            boolean valido = true;

            for (AsigImportesRADTO importe : list) {
                if (importe.getRedondeo() != null) {
                    if (importe.getRedondeo().getDto().getImpGenerico() == null
                            && (importe.getRedondeo().getDto().getImpEstablecimiento() == null || importe.getRedondeo().getDto()
                                    .getImpEstablecimiento().doubleValue() < 0)) {
                        valido = false;
                        FacesContext.getCurrentInstance().addMessage(
                                null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                        FinalKeyPropertiesEnum.MESSAGE_EDITAR_PLAN_TARIFARIO_VAL_ESTABLE, String.valueOf(importe.getId()))));
                        // Tipo de llamada: {0} con Tarifa: {1} con Franja Horaria {2} y Consumo {3} no es válido
                        // Error en el tipo llamada '' franja '': El establecimiento de llamada debe ser mayor que 0
                    }
                }
                if (importe.getImpFraccion() == null || importe.getImpFraccion().doubleValue() < 0) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                    FinalKeyPropertiesEnum.MESSAGE_EDITAR_PLAN_TARIFARIO_VAL_IMPORTE, String.valueOf(importe.getId()))));
                }
            }

            if (valido) {
                try {
                    asigImportesRABusiness.modifyAll(list);
                    outcome = StaticRed.BUSCAR_PLANTARIF + StaticRed.JSF_STATIC_REDIRECT;
                } catch (BusinessException e) {
                    recuperarRedondeoProcesados();
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                } catch (RuleException e) {
                    recuperarRedondeoProcesados();
                    logger.debug(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                }
            }

        }
        return outcome;
    }

    private void recuperarRedondeoProcesados() {
        if (list != null && !list.isEmpty()) {
            for (AsigImportesRADTO imp : list) {
                imp.getRedondeo().setValue(Boolean.FALSE);
            }
        }
    }

    /**
     * @return the asigImportesRABusiness
     */
    public IAsigImportesRABusiness getAsigImportesRABusiness() {
        return asigImportesRABusiness;
    }

    /**
     * @param asigImportesRABusiness
     *            the asigImportesRABusiness to set
     */
    public void setAsigImportesRABusiness(IAsigImportesRABusiness asigImportesRABusiness) {
        this.asigImportesRABusiness = asigImportesRABusiness;
    }

    /**
     * @return the redondeoRABusiness
     */
    public IRedondeoRABusiness getRedondeoRABusiness() {
        return redondeoRABusiness;
    }

    /**
     * @param redondeoRABusiness
     *            the redondeoRABusiness to set
     */
    public void setRedondeoRABusiness(IRedondeoRABusiness redondeoRABusiness) {
        this.redondeoRABusiness = redondeoRABusiness;
    }

    /**
     * @return the list
     */
    public List<AsigImportesRADTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<AsigImportesRADTO> list) {
        this.list = list;
    }

    /**
     * @return the filteredItems
     */
    public List<AsigImportesRADTO> getFilteredItems() {
        return filteredItems;
    }

    /**
     * @param filteredItems
     *            the filteredItems to set
     */
    public void setFilteredItems(List<AsigImportesRADTO> filteredItems) {
        this.filteredItems = filteredItems;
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
     * @return the plan
     */
    public PlanTarifRADTO getPlan() {
        return plan;
    }

    /**
     * @param plan
     *            the plan to set
     */
    public void setPlan(PlanTarifRADTO plan) {
        this.plan = plan;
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
     * @return the sales
     */
    public boolean isSales() {
        return sales;
    }

    /**
     * @param sales
     *            the sales to set
     */
    public void setSales(boolean sales) {
        this.sales = sales;
    }

    /**
     * @return the error
     */
    public boolean isError() {
        return error;
    }

    /**
     * @param error
     *            the error to set
     */
    public void setError(boolean error) {
        this.error = error;
    }
}
