package es.gossan.gosbilling.incidencias.sp.bean;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.SelectEvent;
import org.primefaces.model.DefaultScheduleEvent;
import org.primefaces.model.LazyScheduleModel;
import org.primefaces.model.ScheduleModel;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasPasosSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;

public class AsignarCita implements Serializable {

    private static final long serialVersionUID = -9093432913710256215L;

    private static final Logger logger = Logger.getLogger(AsignarCita.class);

    private static final int DURACION_CITA = 120;

    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    private IParamGSBusiness paramGSBusiness;

    private boolean mostrar = false;
    private IncidenciasPasosSPDTO dto;
    private AsignacionesSPDTO[] asignaciones = null;
    private ScheduleModel lazyEventModel;
    private CallBackAction cba = null;
    private List<DefaultScheduleEvent<Object>> festivos = null;

    public AsignarCita() {
        // No hacemos nada
    }

    public void inicializar() {

        lazyEventModel = new LazyScheduleModel() {

            private static final long serialVersionUID = -3113940865117240650L;

            @Override
            public void loadEvents(LocalDateTime start, LocalDateTime end) {

                clear();

                try {
                    if (AsignarCita.this.asignaciones != null && AsignarCita.this.asignaciones.length > 0) {
                        IncidenciasPasosSPDTO filtro = new IncidenciasPasosSPDTO();
                        filtro.setIniCal(UtilsEnum.instance.localDateTimeToDate(start));
                        filtro.setFinCal(UtilsEnum.instance.localDateTimeToDate(end));
                        filtro.setAsignaciones(Arrays.asList(AsignarCita.this.asignaciones));
                        filtro.setIncidencia(dto.getIncidencia());
                        List<IncidenciasPasosSPDTO> list = incidenciasPasosSPBusiness.calendarioIncidencias(filtro);

                        if (list != null && !list.isEmpty()) {

                            Date fini = null;

                            for (IncidenciasPasosSPDTO item : list) {

                                fini = calcularFechaIni(item);

                                this.addEvent(DefaultScheduleEvent.builder() //
                                        .title("#" + item.getIncidencia().getId() + " - " + item.getTipo().getName()) //
                                        .startDate(UtilsEnum.instance.dateToLocalDateTime(fini)) //
                                        .endDate(UtilsEnum.instance.dateToLocalDateTime(calcularFechaFin(fini, DURACION_CITA))) //
                                        .editable(false) //
                                        .build());
                            }
                        }
                    }

                    if (festivos != null && !festivos.isEmpty()) {
                        for (DefaultScheduleEvent<Object> fd : festivos) {
                            this.addEvent(fd);
                        }
                    }
                    inicializarDTO();
                } catch (BusinessException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        };

        try {
            festivos = new ArrayList<>();
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CALENDARIO_FESTIVOS);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                DefaultScheduleEvent<Object> diaf = null;
                GregorianCalendar gcalIni = new GregorianCalendar();
                gcalIni.setTime(new Date());
                gcalIni.set(Calendar.HOUR_OF_DAY, 0);
                gcalIni.set(Calendar.MINUTE, 0);
                gcalIni.set(Calendar.SECOND, 0);

                GregorianCalendar gcalFin = new GregorianCalendar();
                gcalFin.setTime(gcalIni.getTime());
                gcalFin.set(Calendar.HOUR_OF_DAY, 23);
                gcalFin.set(Calendar.MINUTE, 59);
                gcalFin.set(Calendar.SECOND, 59);
                for (String sday : StringUtils.split(param.getValor(), ",")) {
                    try {
                        gcalIni.set(Calendar.DAY_OF_YEAR, Integer.parseInt(StringUtils.trim(sday)));
                        gcalFin.set(Calendar.DAY_OF_YEAR, Integer.parseInt(StringUtils.trim(sday)));
                        diaf = new DefaultScheduleEvent<>();
                        diaf.setTitle(StringUtils.upperCase(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FESTIVO_DIA)));
                        diaf.setStyleClass("calendario-festivo");
                        diaf.setStartDate(UtilsEnum.instance.dateToLocalDateTime(gcalIni.getTime()));
                        diaf.setEndDate(UtilsEnum.instance.dateToLocalDateTime(gcalFin.getTime()));
                        diaf.setEditable(false);
                        festivos.add(diaf);
                    } catch (Exception e) {
                        logger.error(e.getMessage(), e);
                    }
                }
            }

        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    public void init(IncidenciasPasosSPDTO datos, AsignacionesSPDTO[] asignaciones) {
        init(datos, asignaciones, null);
    }

    public void init(IncidenciasPasosSPDTO datos, AsignacionesSPDTO[] asignaciones, CallBackAction cba) {
        this.mostrar = true;
        this.asignaciones = asignaciones;
        this.dto = datos;
        lazyEventModel.clear();
        inicializarDTO();
        this.cba = cba;
    }

    public void onDateSelect(SelectEvent<LocalDateTime> e) {
        Date date = UtilsEnum.instance.localDateTimeToDate(e.getObject());
        if (dto == null) {
            dto = new IncidenciasPasosSPDTO();
        }
        dto.setFecCita(date);
        this.mostrar = false;
        if (cba != null) {
            cba.action();
        }
    }

    private void inicializarDTO() {
        if (dto != null && dto.getFecCita() != null) {
            Date fini = calcularFechaIni(dto);

            this.lazyEventModel.addEvent(DefaultScheduleEvent.builder() //
                    .title(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_CITA)) //
                    .startDate(UtilsEnum.instance.dateToLocalDateTime(fini)) //
                    .endDate(UtilsEnum.instance.dateToLocalDateTime(calcularFechaFin(fini, DURACION_CITA))) //
                    .editable(false) //
                    .build());
        }
    }

