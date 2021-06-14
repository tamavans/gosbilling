package es.gossan.gosbilling.integracion.telefonia;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.entity.ContentType;
import org.apache.log4j.Logger;
import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jackson.map.annotate.JsonSerialize.Inclusion;
import org.codehaus.jackson.type.TypeReference;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.utils.RestUtils;
import es.gossan.core.utils.RestUtils.AUTH_HEADER;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.services.dto.telefonia.fijo.AltaLineaFijaAireDTO;
import es.gossan.services.dto.telefonia.fijo.ConsultaPortabilidadDTO;
import es.gossan.services.dto.telefonia.fijo.EstadoPortabilidadEnum;
import es.gossan.services.dto.telefonia.fijo.TarifasEnum;
import es.gossan.services.dto.telefonia.fijo.TipoClienteEnum;
import es.gossan.services.dto.telefonia.fijo.TipoDocumentoEnum;
import es.gossan.services.dto.telefonia.fijo.TipoPortabilidadEnum;
import es.gossan.services.dto.telefonia.movil.CodDescDTO;
import es.gossan.services.dto.telefonia.movil.ErrorDTO;

public class AireFijoBusiness implements IAireFijoBusiness {

    private static final Logger logger = Logger.getLogger(AireFijoBusiness.class);

    private IParamGSBusiness paramGSBusiness;
    private String urlService = "";
    private String apiToken = "";

    public void init() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOSSERVICES_API);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                urlService = param.getValor();
            }
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOSSERVICES_TOKEN);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                apiToken = param.getValor();
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    public List<CodDescDTO> obtenerEstadosPortabilidad() {
        List<CodDescDTO> result = new ArrayList<>();
        for (EstadoPortabilidadEnum estados : EstadoPortabilidadEnum.values())
            result.add(new CodDescDTO(estados.name(), estados.getValor()));
        return result;
    }

    @Override
    public List<ConsultaPortabilidadDTO> buscarPortabilidades(String estado) throws BusinessException {
        List<ConsultaPortabilidadDTO> list = null;
        try {

            if (StringUtils.isBlank(estado)) {
                estado = "empty";
            }
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/telefonia/aire/portabilidad/fijo/" + estado, apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.toString().getBytes(), new TypeReference<List<ConsultaPortabilidadDTO>>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return list;
    }

    @Override
    public ErrorDTO altaLineaFijoPortabilidad(AltaLineaFijaAireDTO dto) throws BusinessException {

        ErrorDTO err = null;
        try {
            ObjectMapper mapper = new ObjectMapper();
            // mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.POST, AUTH_HEADER.tokenId,
                    urlService + "/telefonia/aire/portabilidad/fijo/", apiToken, mapper.writeValueAsString(dto), "application/json; charset=utf-8",
                    "application/json; charset=utf-8", ContentType.APPLICATION_JSON);
            logger.debug(response);
            if (!StringUtils.isBlank(response)) {
                err = mapper.readValue(response.toString().getBytes(), new TypeReference<ErrorDTO>() {
                });
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return err;
    }

    @Override
    public List<CodDescDTO> obtenerTarifas() {
        List<CodDescDTO> result = new ArrayList<>();
        for (TarifasEnum t : TarifasEnum.values())
            result.add(new CodDescDTO(t.name(), t.getLabel()));
        return result;
    }

    @Override
    public List<CodDescDTO> obtenerTiposClientes() {
        List<CodDescDTO> result = new ArrayList<>();
        for (TipoClienteEnum item : TipoClienteEnum.values())
            result.add(new CodDescDTO(String.valueOf(item.getValor()), item.name()));
        return result;
    }

    @Override
    public List<CodDescDTO> obtenerTiposPortabilidad() {
        List<CodDescDTO> result = new ArrayList<>();
        for (TipoPortabilidadEnum item : TipoPortabilidadEnum.values())
            result.add(new CodDescDTO(item.name(), item.name()));
        return result;
    }

    @Override
    public List<CodDescDTO> obtenerTiposDocumento() {
        List<CodDescDTO> result = new ArrayList<>();
        for (TipoDocumentoEnum item : TipoDocumentoEnum.values())
            result.add(new CodDescDTO(String.valueOf(item.getValor()), item.name()));
        return result;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
