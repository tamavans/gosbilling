package es.gossan.gosbilling.facturas.bi.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.facturas.bi.business.ICiclosBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;

public class BuscarCiclosBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -8004864614872776925L;
    private static final Logger logger = Logger.getLogger(BuscarCiclosBean.class);

    private ICiclosBIBusiness ciclosBIBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;

    private List<CiclosBIDTO> list;
    private List<SelectItem> periodicidad;
    private CiclosBIDTO filtro;
    private CiclosBIDTO selected;
    private List<PeriodosBIDTO> periodosSeleccionado;

    @Override
    public void init() {
        filtro = new CiclosBIDTO();
        periodicidad = new ArrayList<SelectItem>();
        for (TiposCicloEnum item : TiposCicloEnum.values()) {
            if (item.isVisible()) {
                periodicidad.add(new SelectItem(item.getValor(), item.getLabel()));
            }
        }
    }

    public String alta() {
        return StaticRed.ALTA_CICLOS_BI + StaticRed.JSF_STATIC_REDIRECT;
    }

    public String modificar() {
        String outcome = null;
        if (selected != null && selected.getId() != null) {
            outcome = StaticRed.ALTA_CICLOS_BI + StaticRed.JSF_STATIC_REDIRECT + StaticRed.AND + AttributeEnum.ID.name().toLowerCase() + "="
                    + selected.getId();
        }
        return outcome;
    }

    public String generarPeriodo() {
        String outcome = null;
        if (selected != null && selected.getId() != null) {
            outcome = StaticRed.GENERAR_PERIODOS_BI + StaticRed.JSF_STATIC_REDIRECT + StaticRed.AND + AttributeEnum.ID.name().toLowerCase() + "="
                    + selected.getId();
        }
        return outcome;
    }

    public void eliminar(ActionEvent evt) {
        if (selected != null) {
            try {
                ciclosBIBusiness.delete(selected);
                list.remove(selected); // Borrado lógico.
            } catch (RuleException e) {
                list = null;
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            } catch (BusinessException e) {
                list = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
    }

    public void buscar(ActionEvent evt) {
        try {
            if (!StringUtils.isBlank(filtro.getName())) {
                filtro.setName("%" + filtro.getName() + "%");
            } else {
                filtro.setName(null);
            }
            list = ciclosBIBusiness.find(filtro);
        } catch (RuleException e) {
            list = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (BusinessException e) {
            list = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void mostrarPeriodos(ActionEvent evt) {
        if (selected != null) {
            try {
                PeriodosBIDTO periodo = new PeriodosBIDTO();
                periodo.setCodCiclo(selected.getId());
                this.periodosSeleccionado = periodosBIBusiness.find(periodo);
            } catch (RuleException e) {
                list = null;
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            } catch (BusinessException e) {
                list = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
    }

    public String editarPeriodos() {
        String outcome = null;
        if (selected != null) {
            outcome = StaticRed.MODIFICAR_PERIODOS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                    + String.valueOf(selected.getId());
        }
        return outcome;
    }

    /**
     * @return the ciclosBIBusiness
     */
    public ICiclosBIBusiness getCiclosBIBusiness() {
        return ciclosBIBusiness;
    }

    /**
     * @param ciclosBIBusiness
     *            the ciclosBIBusiness to set
     */
    public void setCiclosBIBusiness(ICiclosBIBusiness ciclosBIBusiness) {
        this.ciclosBIBusiness = ciclosBIBusiness;
    }

    /**
     * @return the list
     */
    public List<CiclosBIDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<CiclosBIDTO> list) {
        this.list = list;
    }

    /**
     * @return the periodicidad
     */
    public List<SelectItem> getPeriodicidad() {
        return periodicidad;
    }

    /**
     * @param periodicidad
     *            the periodicidad to set
     */
    public void setPeriodicidad(List<SelectItem> periodicidad) {
        this.periodicidad = periodicidad;
    }

    /**
     * @return the filtro
     */
    public CiclosBIDTO getFiltro() {
        return filtro;
    }

    /**
     * @param filtro
     *            the filtro to set
     */
    public void setFiltro(CiclosBIDTO filtro) {
        this.filtro = filtro;
    }

    /**
     * @return the selected
     */
    public CiclosBIDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(CiclosBIDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the periodosSeleccionado
     */
    public List<PeriodosBIDTO> getPeriodosSeleccionado() {
        return periodosSeleccionado;
    }

    /**
     * @param periodosSeleccionado
     *            the periodosSeleccionado to set
     */
    public void setPeriodosSeleccionado(List<PeriodosBIDTO> periodosSeleccionado) {
        this.periodosSeleccionado = periodosSeleccionado;
    }

    /**
     * @return the periodosBIBusiness
     */
    public IPeriodosBIBusiness getPeriodosBIBusiness() {
        return periodosBIBusiness;
    }

    /**
     * @param periodosBIBusiness
     *            the periodosBIBusiness to set
     */
    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

}
