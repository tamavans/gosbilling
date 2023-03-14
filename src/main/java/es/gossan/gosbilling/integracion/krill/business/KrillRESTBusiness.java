package es.gossan.gosbilling.integracion.krill.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.dto.ErrorDTO;
import es.gossan.core.utils.RestUtils;
import es.gossan.core.utils.RestUtils.AUTH_HEADER;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.services.dto.krillws.AddressProfileDTO;
import es.gossan.services.dto.krillws.CPEModelDTO;
import es.gossan.services.dto.krillws.CPEProfileDTO;
import es.gossan.services.dto.krillws.ContextDTO;
import es.gossan.services.dto.krillws.CustomerDTO;
import es.gossan.services.dto.krillws.KrillCPEDTO;
import es.gossan.services.dto.krillws.KrillCustomerDTO;
import es.gossan.services.dto.krillws.LineaProfileDTO;
import es.gossan.services.dto.krillws.PBXDTO;
import es.gossan.services.dto.krillws.TVProfileDTO;

public class KrillRESTBusiness implements IKrillBusiness {

    private static final long serialVersionUID = 7128164979269081409L;
    private static final Logger logger = Logger.getLogger(KrillRESTBusiness.class);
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

    public KrillRESTBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
        init();
    }

    @Override
    public ErrorDTO createCustomer(CustomerDTO dto) {
        ErrorDTO error = new ErrorDTO();
        error.setError(Boolean.FALSE);
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        try {
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.POST, AUTH_HEADER.tokenId, urlService + "/krillws/customer",
                    apiToken, mapper.writeValueAsString(dto), "application/json; charset=utf-8", "application/json; charset=utf-8",
                    org.apache.http.entity.ContentType.APPLICATION_JSON);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                error = mapper.readValue(response.toString().getBytes(), ErrorDTO.class);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            error.setError(Boolean.TRUE);
            error.addMessage(ex.getMessage());
        }
        return error;
    }

    @Override
    public KrillCustomerDTO readCustomer(String idExterno) throws BusinessException {
        KrillCustomerDTO kcdto = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/krillws/customer/" + String.valueOf(idExterno), apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                kcdto = mapper.readValue(response.toString().getBytes(), KrillCustomerDTO.class);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }

        return kcdto;
    }

    @Override
    public KrillCustomerDTO readCustomerFull(String idExterno) throws BusinessException {
        KrillCustomerDTO kcdto = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/krillws/customer/" + String.valueOf(idExterno) + "/full", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                kcdto = mapper.readValue(response.toString().getBytes(), KrillCustomerDTO.class);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }

        return kcdto;
    }

    @Override
    public ErrorDTO updateCustomer(CustomerDTO dto) throws BusinessException {
        ErrorDTO error = new ErrorDTO();
        error.setError(Boolean.FALSE);
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.PUT, AUTH_HEADER.tokenId, urlService + "/krillws/customer", apiToken,
                    mapper.writeValueAsString(dto), "application/json; charset=utf-8", "application/json; charset=utf-8",
                    org.apache.http.entity.ContentType.APPLICATION_JSON);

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

    @Override
    public ErrorDTO deleteCustomer(String idCustomer) throws BusinessException {
        ErrorDTO error = new ErrorDTO();
        error.setError(Boolean.FALSE);
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.DELETE, AUTH_HEADER.tokenId,
                    urlService + "/krillws/customer/" + idCustomer, apiToken, "");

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

    @Override
    public ErrorDTO createCPE(KrillCPEDTO dto) throws BusinessException {
        ErrorDTO error = new ErrorDTO();
        error.setError(Boolean.FALSE);
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.POST, AUTH_HEADER.tokenId, urlService + "/krillws/cpe/", apiToken,
                    mapper.writeValueAsString(dto), "application/json; charset=utf-8", "application/json; charset=utf-8",
                    org.apache.http.entity.ContentType.APPLICATION_JSON);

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

    @Override
    public KrillCPEDTO readCPE(String idCPE) throws BusinessException {
        KrillCPEDTO kcdto = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId, urlService + "/krillws/cpe/" + idCPE,
                    apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                kcdto = mapper.readValue(response.toString().getBytes(), KrillCPEDTO.class);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }

        return kcdto;
    }

    @Override
    public KrillCPEDTO readCPERef(String referencia) throws BusinessException {
        KrillCPEDTO kcdto = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/krillws/cpe/mac/" + referencia, apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                kcdto = mapper.readValue(response.toString().getBytes(), KrillCPEDTO.class);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }

        return kcdto;
    }

    @Override
    public ErrorDTO updateCPE(KrillCPEDTO dto) throws BusinessException {
        ErrorDTO error = new ErrorDTO();
        error.setError(Boolean.FALSE);
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.PUT, AUTH_HEADER.tokenId, urlService + "/krillws/cpe/", apiToken,
                    mapper.writeValueAsString(dto), "application/json; charset=utf-8", "application/json; charset=utf-8",
                    org.apache.http.entity.ContentType.APPLICATION_JSON);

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

    @Override
    public ErrorDTO deleteCPE(String idCPE) throws BusinessException {
        ErrorDTO error = new ErrorDTO();
        error.setError(Boolean.FALSE);
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.DELETE, AUTH_HEADER.tokenId, urlService + "/krillws/cpe/" + idCPE,
                    apiToken, "");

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

    @Override
    public List<CPEModelDTO> readCPEModels() throws BusinessException {
        List<CPEModelDTO> list = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId, urlService + "/krillws/cpe_models",
                    apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.toString().getBytes(), new TypeReference<List<CPEModelDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return list;
    }

    @Override
    public List<CPEProfileDTO> readCPEProfile(String tech) throws BusinessException {
        List<CPEProfileDTO> list = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = null;
            if (StringUtils.isBlank(tech)) {
                response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId, urlService + "/krillws/cpe_profile", apiToken,
                        null);
            } else {
                response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId, urlService + "/krillws/cpe_profile/" + tech,
                        apiToken, null);
            }

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.toString().getBytes(), new TypeReference<List<CPEProfileDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return list;
    }

    @Override
    public List<ContextDTO> readContexts() throws BusinessException {
        List<ContextDTO> list = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId, urlService + "/krillws/contexts", apiToken,
                    null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.toString().getBytes(), new TypeReference<List<ContextDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return list;
    }

    @Override
    public List<PBXDTO> readPBXs() throws BusinessException {
        List<PBXDTO> list = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId, urlService + "/krillws/bpxs", apiToken,
                    null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.toString().getBytes(), new TypeReference<List<PBXDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return list;
    }

    @Override
    public List<TVProfileDTO> readTVProfiles() throws BusinessException {
        List<TVProfileDTO> list = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId, urlService + "/krillws/tv_profile",
                    apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.toString().getBytes(), new TypeReference<List<TVProfileDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return list;
    }

    @Override
    public List<LineaProfileDTO> readLineaProfiles() throws BusinessException {
        List<LineaProfileDTO> list = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId, urlService + "/krillws/line_profile",
                    apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.toString().getBytes(), new TypeReference<List<LineaProfileDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return list;
    }

    @Override
    public List<AddressProfileDTO> readAddressProfile() throws BusinessException {
        List<AddressProfileDTO> list = null;
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        try {
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId, urlService + "/krillws/address_profile",
                    apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.toString().getBytes(), new TypeReference<List<AddressProfileDTO>>() {
                });
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return list;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
