package es.gossan.gosbilling.param.gs.business;

import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.gs.dto.TipoGSEnum;
import es.gossan.gosbilling.param.gs.mapper.ParamGSMapper;

public class ParamGSBusiness extends AdapterBasicBusiness<ParamGSDTO, ParamGSMapper> implements IParamGSBusiness, Serializable {

    private static final long serialVersionUID = 184564712250334402L;

    private static final String FILTER_PATTERN = ".+%s(\\d+).*";
    private static final String FILTER_KEY_CAT_CLIENTE = "_CAT_CLIENTE=";
    private static final String FILTER_KEY_FECHA_EMISION = "_FECHA_EMISION=";
    private static final String FILTER_KEY_TIP_DOCUM = "_TIP_DOCUM=";
    private static final String FILTER_KEY_SERIE = "_SERIE=";

    private CacheGSParamService cacheGSParamService;

    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(ParamGSDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        if (dto.getTipo() == null) {
            dto.setTipo(TipoGSEnum.SIMPLE.getValue());
        }
        if (StringUtils.isBlank(dto.getToken())) {
            dto.setToken(",");
        }
    }

    @Override
    protected void beforeModify(ParamGSDTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getKey())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    public ParamGSDTO findById(ParamGSDTO dto) throws BusinessException, RuleException {

        if (dto != null && !StringUtils.isBlank(dto.getKey())) {
            Optional<ParamGSDTO> param = cacheGSParamService.getParam(dto.getKey());

            if (param.isPresent())
                return param.get();
        }
        return null;
    }

    @Override
    protected void afterModify(ParamGSDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);

        cacheGSParamService.setParam(dto);
    }

    @Override
    public ParamGSDTO obtenerParametro(final FinalParamGSEnum parametro) throws BusinessException {
        if (parametro == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "No se ha informodo la key del parametro");
        } else {
            return obtenerParametro(parametro.getKey());
        }
    }

    @Override
    public ParamGSDTO obtenerParametro(String parametro) throws BusinessException {

        if (StringUtils.isBlank(parametro)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "No se ha informodo la key del parametro");
        }

        try {
            ParamGSDTO dto = new ParamGSDTO();
            dto.setKey(parametro);
            return findById(dto);
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public ParamGSDTO obtenerParametro(final FinalParamGSEnum parametro, Filters filters) throws BusinessException {
        if (parametro == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "No se ha informodo la key del parametro");
        } else {
            if (filters == null)
                return obtenerParametro(parametro);

            return obtenerParametro(parametro.getKey(), filters);
        }
    }

    @Override
    public ParamGSDTO obtenerParametro(String parametro, Filters filters) throws BusinessException {

        if (StringUtils.isBlank(parametro)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "No se ha informodo la key del parametro");
        }

        if (filters == null)
            return obtenerParametro(parametro);

        ParamGSDTO dto = new ParamGSDTO();

        dto.setKey(parametro);

        Optional<ParamGSDTO> param = findParamFilters(cacheGSParamService.getAll(), dto.getKey(), filters);

        if (param.isPresent()) {
            return param.get();
        }

        return null;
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
    private Optional<ParamGSDTO> findParamFilters(List<ParamGSDTO> listParam, String paramId, Filters filters) {
        ParamGSDTO[] values = { null, null, null, null, null };
        int prioridad;
        boolean isValid;
        Pattern pattern = null;
        Matcher matcher = null;

        for (ParamGSDTO param : listParam) {

            if (param.getKey().startsWith(paramId)) {
                prioridad = 0;

                // Verifico que el parametro obtenido corresponde a la clave solicitada
                int indexSerie = param.getKey().indexOf(FILTER_KEY_SERIE);
                int indexTipDocum = param.getKey().indexOf(FILTER_KEY_TIP_DOCUM);
                int indexFechaEmision = param.getKey().indexOf(FILTER_KEY_FECHA_EMISION);
                int indexCatCliente = param.getKey().indexOf(FILTER_KEY_CAT_CLIENTE);

                int indexMenor = 9999;

                if (indexSerie > -1 && indexSerie < indexMenor)
                    indexMenor = indexSerie;

                if (indexTipDocum > -1 && indexTipDocum < indexMenor)
                    indexMenor = indexTipDocum;

                if (indexFechaEmision > -1 && indexFechaEmision < indexMenor)
                    indexMenor = indexFechaEmision;

                if (indexCatCliente > -1 && indexCatCliente < indexMenor)
                    indexMenor = indexCatCliente;

                if (indexMenor > -1 && indexMenor < 9999)
                    isValid = param.getKey().substring(0, indexMenor).equals(paramId);
                else
                    isValid = param.getKey().equals(paramId);

                // Comienzo las validaciones de cada parámetro
                if (isValid && indexSerie > -1) {
                    pattern = Pattern.compile(String.format(FILTER_PATTERN, FILTER_KEY_SERIE));
                    matcher = pattern.matcher(param.getKey());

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
                    pattern = Pattern.compile(String.format(FILTER_PATTERN, FILTER_KEY_TIP_DOCUM));
                    matcher = pattern.matcher(param.getKey());

                    if (filters.getIndTipoDocumento() != null //
                            && filters.getIndTipoDocumento() != 0 //
                            && matcher.matches() //
                            && matcher.group(1).equals(filters.getIndTipoDocumento().toString())) {
                        prioridad++;
                    } else {
                        isValid = false;
                    }
                }

                if (isValid && indexFechaEmision > -1) {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");

                    pattern = Pattern.compile(String.format(FILTER_PATTERN, FILTER_KEY_FECHA_EMISION));
                    matcher = pattern.matcher(param.getKey());

                    if (matcher.matches()) {
                        Date fechaParametro = null;

                        try {
                            fechaParametro = sdf.parse(matcher.group(1));
                        } catch (ParseException e) {
                            // No hacemos nada
                        }

                        if (filters.getFechaEmision() != null && fechaParametro != null && fechaParametro.compareTo(filters.getFechaEmision()) <= 0) {
                            prioridad++;
                        } else {
                            isValid = false;
                        }
                    } else {
                        isValid = false;
                    }
                }

                if (isValid && indexCatCliente > -1) {
                    pattern = Pattern.compile(String.format(FILTER_PATTERN, FILTER_KEY_CAT_CLIENTE));
                    matcher = pattern.matcher(param.getKey());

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
                    values[prioridad] = param;
                }
            }
        }

        ParamGSDTO value = null;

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

    public void setCacheGSParamService(CacheGSParamService cacheGSParamService) {
        this.cacheGSParamService = cacheGSParamService;
    }

    @Override
    public String obtenerValor(final FinalParamGSEnum parametro) throws BusinessException {
        if (parametro == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "No se ha informodo la key del parametro");
        }
        return obtenerValor(parametro.name());
    }

    @Override
    public String obtenerValor(final String parametro) throws BusinessException {
        if (StringUtils.isBlank(parametro)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "No se ha informodo la key del parametro");
        }
        ParamGSDTO p = obtenerParametro(parametro);
        return p != null ? p.getValor() : null;
    }

    @Override
    public String obtenerValor(final FinalParamGSEnum parametro, String defecto) throws BusinessException {
        String param = obtenerValor(parametro);
        if (StringUtils.isBlank(param)) {
            param = defecto;
        }

        return param;
    }

    @Override
    public String obtenerValor(final String parametro, String defecto) throws BusinessException {
        String param = obtenerValor(parametro);
        if (StringUtils.isBlank(param)) {
            param = defecto;
        }

        return param;
    }

}