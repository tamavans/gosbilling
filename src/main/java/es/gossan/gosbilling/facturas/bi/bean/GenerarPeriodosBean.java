package es.gossan.gosbilling.facturas.bi.bean;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.facturas.bi.business.ICiclosBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.GenPeriodoDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public class GenerarPeriodosBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 4959249019310190641L;

    private Logger logger = Logger.getLogger(GenerarPeriodosBean.class);

    private IPeriodosBIBusiness periodosBIBusiness;
    private ICiclosBIBusiness ciclosBIBusiness;
    private GenPeriodoDTO dto;
    private Boolean editarFechasDesde;

    @Override
    public void init() {
        CiclosBIDTO ciclo = null;
        dto = null;

        ciclo = processRequest();
        if (ciclo != null && ciclo.getId() != null) {
            try {
                Date fecMax = null;
                dto = new GenPeriodoDTO();
                ciclo = ciclosBIBusiness.findById(ciclo);
                dto.setCiclo(ciclo);
                PeriodosBIDTO periodo = new PeriodosBIDTO();
                periodo.setCodCiclo(ciclo.getId());
                fecMax = periodosBIBusiness.obtenerFechaMaximaPeriodo(periodo);
                periodo = null;

                GregorianCalendar gc = new GregorianCalendar();
                if (fecMax == null) {
                    editarFechasDesde = true;

                    gc.setTime(new Date());
                    gc.set(GregorianCalendar.DAY_OF_MONTH, 1);
                    dto.setFechaDesde(gc.getTime());
                    dto.setFechaDesdeFacturacion(gc.getTime());
                    dto.setFechaDesdeMovil(gc.getTime());
                    dto.setFechaDesdeTrafico(gc.getTime());
                } else {
                    editarFechasDesde = false;

                    periodo = new PeriodosBIDTO();
                    periodo.setFecHasta(fecMax);
                    periodo.setCodCiclo(ciclo.getId());

                    List<PeriodosBIDTO> listPeriodos = periodosBIBusiness.find(periodo);

                    gc.setTime(UtilsEnum.instance.limpiarFecha(listPeriodos.get(0).getFecHasta()));
                    gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
                    dto.setFechaDesde(gc.getTime());

                    gc.setTime(UtilsEnum.instance.limpiarFecha(listPeriodos.get(0).getFecHastaFact()));
                    gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
                    dto.setFechaDesdeFacturacion(gc.getTime());

                    gc.setTime(UtilsEnum.instance.limpiarFecha(listPeriodos.get(0).getFecHastaMovil()));
                    gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
                    dto.setFechaDesdeMovil(gc.getTime());

                    gc.setTime(UtilsEnum.instance.limpiarFecha(listPeriodos.get(0).getFecHastaTrafico()));
                    gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
                    dto.setFechaDesdeTrafico(gc.getTime());

                    Calendar calendar = Calendar.getInstance();
                    calendar.setTimeInMillis(listPeriodos.get(0).getFecVencimiento().getTime() - listPeriodos.get(0).getFecDesdeFact().getTime());
                    calendar.add(GregorianCalendar.DAY_OF_YEAR, -1);
                    dto.setDiasVencimiento(calendar.get(Calendar.DAY_OF_YEAR));
                }
                gc = null;
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException re) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, re.getMessage()));
            }
        }
    }

    private CiclosBIDTO processRequest() {
        CiclosBIDTO ciclo = null;
        String sid = null;
        sid = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        if (!StringUtils.isBlank(sid)) {
            try {
                ciclo = new CiclosBIDTO(Long.parseLong(sid));
            } catch (Exception ex) {
                ciclo = null;
            }
        }
        return ciclo;
    }

    public String generarPeriodos() {
        String outcome = null;
        try {
            if (validar()) {
                periodosBIBusiness.generarPeriodos(dto);
                outcome = StaticRed.BUSCAR_CICLOS_BI + StaticRed.JSF_STATIC_REDIRECT;
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
        return outcome;
    }

    public String volver() {
        return StaticRed.BUSCAR_CICLOS_BI + StaticRed.JSF_STATIC_REDIRECT;
    }

    private boolean validar() {
        boolean valido = true;

        if (dto.isLimite()) {
            if (dto.getFechaHasta() == null) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERAR_PERIODO_FECHA_HASTA)));
                valido = false;
            } else {
                if (UtilsEnum.instance.compararFechas(dto.getFechaHasta(), dto.getFechaDesde()) <= 0) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERAR_PERIODO_FECHA_HASTA_MENOR,
                                            (new SimpleDateFormat(
                                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT)))
                                                            .format(dto.getFechaDesde()))));
                    valido = false;
                }
            }
        } else {
            if (dto.getIntervalos() == null) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERAR_PERIODO_INTERVALOS)));
                valido = false;
            } else {
                if (dto.getIntervalos().intValue() < 0) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERAR_PERIODO_INTERVALOS_MAYOR)));
                    valido = false;
                }
            }
        }
        if (dto.getDiasVencimiento() == null || dto.getDiasVencimiento().intValue() <= 0) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERAR_PERIODO_DIAS_VENCIMIENTO)));
            valido = false;
        }

        if (valido) {
            if (dto.isLimite()) {
                GregorianCalendar gc = new GregorianCalendar();
                gc.setTime(dto.getFechaDesde());
                TiposCicloEnum tipoCiclo = TiposCicloEnum.inverse(dto.getCiclo().getPeriodicidad());
                if (tipoCiclo != null) {
                    switch (tipoCiclo) {
                        case SEMANAL:
                            gc.add(GregorianCalendar.DAY_OF_YEAR, 7);
                            break;
                        case QUINCENAL:
                            gc.add(GregorianCalendar.DAY_OF_YEAR, 15);
                            break;
                        case MENSUAL:
                            gc.add(GregorianCalendar.MONTH, 1);
                            break;
                        case BIMESTRAL:
                            gc.add(GregorianCalendar.MONTH, 2);
                            break;
                        case TRIMESTRAL:
                            gc.add(GregorianCalendar.MONTH, 3);
                            break;
                        case SEMESTRAL:
                            gc.add(GregorianCalendar.MONTH, 6);
                            break;
                        case ANUAL:
                            gc.add(GregorianCalendar.YEAR, 1);
                            break;
                    }
                    if (UtilsEnum.instance.compararFechas(gc.getTime(), dto.getFechaHasta()) > 0) {
                        valido = false;
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERAR_PERIODO_NO_GENERA_PERIODO, tipoCiclo.getLabel())));
                    }
                } else {
                    valido = false;
                }
            }
        }
        return valido;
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
     * @return the dto
     */
    public GenPeriodoDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(GenPeriodoDTO dto) {
        this.dto = dto;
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

    public Boolean getEditarFechasDesde() {
        return editarFechasDesde;
    }

    public void setEditarFechasDesde(Boolean editarFechasDesde) {
        this.editarFechasDesde = editarFechasDesde;
    }

}
