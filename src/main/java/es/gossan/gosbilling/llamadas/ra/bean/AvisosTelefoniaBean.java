package es.gossan.gosbilling.llamadas.ra.bean;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeSet;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.llamadas.ra.bean.ManagerAvisosCache.TiposAvisos;
import es.gossan.gosbilling.llamadas.ra.business.IAnomaliaRABusiness;
import es.gossan.gosbilling.llamadas.ra.business.ILlamadaRABusiness;
import es.gossan.gosbilling.llamadas.ra.dto.AnomaliaRADTO;
import es.gossan.gosbilling.llamadas.ra.dto.AvisoDTO;
import es.gossan.gosbilling.llamadas.ra.dto.LlamadaRADTO;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class AvisosTelefoniaBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = 8733679357899726457L;

    private static final double RATION_MIN_DEF = 0.9d;
    private static final Logger logger = Logger.getLogger(AvisosTelefoniaBean.class);

    private static Set<Integer> running = Collections.synchronizedSet(new TreeSet<>());

    private IAnomaliaRABusiness anomaliaRABusiness;
    private ILlamadaRABusiness llamadaRABusiness;
    private ManagerAvisosCache managerAvisosCache;
    private IParamGSBusiness paramGSBusiness;
    private ILogCCBusiness logCCBusiness;
    private Date fechaCorrecion = null;

    private List<String> lazyAvisos;
    private boolean lazyAvisosLoaded = false;

    @Override
    public void init() {
        GregorianCalendar gc = new GregorianCalendar();
        if (gc.get(GregorianCalendar.DAY_OF_MONTH) + diasMesCurso() > 0) {
            gc.add(GregorianCalendar.DAY_OF_MONTH, diasMesCurso());
        } else {
            gc.set(GregorianCalendar.DAY_OF_MONTH, 1);
        }
        fechaCorrecion = gc.getTime();
    }

    public void loadLazyAvisos() {
        try {
            lazyAvisos = checkLlamadas();
            lazyAvisosLoaded = true;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    private int diasMesCurso() {
        ParamGSDTO param;
        int diasMesCurso = ILlamadaRABusiness.DIAS_MES_CURSO;

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RA_CHECK_DIAS_MES_CURSO);

            if (param != null) {
                diasMesCurso = Integer.parseInt(param.getValor());
            }
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
        }

        return diasMesCurso;
    }

    public void check() {
        List<AvisoDTO> mensajes = new ArrayList<>();
        try {
            GosUserDTO user = JSFUtils.instance.getUser();
            if (user != null) {

                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RA_CHECK_IGNORE_ALL);
                if (param == null || StringUtils.isBlank(param.getValor())) {

                    if (running.add(user.getConnectionProfile().ordinal())) {

                        String aviso = managerAvisosCache.get(user.getConnectionProfile(), TiposAvisos.ANOMALIAS, new IAviso() {
                            @Override
                            public String generate() {
                                try {
                                    return checkAnomalias();
                                } catch (BusinessException e) {
                                    logger.error(e.getMessage(), e);
                                }
                                return null;
                            }
                        });

                        if (!StringUtils.isBlank(aviso)) {
                            mensajes.add(new AvisoDTO(aviso, null));
                        }

                        aviso = managerAvisosCache.get(user.getConnectionProfile(), TiposAvisos.FALTA_LLAMADAS, new IAviso() {
                            @Override
                            public String generate() {
                                try {
                                    List<String> avisos = checkLlamadas();
                                    return avisos != null && !avisos.isEmpty()
                                            ? UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AVISOS_GENERICOS_FALTAN_LLAMADAS)
                                            : "";
                                } catch (BusinessException e) {
                                    logger.error(e.getMessage(), e);
                                }
                                return null;
                            }
                        });

                        if (!StringUtils.isBlank(aviso)) {
                            mensajes.add(new AvisoDTO(aviso, StaticRed.AVISOS_LLAMADAS + StaticRed.HTTP_STATIC_REDIRECT));
                        }

                        running.remove(user.getConnectionProfile().ordinal());
                    }
                }
            }

            if (!mensajes.isEmpty()) {
                JSFUtils.instance.setSessionAttribute(AttributeEnum.ERROR_MSG.name(), mensajes);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    public void clear() {
        clearMessages();
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
    }

    public void clearMessages() {
        GosUserDTO user = JSFUtils.instance.getUser();
        if (user != null) {
            managerAvisosCache.remove(user.getConnectionProfile(), TiposAvisos.ANOMALIAS);
            managerAvisosCache.remove(user.getConnectionProfile(), TiposAvisos.FALTA_LLAMADAS);
        }
        JSFUtils.instance.removeSessionAttribute(AttributeEnum.ERROR_MSG.name());

    }

    public List<String> checkLlamadas() throws BusinessException {
        List<Long> ignoreCarriers = new ArrayList<>();
        List<Long> ignoreCarriersWkends = new ArrayList<Long>();
        int diaInicioValidacion = 1;
        double ratioMinimo = RATION_MIN_DEF;
        List<String> avisos = new ArrayList<String>(10);

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RA_CHECK_INGORE_CARRIRES);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            String[] scarries = StringUtils.split(param.getValor(), ",");
            for (String c : scarries) {
                ignoreCarriers.add(Long.parseLong(c));
            }
            if (!ignoreCarriers.isEmpty())
                Collections.sort(ignoreCarriers);
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RA_CHECK_INGORE_CARRIRES_WKENDS);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            String[] scarries = StringUtils.split(param.getValor(), ",");
            for (String c : scarries) {
                ignoreCarriersWkends.add(Long.parseLong(c));
            }
            if (!ignoreCarriers.isEmpty())
                Collections.sort(ignoreCarriersWkends);
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RA_CHECK_CORRECTION_DATE);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            try {
                Date fechaCorreccion = new SimpleDateFormat(Constantes.DateFormat.SHORT).parse(param.getValor());
                GregorianCalendar gc = new GregorianCalendar();
                gc.set(GregorianCalendar.DAY_OF_MONTH, 1);

                if (UtilsEnum.instance.compararFechas(gc.getTime(), fechaCorreccion) >= 0) {
                    diaInicioValidacion = 1;
                } else {
                    gc.setTime(fechaCorreccion);
                    diaInicioValidacion = gc.get(GregorianCalendar.DAY_OF_MONTH);
                }
            } catch (Exception ex) {
                logger.error(ex.getMessage());
                diaInicioValidacion = 1;
            }
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RA_CHECK_RATIO_MIN);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            try {
                ratioMinimo = Double.parseDouble(StringUtils.trim(param.getValor()));
                if (ratioMinimo > 1 || ratioMinimo <= 0) {
                    ratioMinimo = RATION_MIN_DEF;
                }
            } catch (Exception ex) {
                logger.error(ex.getMessage());
                ratioMinimo = RATION_MIN_DEF;
            }
        }

        List<LlamadaRADTO> nllamadasCarrier = llamadaRABusiness.minNumLlamadasPorCarrierMesAnterior();
        Map<Long, Long> mapCarrier = new HashMap<Long, Long>();
        if (nllamadasCarrier != null && !nllamadasCarrier.isEmpty()) {
            for (LlamadaRADTO item : nllamadasCarrier)
                if (Collections.binarySearch(ignoreCarriers, item.getCodCarrier()) < 0)
                    mapCarrier.put(item.getCodCarrier(), item.getId());
        }

        GregorianCalendar gc = new GregorianCalendar();
        if (gc.get(GregorianCalendar.DAY_OF_MONTH) + diasMesCurso() > 0) {

            nllamadasCarrier = llamadaRABusiness.numLlamadasPorCarrierMesCurso();
            if (nllamadasCarrier != null && !nllamadasCarrier.isEmpty()) {

                // Map<dia, Map<Carrier,num total llamadas>>
                Map<Integer, Map<Long, Long>> mapDias = new HashMap<>();
                // 1 cargamos los dias que tenemos.
                // iniciada línea 56 gc = new GregorianCalendar();
                // dia se usa como variable auxiliar en la carga de llamadas diarias y como fecha máxima de llamada en la comprobación diaria.
                int dia = 0;
                for (LlamadaRADTO item : nllamadasCarrier) {

                    // si no existe el carrier el mes anterior, se añade con minimo 0 se entiende que se ha configurado por primera vez.
                    if (!mapCarrier.containsKey(item.getCodCarrier())) {
                        if (Collections.binarySearch(ignoreCarriers, item.getCodCarrier()) < 0)
                            mapCarrier.put(item.getCodCarrier(), 0l);
                    }

                    gc.setTime(item.getFecInillamada());
                    dia = gc.get(GregorianCalendar.DAY_OF_MONTH);
                    if (!mapDias.containsKey(dia)) {
                        mapDias.put(dia, new HashMap<>());
                    }
                    mapDias.get(dia).put(item.getCodCarrier(), item.getId());// total
                }

                // 2 comprobamos dia a dia
                gc.setTime(new Date());
                gc.add(GregorianCalendar.DAY_OF_YEAR, diasMesCurso()); // le restamos los dias actual -2 dias por ejem
                dia = gc.get(GregorianCalendar.DAY_OF_MONTH);
                Long minDiaCarrier = null;
                Long totalDia = null;
                for (int i = diaInicioValidacion; i < dia; i++) {
                    if (mapDias.containsKey(i)) {
                        if (mapCarrier != null && !mapCarrier.isEmpty()) {
                            for (Entry<Long, Long> e : mapCarrier.entrySet()) {
                                if (ignoreCarriersWkends == null || ignoreCarriersWkends.isEmpty() || !ignoreCarriersWkends.contains(e.getKey())
                                        || !esFinDeSemana(i)) {
                                    minDiaCarrier = e.getValue();
                                    totalDia = mapDias.get(i).get(e.getKey()); // llamadas del carrier para el día de hoy
                                    if (totalDia == null || totalDia.longValue() == 0
                                            || totalDia.longValue() < (minDiaCarrier.longValue() * ratioMinimo)) {
                                        logger.error(new StringBuilder("Faltan llamadas dia: ").append(i).append(" carrier: ").append(e.getKey())
                                                .append(" minMesAnterior: ").append(e.getValue()).append(" llamadas: ").append(totalDia).toString());
                                        avisos.add(UtilsMessagesEnum.instance.getMessage(
                                                FinalKeyPropertiesEnum.MESSAGE_AVISOS_TELEFONIA_FALTAN_LLAMADAS, String.valueOf(e.getKey()),
                                                String.valueOf(i), String.valueOf(totalDia != null ? totalDia : 0), String.valueOf(e.getValue())));
                                    }
                                }
                            }
                        } else {
                            logger.warn("Falta carriers mes anterior, no hay datos para comparar");
                        }
                    } else {
                        logger.error("Falta día: " + String.valueOf(i));
                        avisos.add(
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AVISOS_TELEFONIA_FALTA_DIA, String.valueOf(i)));
                    }
                }

            } else {
                // aviso no hay llamadas
                logger.error("No hay llamadas");
                avisos.add(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AVISOS_TELEFONIA_NO_LLAMADAS));
            }

        }
        return avisos;
    }

    public String obtenerFechCorrecion() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RA_CHECK_CORRECTION_DATE);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                return param.getValor();
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return "";
    }

    public void confirmar() {

        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);
        GregorianCalendar gc = new GregorianCalendar();
        gc.add(GregorianCalendar.DAY_OF_MONTH, diasMesCurso() + 1);
        if (UtilsEnum.instance.compararFechas(gc.getTime(), fechaCorrecion) >= 0) {

            try {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RA_CHECK_CORRECTION_DATE);
                if (param == null) {
                    param = new ParamGSDTO();
                    param.setKey(FinalParamGSEnum.RA_CHECK_CORRECTION_DATE.getKey());
                    param.setToken(",");
                    param.setTipo(1);
                    param.setValor(sdf.format(fechaCorrecion));
                    paramGSBusiness.create(param);
                } else {
                    param.setValor(sdf.format(fechaCorrecion));
                    paramGSBusiness.modify(param);
                }
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }

            clearMessages();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } else {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_AVISOS_TELEFONIA_VAL_FECHA_CORRECION, sdf.format(gc.getTime()))));
        }

    }

    private boolean esFinDeSemana(int dia) {
        GregorianCalendar gc = new GregorianCalendar();
        gc.set(GregorianCalendar.DAY_OF_MONTH, dia);
        int diaSemana = gc.get(GregorianCalendar.DAY_OF_WEEK);
        return GregorianCalendar.SATURDAY == diaSemana || GregorianCalendar.SUNDAY == diaSemana;
    }

    private String checkAnomalias() throws BusinessException {
        String aviso = null;
        List<AnomaliaRADTO> list = anomaliaRABusiness.consultaAgrupadaAnomalias();

        if (list != null && !list.isEmpty()) {
            StringBuilder sbuild = new StringBuilder();
            for (AnomaliaRADTO a : list) {
                if (a.getCodCarrier() > 5000) {
                    sbuild.append(a.getCodAnomalia()).append(" ");
                }
            }
            String anomalias = sbuild.toString();
            if (!StringUtils.isBlank(anomalias)) {
                logger.error(anomalias);
                aviso = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AVISOS_GENERICOS_ANOMALIAS) + " [ COD: " + anomalias
                        + " ] ";
            }
        }
        return aviso;
    }

    public int getProcesoVerificacionLlamadas() {
        return Constantes.ProcesoVerificacion.LLAMADAS;
    }

    public IAnomaliaRABusiness getAnomaliaRABusiness() {
        return anomaliaRABusiness;
    }

    public void setAnomaliaRABusiness(IAnomaliaRABusiness anomaliaRABusiness) {
        this.anomaliaRABusiness = anomaliaRABusiness;
    }

    public ILlamadaRABusiness getLlamadaRABusiness() {
        return llamadaRABusiness;
    }

    public void setLlamadaRABusiness(ILlamadaRABusiness llamadaRABusiness) {
        this.llamadaRABusiness = llamadaRABusiness;
    }

    public ManagerAvisosCache getManagerAvisosCache() {
        return managerAvisosCache;
    }

    public void setManagerAvisosCache(ManagerAvisosCache managerAvisosCache) {
        this.managerAvisosCache = managerAvisosCache;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public Date getFechaCorrecion() {
        return fechaCorrecion;
    }

    public void setFechaCorrecion(Date fechaCorrecion) {
        this.fechaCorrecion = fechaCorrecion;
    }

    public ILogCCBusiness getLogCCBusiness() {
        return logCCBusiness;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public List<String> getLazyAvisos() {
        return lazyAvisos;
    }

    public void setLazyAvisos(List<String> lazyAvisos) {
        this.lazyAvisos = lazyAvisos;
    }

    public boolean isLazyAvisosLoaded() {
        return lazyAvisosLoaded;
    }

    public void setLazyAvisosLoaded(boolean lazyAvisosLoaded) {
        this.lazyAvisosLoaded = lazyAvisosLoaded;
    }

}
