
package es.gossan.gosbilling.param.gs.business;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class CacheGSParamServiceImpl implements CacheGSParamService {

    private static final long serialVersionUID = -8973681137374042379L;

    private Map<String, ParamGSDTO> cacheParams;

    public CacheGSParamServiceImpl(Map<String, ParamGSDTO> cacheParams) {
        this.cacheParams = cacheParams;
    }

    @Override
    public Optional<ParamGSDTO> getParam(String paramId) {
        if (cacheParams != null) {
            ParamGSDTO param = cacheParams.get(paramId);
            if (param != null)
                return Optional.of(of(param));
        }

        return Optional.empty();
    }

    @Override
    public void setParam(ParamGSDTO value) {
        if (cacheParams != null) {
            if (cacheParams.containsKey(value.getKey())) {
                cacheParams.replace(value.getKey(), of(value));
            } else {
                cacheParams.put(value.getKey(), of(value));
            }
        }
    }

    private ParamGSDTO of(ParamGSDTO cache) {
        ParamGSDTO copyParam = new ParamGSDTO();
        copyParam.setKey(cache.getKey());
        copyParam.setTipo(cache.getItipo());
        copyParam.setToken(cache.getToken());
        copyParam.setValor(cache.getValor());
        return copyParam;
    }

    /**
     * <p>
     * Devuelve el parámetro que coinciza con los filtros aplicados
     * </p>
     * <p>
     * El ID del parámetro en GS_PARAM podrá estár formado por el nombre del parámetro seguido por: <br>
     * _SERIE + codSerie <br>
     * _TIPDOCUM + codTipDocum <br>
     * _CATCLIENTE + codCadCliente <br>
     * # + fecha en formado yyyymmdd <br>
     * <br>
     * Ejemplos: <br>
     * IMPRESION_LOGO_FACTURA_TIPDOCUM2 <br>
     * IMPRESION_LOGO_FACTURA_TIPDOCUM2_SERIE1 <br>
     * IMPRESION_LOGO_FACTURA#20200201 <br>
     * IMPRESION_LOGO_FACTURA_CATCLIENTE1#20200201 <br>
     * IMPRESION_LOGO_FACTURA#20200201_SERIE25
     * 
     * @return Parámetro localizado
     */
    @Override
    public Optional<ParamGSDTO> getParam(String paramId, Filters filters) {

        ParamGSDTO[] values = { null, null, null, null, null };
        ParamGSDTO value = null;
        int prioridad;
        boolean isValid;
        Pattern pattern = null;
        Matcher matcher = null;

        for (Entry<String, ParamGSDTO> entryLoop : cacheParams.entrySet()) {

            if (entryLoop.getKey().startsWith(paramId)) {
                prioridad = 0;

                // Verifico que el parametro obtenido corresponde a la clave solicitada
                int indexSerie = entryLoop.getKey().indexOf("_SERIE");
                int indexTipDocum = entryLoop.getKey().indexOf("_TIPDOCUM");
                int indexFecha = entryLoop.getKey().indexOf("#");
                int indexCatCliente = entryLoop.getKey().indexOf("_CATCLIENTE");

                int indexMenor = 9999;

                if (indexSerie > -1 && indexSerie < indexMenor)
                    indexMenor = indexSerie;

                if (indexTipDocum > -1 && indexTipDocum < indexMenor)
                    indexMenor = indexTipDocum;

                if (indexFecha > -1 && indexFecha < indexMenor)
                    indexMenor = indexFecha;

                if (indexCatCliente > -1 && indexCatCliente < indexMenor)
                    indexMenor = indexCatCliente;

                if (indexMenor > -1 && indexMenor < 9999)
                    isValid = entryLoop.getKey().substring(0, indexMenor).equals(paramId);
                else
                    isValid = entryLoop.getKey().equals(paramId);

                // Comienzo las validaciones de cada parámetro
                if (isValid && indexSerie > -1) {
                    pattern = Pattern.compile(".+_SERIE(\\d+).*");
                    matcher = pattern.matcher(entryLoop.getKey());

                    if (filters.getCodNumSerie() != null //
                            && filters.getCodNumSerie() != 0 //
                            && matcher.matches()//
                            && matcher.group(1).equals(filters.getCodNumSerie().toString())) {
                        prioridad++;
                    } else {
                        isValid = false;
                    }
                }

                if (isValid && indexTipDocum > -1) {
                    pattern = Pattern.compile(".+_TIPDOCUM(\\d+).*");
                    matcher = pattern.matcher(entryLoop.getKey());

                    if (filters.getIndTipoDocumento() != null //
                            && filters.getIndTipoDocumento() != 0 //
                            && matcher.matches() //
                            && matcher.group(1).equals(filters.getIndTipoDocumento().toString())) {
                        prioridad++;
                    } else {
                        isValid = false;
                    }
                }

                if (isValid && indexFecha > -1) {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");

                    pattern = Pattern.compile(".+#(\\d+).*");
                    matcher = pattern.matcher(entryLoop.getKey());

                    if (matcher.matches()) {
                        Date fechaParametro = null;

                        try {
                            fechaParametro = sdf.parse(matcher.group(1));
                        } catch (ParseException e) {
                            // No hacemos nada
                        }

                        if (filters.getFecha() != null && fechaParametro != null && fechaParametro.compareTo(filters.getFecha()) <= 0) {
                            prioridad++;
                        } else {
                            isValid = false;
                        }
                    } else {
                        isValid = false;
                    }
                }

                if (isValid && indexCatCliente > -1) {
                    pattern = Pattern.compile(".+_CATCLIENTE(\\d+).*");
                    matcher = pattern.matcher(entryLoop.getKey());

                    if (filters.getCodCatCliente() != null //
                            && filters.getCodCatCliente() != 0 //
                            && matcher.matches() //
                            && matcher.group(1).equals(filters.getCodCatCliente().toString())) {
                        prioridad++;
                    } else {
                        isValid = false;
                    }
                }

                if (isValid) {
                    values[prioridad] = value = entryLoop.getValue();
                }
            }
        }

        for (int i = values.length - 1; i >= 0; i--) {
            if (values[i] != null) {
                value = values[i];
                break;
            }
        }

        if (value == null) {
            return Optional.empty();
        } else {
            return Optional.of(value);
        }
    }
}
