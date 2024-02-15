package es.gossan.gosbilling.facturas.bi.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;

public class ModificarPeriodosBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -8004864614872776925L;
    private static final Logger logger = Logger.getLogger(ModificarPeriodosBean.class);

    private IPeriodosBIBusiness periodosBIBusiness;
    private List<PeriodosBIDTO> filterValue;

    private Long codCiclo;
    private List<PeriodosBIDTO> periodos;

    @Override
    public void init() {
        periodos = null;
        String sciclo = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        try {
            codCiclo = Long.parseLong(sciclo);
            sciclo = null;
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            codCiclo = null;
        }

        if (codCiclo != null) {
            try {
                PeriodosBIDTO filtro = new PeriodosBIDTO();
                filtro.setCodCiclo(codCiclo);
                periodos = periodosBIBusiness.find(filtro);
                Collections.sort(periodos, new Comparator<PeriodosBIDTO>() {

                    @Override
                    public int compare(PeriodosBIDTO o1, PeriodosBIDTO o2) {
                        if (o1 == o2)
                            return 0;

                        if (o1 != null && o2 == null)
                            return -1;
                        if (o2 != null && o1 == null)
                            return 1;

                        return UtilsEnum.instance.compararFechas(o2.getFecDesde(), o1.getFecDesde());
                    }
                });
                filtro = null;
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public String guardar() {
        String outcome = null;
        List<PeriodosBIDTO> original = null;
        List<PeriodosBIDTO> toUpdate = new ArrayList<PeriodosBIDTO>();
        if (periodos != null && !periodos.isEmpty()) {
            try {
                PeriodosBIDTO filtro = new PeriodosBIDTO();
                filtro.setCodCiclo(codCiclo);
                original = periodosBIBusiness.find(filtro);
                filtro = null;

                for (PeriodosBIDTO p : periodos) {
                    for (PeriodosBIDTO o : original) {
                        if (o.getId().equals(p.getId())) {
                            // si ha cambiado lo acutalizamos
                            if (!UtilsEnum.instance.equalsObject(p.getIndFacturado(), o.getIndFacturado())
                                    || !UtilsEnum.instance.equalsObject(p.getIndMostrar(), o.getIndMostrar())) {
                                toUpdate.add(p);
                            }
                            break;
                        }
                    }
                }
                original = null;

                if (toUpdate != null && !toUpdate.isEmpty()) {
                    for (PeriodosBIDTO periodo : toUpdate) {
                        periodosBIBusiness.modify(periodo);
                    }
                }
                outcome = StaticRed.BUSCAR_CICLOS_BI + StaticRed.JSF_STATIC_REDIRECT;
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        } // Nada que guardar...
        return outcome;
    }

    public String volver() {
        return StaticRed.BUSCAR_CICLOS_BI + StaticRed.JSF_STATIC_REDIRECT;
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

    /**
     * @return the periodos
     */
    public List<PeriodosBIDTO> getPeriodos() {
        return periodos;
    }

    /**
     * @param periodos
     *            the periodos to set
     */
    public void setPeriodos(List<PeriodosBIDTO> periodos) {
        this.periodos = periodos;
    }

    public List<PeriodosBIDTO> getFilterValue() {
        return filterValue;
    }

    public void setFilterValue(List<PeriodosBIDTO> filterValue) {
        this.filterValue = filterValue;
    }

}
