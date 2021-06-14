package es.gossan.gosbilling.integracion.calix.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jackson.map.annotate.JsonSerialize.Inclusion;
import org.codehaus.jackson.type.TypeReference;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.dto.ErrorDTO;
import es.gossan.core.utils.RestUtils;
import es.gossan.core.utils.RestUtils.AUTH_HEADER;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.services.dto.calix.cms.GPONONTDTO;
import es.gossan.services.dto.telefonia.movil.CodDescDTO;

public class RESTCalixBusiness implements IRESTCalixBusiness {

    private static final Logger logger = Logger.getLogger(RESTCalixBusiness.class);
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

    // @RequestMapping(value = "/{idCalix}/", method = RequestMethod.POST)
    public ErrorDTO altaGPON(String idCalix, GPONONTDTO gdto) {
        ErrorDTO error = new ErrorDTO();
        error.setError(Boolean.FALSE);
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(Inclusion.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.POST, AUTH_HEADER.tokenId, urlService + "/calix/" + idCalix + "/",
                    apiToken, mapper.writeValueAsString(gdto));

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                error = mapper.readValue(response.toString().getBytes(), ErrorDTO.class);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            error.setError(Boolean.TRUE);
        }
        return error;
    }

    public ErrorDTO actualizarGPON(String idCalix, GPONONTDTO gdto) {
        ErrorDTO error = new ErrorDTO();
        error.setError(Boolean.FALSE);
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(Inclusion.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.PUT, AUTH_HEADER.tokenId, urlService + "/calix/" + idCalix + "/",
                    apiToken, mapper.writeValueAsString(gdto));

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                error = mapper.readValue(response.toString().getBytes(), ErrorDTO.class);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            error.setError(Boolean.TRUE);
        }
        return error;
    }

    public ErrorDTO eliminarGPON(String idCalix, String idONT) throws BusinessException {
        ErrorDTO error = new ErrorDTO();
        error.setError(Boolean.FALSE);
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(Inclusion.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.DELETE, AUTH_HEADER.tokenId,
                    urlService + "/calix/" + idCalix + "/" + idONT, apiToken, "");

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                error = mapper.readValue(response.toString().getBytes(), ErrorDTO.class);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            error.setError(Boolean.TRUE);
        }
        return error;
    }

    // @RequestMapping(value = "/{idCalix}/ont/{cliente}", method = RequestMethod.GET)
    public List<GPONONTDTO> obtenerONT(String idCalix, String cliente) throws BusinessException {
        List<GPONONTDTO> result = null;
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/calix/" + idCalix + "/ont/cliente/" + cliente, apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                result = mapper.readValue(response.toString().getBytes(), new TypeReference<List<GPONONTDTO>>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return result;
    }

    // @RequestMapping(value = "/{idCalix}/ont/{cliente}/servicios", method = RequestMethod.GET)
    public List<GPONONTDTO> obtenerONTServicios(String idCalix, String cliente) throws BusinessException {
        return null;

    }

    public GPONONTDTO obtenerONTSerialNumber(String idCalix, String serial) throws BusinessException {
        GPONONTDTO gdto = null;
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/calix/" + idCalix + "/ont/serial/" + serial, apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                gdto = mapper.readValue(response.toString().getBytes(), GPONONTDTO.class);
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return gdto;
    }

    public ErrorDTO reiniciar(String serial) throws BusinessException {
        ErrorDTO error = null;
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.PUT, AUTH_HEADER.tokenId, urlService + "/calix/reboot/" + serial,
                    apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                error = mapper.readValue(response.toString().getBytes(), ErrorDTO.class);
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return error;
    }

    public ErrorDTO infoTR069(String serial) throws BusinessException {
        ErrorDTO error = null;
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId, urlService + "/calix/tr069/" + serial,
                    apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                error = mapper.readValue(response.toString().getBytes(), ErrorDTO.class);
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return error;
    }

    // @RequestMapping(value = "/{idCalix}/dialplan", method = RequestMethod.GET)
    public List<CodDescDTO> recuperarDialPlan(String idCalix) throws BusinessException {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/calix/" + idCalix + "/dialplan", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                return mapper.readValue(response.toString().getBytes(), new TypeReference<List<CodDescDTO>>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return null;
    }

    // @RequestMapping(value = "/{idCalix}/SipProfile", method = RequestMethod.GET)
    public List<CodDescDTO> recuperarSipProfile(String idCalix) throws BusinessException {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/calix/" + idCalix + "/sipprof", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                return mapper.readValue(response.toString().getBytes(), new TypeReference<List<CodDescDTO>>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return null;
    }

    // @RequestMapping(value = "/{idCalix}/bwprof", method = RequestMethod.GET)
    public List<CodDescDTO> recuperarBwProf(String idCalix) throws BusinessException {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/calix/" + idCalix + "/bwprof", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                return mapper.readValue(response.toString().getBytes(), new TypeReference<List<CodDescDTO>>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return null;
    }

    // @RequestMapping(value = "/{idCalix}/ontprof", method = RequestMethod.GET)
    public List<CodDescDTO> recuperarOntProf(String idCalix) throws BusinessException {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/calix/" + idCalix + "/ontprof", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                return mapper.readValue(response.toString().getBytes(), new TypeReference<List<CodDescDTO>>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return null;
    }

    // @RequestMapping(value = "/{idCalix}/svctagaction", method = RequestMethod.GET)
    public List<CodDescDTO> recuperarSvcTagAction(String idCalix) throws BusinessException {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/calix/" + idCalix + "/svctagaction", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                return mapper.readValue(response.toString().getBytes(), new TypeReference<List<CodDescDTO>>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return null;
    }

    // @RequestMapping(value = "/{idCalix}/ontrgmgmtprof", method = RequestMethod.GET)
    public List<CodDescDTO> recuperarOntRgMgmtProf(String idCalix) throws BusinessException {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/calix/" + idCalix + "/ontrgmgmtprof", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                return mapper.readValue(response.toString().getBytes(), new TypeReference<List<CodDescDTO>>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return null;
    }

    // @RequestMapping(value = "/{idCalix}/dscpmap", method = RequestMethod.GET)
    public List<CodDescDTO> recuperarDscpMap(String idCalix) throws BusinessException {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/calix/" + idCalix + "/dscpmap", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                return mapper.readValue(response.toString().getBytes(), new TypeReference<List<CodDescDTO>>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return null;
    }

    // @RequestMapping(value = "/{idCalix}/ethsecprof", method = RequestMethod.GET)
    public List<CodDescDTO> recuperarEthSecProf(String idCalix) throws BusinessException {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/calix/" + idCalix + "/ethsecprof", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                return mapper.readValue(response.toString().getBytes(), new TypeReference<List<CodDescDTO>>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return null;
    }

    public List<CodDescDTO> recuperarSipGWProfile(String idCalix) throws BusinessException {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/calix/" + idCalix + "/sipgwprof", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                return mapper.readValue(response.toString().getBytes(), new TypeReference<List<CodDescDTO>>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return null;
    }

    public List<CodDescDTO> recuperarMCastProf(String idCalix) throws BusinessException {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/calix/" + idCalix + "/mcastprof", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                return mapper.readValue(response.toString().getBytes(), new TypeReference<List<CodDescDTO>>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return null;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