    private Date calcularFechaIni(IncidenciasPasosSPDTO item) {
        GregorianCalendar gc = new GregorianCalendar();
        if (item != null && item.getFecCita() != null) {
            gc.setTime(item.getFecCita());

            if (!StringUtils.isBlank(item.getHoraCita())) {
                try {
                    String hora = item.getHoraCita().replace(":", "");
                    Integer.parseInt(hora);
                    if (hora.length() == 6) {
                        int hh = Integer.parseInt(hora.substring(0, 2));
                        int mm = Integer.parseInt(hora.substring(2, 4));
                        int ss = Integer.parseInt(hora.substring(4, 6));

                        gc.set(Calendar.HOUR_OF_DAY, hh);
                        gc.set(Calendar.MINUTE, mm);
                        gc.set(Calendar.SECOND, ss);
                    }

                } catch (Exception ex) {
                    logger.debug("No es una fecha valida para el calendario" + (item.getHoraCita() != null ? item.getHoraCita() : ""));
                }
            }
        }

        return gc.getTime();
    }

    public Date calcularFechaFin(Date ini, int minutos) {
        GregorianCalendar gc = new GregorianCalendar();
        gc.setTime(ini);
        gc.set(Calendar.MINUTE, minutos);
        return gc.getTime();
    }

    /**
     * @return the incidenciasPasosSPBusiness
     */
    public IIncidenciasPasosSPBusiness getIncidenciasPasosSPBusiness() {
        return incidenciasPasosSPBusiness;
    }

    /**
     * @param incidenciasPasosSPBusiness
     *            the incidenciasPasosSPBusiness to set
     */
    public void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }

    /**
     * @return the mostrar
     */
    public boolean isMostrar() {
        return mostrar;
    }

    /**
     * @param mostrar
     *            the mostrar to set
     */
    public void setMostrar(boolean mostrar) {
        this.mostrar = mostrar;
    }

    /**
     * @return the dto
     */
    public IncidenciasPasosSPDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(IncidenciasPasosSPDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the asignaciones
     */
    public AsignacionesSPDTO[] getAsignaciones() {
        return asignaciones;
    }

    /**
     * @param asignaciones
     *            the asignaciones to set
     */
    public void setAsignaciones(AsignacionesSPDTO[] asignaciones) {
        this.asignaciones = asignaciones;
    }

    /**
     * @return the lazyEventModel
     */
    public ScheduleModel getLazyEventModel() {
        return lazyEventModel;
    }

    /**
     * @param lazyEventModel
     *            the lazyEventModel to set
     */
    public void setLazyEventModel(ScheduleModel lazyEventModel) {
        this.lazyEventModel = lazyEventModel;
    }

    /**
     * @return the cba
     */
    public CallBackAction getCba() {
        return cba;
    }

    /**
     * @param cba
     *            the cba to set
     */
    public void setCba(CallBackAction cba) {
        this.cba = cba;
    }

    /**
     * @return the paramGSBusiness
     */
    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
