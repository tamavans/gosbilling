package es.gossan.gosbilling.llamadas.ra.business;

import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.entity.ContentType;
import org.apache.log4j.Logger;
import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jackson.type.TypeReference;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.ManageToken;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.core.utils.HTTPUtils.METHOD;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.llamadas.ra.dto.LlamadaRADTO;
import es.gossan.gosbilling.llamadas.ra.mapper.LlamadaRAMapper;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class LlamadaRABusiness extends AdapterBasicBusiness<LlamadaRADTO, LlamadaRAMapper> implements ILlamadaRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -588322154822311754L;

    private static Logger logger = Logger.getLogger(LlamadaRABusiness.class);

    private IParamGSBusiness paramGSBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private String urlBE;
    private String usrBE;
    private String pwdBE;

    @Override
    public void init() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BE_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                urlBE = param.getValor();
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BE_USR);
                if (param != null)
                    usrBE = param.getValor();
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BE_PWD);
                if (param != null)
                    pwdBE = param.getValor();
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void cambiarAbonadoCliente(LlamadaRADTO dto) throws BusinessException {
        if (dto == null || dto.getCodAbonado() == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().cambiarAbonadoCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    public List<LlamadaRADTO> llamadasDeAyerPorOperador(LlamadaRADTO dto) throws BusinessException {
        try {
            return getDao().llamadasDeAyerPorOperador(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    public List<LlamadaRADTO> llamadasTotalesMesPorOperador(LlamadaRADTO dto) throws BusinessException {
        try {
            return getDao().llamadasTotalesMesPorOperador(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    public List<LlamadaRADTO> legacySearch(LlamadaRADTO dto) throws BusinessException {

        if (dto == null || dto.getCodCliente() == null || dto.getCodPeriodo() == null || StringUtils.isBlank(urlBE) || StringUtils.isBlank(usrBE)
                || StringUtils.isBlank(pwdBE))
            return null;
        try {
            Map<String, String> header = new HashMap<>();
            header.put(HTTPUtils.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());
            header.put(HTTPUtils.AUTH_HEADER.Authorization.name(), ManageToken.instance.getToken(urlBE, usrBE, pwdBE));
            HttpResponse response = null;
            if (dto.getCodAbonado() == null) {
                response = HTTPUtils.client.send(METHOD.GET, header,
                        urlBE + "/app/ra/llamadas/legacy/" + String.valueOf(dto.getCodCliente()) + "/" + String.valueOf(dto.getCodPeriodo()),
                        StringUtils.EMPTY, ContentType.APPLICATION_JSON);
            } else {
                response = HTTPUtils.client.send(
                        METHOD.GET, header, urlBE + "/app/ra/llamadas/legacy/" + String.valueOf(dto.getCodCliente()) + "/"
                                + String.valueOf(dto.getCodAbonado()) + "/" + String.valueOf(dto.getCodPeriodo()),
                        StringUtils.EMPTY, ContentType.APPLICATION_JSON);
            }
            if (response != null && response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                byte[] data = IOUtils.toByteArray(response.getEntity().getContent());
                if (data != null && data.length > 0) {
                    return (new ObjectMapper()).readValue(data, new TypeReference<List<LlamadaRADTO>>() {
                    });
                }

                return null;
            } else {
                if (response != null) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            response.getStatusLine().getStatusCode() + " : " + response.getStatusLine().getReasonPhrase());
                }
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error de comunicacion. Response null");
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<LlamadaRADTO> numLlamadasPorCarrierMesCurso() throws BusinessException {
        try {
            int diasMesCurso = ILlamadaRABusiness.DIAS_MES_CURSO;
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RA_CHECK_DIAS_MES_CURSO);
            if (param != null) {
                diasMesCurso = Integer.parseInt(param.getValor());
            }

            GregorianCalendar gc = new GregorianCalendar();
            gc.set(GregorianCalendar.DAY_OF_MONTH, 1);
            gc.set(GregorianCalendar.MILLISECOND, 0);
            gc.set(GregorianCalendar.SECOND, 0);
            gc.set(GregorianCalendar.MINUTE, 0);
            gc.set(GregorianCalendar.HOUR_OF_DAY, 0);

            LlamadaRADTO dto = new LlamadaRADTO();
            dto.setFecInillamada(gc.getTime());
            gc.setTime(new Date());
            gc.add(GregorianCalendar.DAY_OF_YEAR, diasMesCurso);
            dto.setFecHastallam(UtilsEnum.instance.limpiarFecha(new Date()));
            return getDao().numLlamadasPorCarrierMesCurso(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<LlamadaRADTO> minNumLlamadasPorCarrierMesAnterior() throws BusinessException {
        List<LlamadaRADTO> resultado = new ArrayList<>();
        try {

            GregorianCalendar gc = new GregorianCalendar();
            gc.add(GregorianCalendar.MONTH, -1);
            gc.set(GregorianCalendar.DAY_OF_MONTH, 1);
            gc.set(GregorianCalendar.MILLISECOND, 0);
            gc.set(GregorianCalendar.SECOND, 0);
            gc.set(GregorianCalendar.MINUTE, 0);
            gc.set(GregorianCalendar.HOUR_OF_DAY, 0);

            LlamadaRADTO dto = new LlamadaRADTO();
            List<LlamadaRADTO> list = null;
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RA_CHECK_MIN_NUM_LLAMADA_PERIODO);

            if (param != null && !StringUtils.isBlank(param.getValor())) {
                PeriodosBIDTO periodoFiltrar = new PeriodosBIDTO();
                periodoFiltrar.setFecDesde(gc.getTime());
                List<Long> periodos = periodosBIBusiness.obtenerPeriodosFecha(periodoFiltrar);
                periodoFiltrar = null;
                if (periodos != null && !periodos.isEmpty()) {
                    dto.setPeriodosFiltrar(periodos);
                    list = getDao().minNumLlamadasPorCarrier(dto);
                }
            } else {
                dto.setFecInillamada(gc.getTime());
                gc.add(GregorianCalendar.MONTH, 1);
                dto.setFecHastallam(gc.getTime());
                list = getDao().minNumLlamadasPorCarrier(dto);
            }
            param = null;

            /**
             * Dado el número de llamadas diario el algoritmo se quedará con el minimo despues de descartar valores que están por debajo del 20% media
             * dos veces, se calcula una primera media se descartan valores, se calcula la segunda media y se descartan valores, el mínimo será el
             * resultado de la selección de los subconjuntos generados.
             */
            if (list != null && !list.isEmpty()) {
                Map<Long, Double> minimo = new HashMap<>();// carriers suma
                Map<Long, Double> media = new HashMap<>();// carriers suma
                Map<Long, Integer> totales = new HashMap<>(); // carrires totales;

                // 1 recuperamos valores
                for (LlamadaRADTO item : list) {
                    if (!minimo.containsKey(item.getCodCarrier())) {
                        totales.put(item.getCodCarrier(), 1);
                        minimo.put(item.getCodCarrier(), item.getId() != null ? item.getId().doubleValue() : 0);
                    } else {
                        totales.put(item.getCodCarrier(), totales.get(item.getCodCarrier()) + 1);
                        if (item.getId() != null)
                            minimo.put(item.getCodCarrier(), minimo.get(item.getCodCarrier()) + item.getId().doubleValue());
                    }
                }

                // 2 calculamos la media y nos quedamos con el 20%
                for (Entry<Long, Double> entry : minimo.entrySet()) {
                    media.put(entry.getKey(), (double) entry.getValue() / totales.get(entry.getKey()) * 0.2d);
                }

                // 3 recuperamos valores sin contar a aquellos por debajo del 20%
                minimo = new HashMap<>();// carriers suma
                totales = new HashMap<>(); // carrires totales;
                for (LlamadaRADTO item : list) {
                    if (item.getId() >= media.get(item.getCodCarrier())) {
                        if (!minimo.containsKey(item.getCodCarrier())) {
                            totales.put(item.getCodCarrier(), 1);
                            minimo.put(item.getCodCarrier(), item.getId() != null ? item.getId().doubleValue() : 0);
                        } else {
                            totales.put(item.getCodCarrier(), totales.get(item.getCodCarrier()) + 1);
                            if (item.getId() != null)
                                minimo.put(item.getCodCarrier(), minimo.get(item.getCodCarrier()) + item.getId().doubleValue());
                        }
                    }
                }

                // 4 calculo de la media y nos volvemos a quedar con el 20%
                for (Entry<Long, Double> entry : minimo.entrySet()) {
                    media.put(entry.getKey(), (double) entry.getValue() / totales.get(entry.getKey()) * 0.2d);
                }
                totales = null;
                minimo = null;

                // 5 recuperamos todos los valores que esten por encima de ese 20% y nos quedamos con el mínimo.
                Map<Long, Long> minimosFinales = new HashMap<Long, Long>();
                for (LlamadaRADTO item : list) {
                    if (item.getId() >= media.get(item.getCodCarrier())) {
                        if (!minimosFinales.containsKey(item.getCodCarrier())) {
                            minimosFinales.put(item.getCodCarrier(), item.getId());
                        } else {
                            if (minimosFinales.get(item.getCodCarrier()) > item.getId())
                                minimosFinales.put(item.getCodCarrier(), item.getId());
                        }
                    }
                }

                LlamadaRADTO llamada = null;
                for (Entry<Long, Long> entry : minimosFinales.entrySet()) {
                    llamada = new LlamadaRADTO();
                    llamada.setCodCarrier(entry.getKey());
                    llamada.setId(entry.getValue());
                    resultado.add(llamada);
                }

            }
            return resultado;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public IPeriodosBIBusiness getPeriodosBIBusiness() {
        return periodosBIBusiness;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }
}