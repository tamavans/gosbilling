package es.gossan.gosbilling.integracion.krill.business;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import com.squareup.okhttp.logging.HttpLoggingInterceptor;
import com.squareup.okhttp.logging.HttpLoggingInterceptor.Level;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.dto.ErrorDTO;
import es.gossan.gosbilling.integracion.krill.mapper.KrillMapper;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.it.krill.api.IspApi;
import es.gossan.it.krill.api.PbxApi;
import es.gossan.it.krill.model.Context;
import es.gossan.it.krill.model.CpeModels;
import es.gossan.it.krill.model.CpeProfile;
import es.gossan.it.krill.model.CpeWithMetadata;
import es.gossan.it.krill.model.Customer;
import es.gossan.it.krill.model.InlineResponse2001;
import es.gossan.it.krill.model.InlineResponse20011;
import es.gossan.it.krill.model.InlineResponse2002;
import es.gossan.it.krill.model.InlineResponse2003;
import es.gossan.it.krill.model.InlineResponse2004;
import es.gossan.it.krill.model.InlineResponse2005;
import es.gossan.it.krill.model.PBX;
import es.gossan.it.krill.model.Pots;
import es.gossan.it.krill.model.SettingsTuple;
import es.gossan.it.rest.client.ApiClient;
import es.gossan.it.rest.client.ApiException;
import es.gossan.it.rest.client.Configuration;
import es.gossan.services.dto.krillws.AddressProfileDTO;
import es.gossan.services.dto.krillws.CPEDTO;
import es.gossan.services.dto.krillws.CPEModelDTO;
import es.gossan.services.dto.krillws.CPEProfileDTO;
import es.gossan.services.dto.krillws.CityDTO;
import es.gossan.services.dto.krillws.ContextDTO;
import es.gossan.services.dto.krillws.CountryDTO;
import es.gossan.services.dto.krillws.CustomerDTO;
import es.gossan.services.dto.krillws.KrillCPEDTO;
import es.gossan.services.dto.krillws.KrillCustomerDTO;
import es.gossan.services.dto.krillws.LineaProfileDTO;
import es.gossan.services.dto.krillws.PBXDTO;
import es.gossan.services.dto.krillws.PotsDTO;
import es.gossan.services.dto.krillws.TVProfileDTO;

public class KrillV2Business implements IKrillBusiness {

    private static final String USER_AGENT = "gossan-gosbilling";
    private static final int ISP_CPES_LIST_LIMIT = 1000;
    private static final int ISP_POTSES_LIST_LIMIT = 1000;

    private static final long serialVersionUID = -7336532454377633205L;
    private static final Logger logger = Logger.getLogger(KrillV2Business.class);
    private IParamGSBusiness paramGSBusiness;
    private String profile = null;

    private IspApi ispApi;
    private PbxApi pbxApi;

    public void init() {
        try {
            HttpLoggingInterceptor httpLoggingInterceptor = new HttpLoggingInterceptor(new HttpLoggingInterceptor.Logger() {

                @Override
                public void log(String message) {
                    if (logger.isInfoEnabled())
                        logger.info(message);
                }
            });
            httpLoggingInterceptor.setLevel(Level.BODY);

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.KRILL_DEBUG);

            ApiClient apiClient = Configuration.getDefaultApiClient();

            apiClient.setUserAgent(USER_AGENT);
            apiClient.setLoggingInterceptor(httpLoggingInterceptor);
            apiClient.setDebugging((param != null && !StringUtils.isBlank(param.getValor())));

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.KRILL_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                apiClient.setBasePath(param.getValor());
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.KRILL_USER);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                apiClient.setUsername(param.getValor());
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.KRILL_PASS);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                apiClient.setPassword(param.getValor());
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.KRILL_PROFILE);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                profile = param.getValor();
            }

            ispApi = new IspApi(apiClient);
            pbxApi = new PbxApi(apiClient);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    public KrillV2Business(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
        init();
    }

    private String encodeExternalId(String id) {
        if (!StringUtils.isBlank(this.profile) && !StringUtils.isBlank(id))
            return new StringBuilder(this.profile).append(id).toString();
        return id;
    }

    private String decodeExternalId(String id) {
        if (!StringUtils.isBlank(this.profile) && !StringUtils.isBlank(id))
            return StringUtils.substringAfter(id, this.profile);
        return id;
    }

    @Override
    public ErrorDTO createCustomer(CustomerDTO dto) {
        ErrorDTO error = new ErrorDTO();
        error.setError(Boolean.FALSE);

        try {
            defaultsCustomers(dto);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            error.setError(Boolean.TRUE);
            error.addMessage(e.getMessage());
            return error;
        }

        Customer data = new Customer();
        data.setAddress(dto.getAddress());
        data.setCity(dto.getCity());
        data.setComment(dto.getComment());
        data.setCountry(dto.getCountry());
        data.setExternalId(encodeExternalId(dto.getExternal_id()));
        data.setName(dto.getName());
        data.setSurname(dto.getSurname());

        if (StringUtils.isNotBlank(dto.getLatitude())) {
            try {
                data.setLatitude(BigDecimal.valueOf(Long.parseLong(dto.getLatitude())));
            } catch (NumberFormatException e) {
                logger.error(e.getMessage(), e);
            }
        }

        if (StringUtils.isNotBlank(dto.getLongitude())) {
            try {
                data.setLongitude(BigDecimal.valueOf(Long.parseLong(dto.getLongitude())));
            } catch (NumberFormatException e) {
                logger.error(e.getMessage(), e);
            }
        }

        if (StringUtils.isNotBlank(dto.getPostalcode())) {
            try {
                data.setPostalcode(Integer.parseInt(dto.getPostalcode()));
            } catch (NumberFormatException e) {
                logger.error(e.getMessage(), e);
            }
        }

        try {
            data = ispApi.ispCustomersCreate(data);
            data.setExternalId(decodeExternalId(data.getExternalId()));
        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            error.setError(Boolean.TRUE);
            error.addMessage(StringUtils.isNotBlank(e.getResponseBody()) ? e.getResponseBody() : e.getMessage());
        }

        return error;
    }

    private void defaultsCustomers(CustomerDTO dto) throws BusinessException {

        if (StringUtils.isBlank(dto.getName())) {
            throw new BusinessException("Faltan Datos", new Exception());
        }

        if (dto.getComment() == null) {
            dto.setComment("Gossan");
        }

        if (dto.getSurname() == null) {
            dto.setSurname(" ");
        }

        String cLabel = null;
        List<CityDTO> cities = this.readCities();
        if (cities != null) {
            for (CityDTO c : cities) {
                if (StringUtils.equalsIgnoreCase(c.getLabel(), dto.getCity())) {
                    cLabel = c.getString();
                    break;
                } else {
                    if (StringUtils.containsIgnoreCase(c.getLabel(), dto.getCity())) {
                        cLabel = c.getString();
                    }
                }
            }
        }

        dto.setCity(cLabel);

        cLabel = null;
        List<CountryDTO> countries = this.readCountries();
        if (countries != null) {
            for (CountryDTO c : countries) {
                if (StringUtils.equalsIgnoreCase(c.getLabel(), dto.getCity())) {
                    cLabel = c.getString();
                    break;
                } else {
                    if (StringUtils.containsIgnoreCase(c.getLabel(), dto.getCity())) {
                        cLabel = c.getString();
                    }
                }
            }
        }

        dto.setCountry(cLabel);
    }

    public List<CountryDTO> readCountries() throws BusinessException {
        List<CountryDTO> countrydtoList = new ArrayList<>();
        List<SettingsTuple> countryList = null;

        try {
            countryList = ispApi.ispCountriesList();
        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        if (countryList == null) {
            return countrydtoList;
        }

        for (SettingsTuple country : countryList) {
            CountryDTO countryDto = new CountryDTO();

            if (country == null) {
                continue;
            }

            countryDto.setLabel(country.getLabel());
            countryDto.setString(country.getString());
            countrydtoList.add(countryDto);
        }

        return countrydtoList;
    }

    public List<CityDTO> readCities() throws BusinessException {
        List<CityDTO> citydtoList = new ArrayList<>();
        List<SettingsTuple> cityList = null;

        try {
            cityList = ispApi.ispCitiesList();
        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        if (cityList == null) {
            return citydtoList;
        }

        for (SettingsTuple city : cityList) {
            CityDTO citydto = new CityDTO();

            if (city == null) {
                continue;
            }

            citydto.setLabel(city.getLabel());
            citydto.setString(city.getString());
            citydtoList.add(citydto);
        }

        return citydtoList;
    }

    @Override
    public KrillCustomerDTO readCustomer(String idExterno) throws BusinessException {
        return readCustomerFull(idExterno);
    }

    @Override
    public KrillCustomerDTO readCustomerFull(String idExterno) throws BusinessException {
        KrillCustomerDTO dto = null;
        try {
            InlineResponse2004 responseIsp = ispApi.ispCustomersList(null, null, encodeExternalId(idExterno), null, null, null, null, null, null,
                    null, null, null, null);

            if (responseIsp != null && responseIsp.getResults() != null && !responseIsp.getResults().isEmpty()) {
                List<Customer> clientesList = responseIsp.getResults();

                dto = new KrillCustomerDTO();
                dto.setCustomer(KrillMapper.objectToDto(clientesList.get(0)));

                String idCustomer = String.valueOf(clientesList.get(0).getId());
                InlineResponse2003 responseCpes = ispApi.ispCpesList(null, null, idCustomer, null, null, null, null, null, null, null, null, null,
                        null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, ISP_CPES_LIST_LIMIT, null);

                if (responseCpes != null && responseCpes.getResults() != null) {
                    List<CpeWithMetadata> cpesList = responseCpes.getResults();

                    dto.setCpes(new ArrayList<>());
                    for (CpeWithMetadata cpes : cpesList) {
                        String idCpe = String.valueOf(cpes.getId());
                        InlineResponse2005 responsePotses = ispApi.ispPotsesList(idCpe, null, null, null, null, null, null, null, null, null, null,
                                null, null, null, null, null, null, null, null, null, null, ISP_POTSES_LIST_LIMIT, null);

                        if (responsePotses != null) {
                            KrillCPEDTO cpedto = new KrillCPEDTO();
                            List<Pots> potsList = responsePotses.getResults();
                            List<PotsDTO> potsDtoList = new ArrayList<>();

                            for (Pots pots : potsList) {
                                if (pots == null) {
                                    continue;
                                }

                                potsDtoList.add(KrillMapper.objectToDto(pots));
                            }

                            cpedto.setCpe(KrillMapper.objectToDto(cpes));
                            cpedto.setPotses(potsDtoList);
                            dto.getCpes().add(cpedto);
                        }
                    }
                }
            }
        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return dto;
    }

    @Override
    public ErrorDTO updateCustomer(CustomerDTO dto) throws BusinessException {
        ErrorDTO error = new ErrorDTO();
        error.setError(Boolean.FALSE);

        try {
            if (StringUtils.isBlank(dto.getName())) {
                throw new BusinessException("Faltan Datos", new Exception());
            }

            defaultsCustomers(dto);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            error.setError(Boolean.TRUE);
            error.addMessage(e.getMessage());
            return error;
        }

        try {
            Customer data = KrillMapper.dtoToObject(dto);
            data.setExternalId(encodeExternalId(data.getExternalId()));

            ispApi.ispCustomersUpdate(Integer.parseInt(dto.getId().toString()), data);
            data.setExternalId(decodeExternalId(data.getExternalId()));
        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            error.setError(Boolean.TRUE);
            error.addMessage(StringUtils.isNotBlank(e.getResponseBody()) ? e.getResponseBody() : e.getMessage());
        }

        return error;
    }

    @Override
    public ErrorDTO deleteCustomer(String idCustomer) throws BusinessException {
        ErrorDTO error = new ErrorDTO();
        error.setError(Boolean.FALSE);

        try {
            ispApi.ispCustomersDelete(Integer.parseInt(idCustomer));
        } catch (NumberFormatException e) {
            logger.error(e.getMessage(), e);
            error.setError(Boolean.TRUE);
            error.addMessage(e.getMessage());
        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            error.setError(Boolean.TRUE);
            error.addMessage(StringUtils.isNotBlank(e.getResponseBody()) ? e.getResponseBody() : e.getMessage());
        }

        return error;
    }

    private List<PotsDTO> readPots(String idCPE) throws BusinessException {
        List<PotsDTO> potsDtoList = new ArrayList<>();

        try {
            InlineResponse2005 response = ispApi.ispPotsesList(idCPE, null, null, null, null, null, null, null, null, null, null, null, null, null,
                    null, null, null, null, null, null, null, ISP_POTSES_LIST_LIMIT, null);

            if (response != null) {
                List<Pots> potsList = response.getResults();

                for (Pots pots : potsList) {
                    if (pots == null) {
                        continue;
                    }

                    potsDtoList.add(KrillMapper.objectToDto(pots));
                }

            }
        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return potsDtoList;
    }

    private ErrorDTO updatePots(PotsDTO dto) {
        ErrorDTO error = new ErrorDTO();
        error.setError(Boolean.FALSE);

        try {
            Integer id = Integer.valueOf(dto.getId().intValue());
            ispApi.ispPotsesUpdate(id, KrillMapper.dtoToObject(dto));
        } catch (NumberFormatException e) {
            logger.error(e.getMessage(), e);
            error.setError(Boolean.TRUE);
            error.addMessage(e.getMessage());
        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            error.setError(Boolean.TRUE);
            error.addMessage(StringUtils.isNotBlank(e.getResponseBody()) ? e.getResponseBody() : e.getMessage());
        }

        return error;
    }

    @Override
    public ErrorDTO createCPE(KrillCPEDTO dto) throws BusinessException {
        ErrorDTO error = new ErrorDTO();
        error.setError(Boolean.FALSE);

        try {
            CpeWithMetadata data = ispApi.ispCpesCreate(KrillMapper.dtoToObject(dto));

            List<PotsDTO> listPotsDTO = readPots(data.getId().toString());
            Map<Long, PotsDTO> potsMapCreated = new HashMap<>();
            for (PotsDTO potsDTO : listPotsDTO) {
                if (potsDTO == null || potsDTO.getOrder() == null) {
                    continue;
                }

                potsMapCreated.put(potsDTO.getOrder(), potsDTO);
            }

            for (PotsDTO potsUpdated : dto.getPotses()) {
                ErrorDTO err = null;

                if (potsUpdated == null || potsUpdated.getOrder() == null || potsUpdated.getId() == null) {
                    continue;
                }

                if (potsMapCreated.containsKey(potsUpdated.getOrder())) {
                    err = updatePots(potsMapCreated.get(potsUpdated.getOrder()));
                }

                if (err != null && Boolean.TRUE.equals(err.getError())) {
                    error.addMessage(err.sumary());
                }
            }
        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            error.setError(Boolean.TRUE);
            error.addMessage(StringUtils.isNotBlank(e.getResponseBody()) ? e.getResponseBody() : e.getMessage());
        }

        return error;
    }

    @Override
    public KrillCPEDTO readCPE(String idCPE) throws BusinessException {
        KrillCPEDTO dto = new KrillCPEDTO();

        try {
            CpeWithMetadata data = ispApi.ispCpesRead(Integer.parseInt(idCPE));

            if (data != null) {
                dto.setCpe(KrillMapper.objectToDto(data));
            }

            if (dto.getCpe() != null) {
                dto.setPotses(readPots(dto.getCpe().getId().toString()));
            }

        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return dto;
    }

    @Override
    public KrillCPEDTO readCPERef(String referencia) throws BusinessException {
        KrillCPEDTO dto = new KrillCPEDTO();

        try {
            InlineResponse2003 dataCpe = null;

            if (referencia != null && referencia.length() == 12) {
                // Filtrado por mac
                dataCpe = ispApi.ispCpesList(null, null, null, null, null, null, null, null, referencia, null, null, null, null, null, null, null,
                        null, null, null, null, null, null, null, null, null, null, null, null, ISP_CPES_LIST_LIMIT, null);
            }

            if (dataCpe == null || dataCpe.getResults() == null || dataCpe.getResults().isEmpty()) {
                // Filtrado por sn
                dataCpe = ispApi.ispCpesList(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                        referencia, null, null, null, null, null, null, null, null, null, null, ISP_CPES_LIST_LIMIT, null);
            }

            if (dataCpe != null && dataCpe.getResults() != null && !dataCpe.getResults().isEmpty()) {
                CPEDTO dtocpe = KrillMapper.objectToDto(dataCpe.getResults().get(0));
                List<PotsDTO> dataPots = readPots(dtocpe.getId().toString());

                dto.setCpe(dtocpe);
                dto.setPotses(dataPots);
            }

        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return dto;
    }

    @Override
    public ErrorDTO updateCPE(KrillCPEDTO dto) throws BusinessException {
        ErrorDTO error = new ErrorDTO();
        error.setError(Boolean.FALSE);

        try {
            CpeWithMetadata data = KrillMapper.dtoToObject(dto);

            ispApi.ispCpesUpdate(Integer.valueOf(dto.getCpe().getId().intValue()), data);

            List<PotsDTO> listPotsDTO = readPots(dto.getCpe().getId().toString());
            Map<Long, PotsDTO> potsMapCreated = new HashMap<>();
            for (PotsDTO potsDTO : listPotsDTO) {
                if (potsDTO == null || potsDTO.getOrder() == null) {
                    continue;
                }

                potsMapCreated.put(potsDTO.getOrder(), potsDTO);
            }

            for (PotsDTO potsUpdated : dto.getPotses()) {
                ErrorDTO err = null;

                if (potsUpdated == null || potsUpdated.getOrder() == null || potsUpdated.getId() == null) {
                    continue;
                }

                // Si existe el pots y es distinto se actualiza
                if (potsMapCreated.containsKey(potsUpdated.getOrder()) && !potsUpdated.equals(potsMapCreated.get(potsUpdated.getOrder()))) {
                    err = updatePots(potsUpdated);
                }

                if (err != null && Boolean.TRUE.equals(err.getError())) {
                    error.addMessage(err.sumary());
                }
            }

        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            error.setError(Boolean.TRUE);
            error.addMessage(StringUtils.isNotBlank(e.getResponseBody()) ? e.getResponseBody() : e.getMessage());
        }

        return error;
    }

    @Override
    public ErrorDTO deleteCPE(String idCPE) throws BusinessException {
        ErrorDTO error = new ErrorDTO();
        error.setError(Boolean.FALSE);

        try {
            ispApi.ispCpesDelete(Integer.parseInt(idCPE));
        } catch (NumberFormatException e) {
            logger.error(e.getMessage(), e);
            error.setError(Boolean.TRUE);
            error.addMessage(e.getMessage());
        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            error.setError(Boolean.TRUE);
            error.addMessage(StringUtils.isNotBlank(e.getResponseBody()) ? e.getResponseBody() : e.getMessage());
        }

        return error;
    }

    @Override
    public List<CPEModelDTO> readCPEModels() throws BusinessException {
        List<CPEModelDTO> modeldtoList = new ArrayList<>();
        List<CpeModels> modelList = null;

        try {
            modelList = ispApi.ispCpeModelsList();
        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        if (modelList == null) {
            return modeldtoList;
        }

        for (CpeModels model : modelList) {
            CPEModelDTO dto = KrillMapper.objectToDto(model);
            if (dto != null) {
                modeldtoList.add(dto);
            }
        }

        return modeldtoList;
    }

    @Override
    public List<CPEProfileDTO> readCPEProfile(String tech) throws BusinessException {
        List<CPEProfileDTO> list = new ArrayList<>();
        List<CpeProfile> cpeProfilesList = new ArrayList<>();

        try {
            InlineResponse2002 response = ispApi.ispCpeProfilesList(null, null, StringUtils.isBlank(tech) ? null : tech, null, null,
                    ISP_CPES_LIST_LIMIT, null);

            if (response != null && response.getResults() != null) {
                cpeProfilesList = response.getResults();
            }

        } catch (NumberFormatException e) {
            logger.error(e.getMessage(), e);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        for (CpeProfile cpeprofile : cpeProfilesList) {
            if (cpeprofile == null) {
                continue;
            }

            list.add(KrillMapper.objectToDto(cpeprofile));
        }

        return list;
    }

    @Override
    public List<ContextDTO> readContexts() throws BusinessException {
        List<ContextDTO> contextDtoList = new ArrayList<>();

        try {
            InlineResponse2001 response = ispApi.ispContextsList(null, null, null, null);

            if (response != null && response.getResults() != null) {
                List<Context> contextList = response.getResults();

                for (Context context : contextList) {
                    if (context == null) {
                        continue;
                    }

                    contextDtoList.add(KrillMapper.objectToDto(context));
                }
            }

        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return contextDtoList;
    }

    @Override
    public List<PBXDTO> readPBXs() throws BusinessException {
        List<PBXDTO> pbxDtoList = new ArrayList<>();

        try {
            InlineResponse20011 response = pbxApi.pbxPbxsList(null, null, null, null, null, null, null, null, null);

            if (response != null && response.getResults() != null) {
                List<PBX> pbxList = response.getResults();

                for (PBX pbx : pbxList) {
                    if (pbx == null) {
                        continue;
                    }

                    pbxDtoList.add(KrillMapper.objectToDto(pbx));
                }
            }

        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return pbxDtoList;
    }

    @Override
    public List<TVProfileDTO> readTVProfiles() throws BusinessException {
        List<TVProfileDTO> tvProfileDtoList = new ArrayList<>();
        List<SettingsTuple> tvProfileList = null;

        try {
            tvProfileList = ispApi.ispTvProfilesList();
        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        if (tvProfileList == null) {
            return tvProfileDtoList;
        }

        for (SettingsTuple tvProfile : tvProfileList) {
            TVProfileDTO tvProfileDto = new TVProfileDTO();

            if (tvProfile == null) {
                continue;
            }

            tvProfileDto.setLabel(tvProfile.getLabel());
            tvProfileDto.setString(tvProfile.getString());
            tvProfileDtoList.add(tvProfileDto);
        }

        return tvProfileDtoList;
    }

    @Override
    public List<LineaProfileDTO> readLineaProfiles() throws BusinessException {
        List<LineaProfileDTO> lineProfilesDtoList = new ArrayList<>();
        List<SettingsTuple> lineProfilesList = null;

        try {
            lineProfilesList = ispApi.ispLineProfilesList();
        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        if (lineProfilesList == null) {
            return lineProfilesDtoList;
        }

        for (SettingsTuple lineProfiles : lineProfilesList) {
            LineaProfileDTO lineProfilesDto = new LineaProfileDTO();

            if (lineProfiles == null) {
                continue;
            }

            lineProfilesDto.setLabel(lineProfiles.getLabel());
            lineProfilesDto.setString(lineProfiles.getString());
            lineProfilesDtoList.add(lineProfilesDto);
        }

        return lineProfilesDtoList;
    }

    @Override
    public List<AddressProfileDTO> readAddressProfile() throws BusinessException {
        List<AddressProfileDTO> addressProfileDtoList = new ArrayList<>();
        List<SettingsTuple> addressProfileList = null;

        try {
            addressProfileList = ispApi.ispAddressProfilesList();
        } catch (ApiException e) {
            logger.error(e.getResponseBody(), e);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        if (addressProfileList == null) {
            return addressProfileDtoList;
        }

        for (SettingsTuple addressProfile : addressProfileList) {
            AddressProfileDTO addressProfileDto = new AddressProfileDTO();

            if (addressProfile == null) {
                continue;
            }

            addressProfileDto.setLabel(addressProfile.getLabel());
            addressProfileDto.setString(addressProfile.getString());
            addressProfileDtoList.add(addressProfileDto);
        }

        return addressProfileDtoList;
    }

}
