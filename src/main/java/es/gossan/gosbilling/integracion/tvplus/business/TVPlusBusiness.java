package es.gossan.gosbilling.integracion.tvplus.business;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.entity.ContentType;
import org.apache.log4j.Logger;
import org.codehaus.jackson.map.DeserializationConfig;
import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jackson.map.annotate.JsonSerialize.Inclusion;
import org.codehaus.jackson.type.TypeReference;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.core.utils.HTTPUtils.METHOD;
import es.gossan.gosbilling.integracion.tvplus.dto.LoginTVPlusDTO;
import es.gossan.gosbilling.integracion.tvplus.dto.ParamTVPlusDTO;
import es.gossan.gosbilling.integracion.tvplus.dto.ParamValuesTVPlusDTO;
import es.gossan.gosbilling.integracion.tvplus.dto.PlanTVPlusDTO;
import es.gossan.gosbilling.integracion.tvplus.dto.UserTVPlusAbstractDTO;
import es.gossan.gosbilling.integracion.tvplus.dto.UserTVPlusDTO;
import es.gossan.gosbilling.integracion.tvplus.dto.UserTVPlusReadDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

/**
 * Debe ser session o request
 */
public class TVPlusBusiness implements ITVPlusBusiness {

    private static final Logger logger = Logger.getLogger(TVPlusBusiness.class);
    private static final Map<String, String> manageToken = new ConcurrentHashMap<>(1);

    protected FinalParamGSEnum tvPlusUsr = FinalParamGSEnum.TVPLUS_USR;
    protected FinalParamGSEnum tvPlusPwd = FinalParamGSEnum.TVPLUS_PWD;

    private IParamGSBusiness paramGSBusiness;
    private String urlBase;

    public void init() {
        try {
            ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TVPLUS_URL);
            if (p != null && !StringUtils.isBlank(p.getValor())) {
                urlBase = p.getValor();
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    private HttpResponse doRequest(METHOD method, String url, String data) throws Exception {
        HttpResponse response = null;
        Map<String, String> header = new HashMap<>();
        header.put(HTTPUtils.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());
        header.put("x-access-token", getToken(false));

        response = HTTPUtils.client.send(method, header, url, data, ContentType.APPLICATION_JSON);
        if (response != null && response.getStatusLine().getStatusCode() == HttpStatus.SC_UNAUTHORIZED) {
            header.put(HTTPUtils.AUTH_HEADER.Authorization.name(), getToken(true));
            response = HTTPUtils.client.send(method, header, url, data, ContentType.APPLICATION_JSON);
        }

        return response;
    }

    private String getToken(boolean forceNew) {
        String token = null;
        GosUser gsuser = JSFUtils.instance.getUser();
        if (gsuser != null) {
            token = manageToken.get(String.format("%s_%s", tvPlusUsr.name(), gsuser.getSessionProfile().name()));
            if (StringUtils.isBlank(token) || forceNew) {
                try {
                    ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TVPLUS_URL);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        String urlService = param.getValor();
                        String username = null;
                        String passwd = null;
                        param = paramGSBusiness.obtenerParametro(tvPlusUsr);
                        if (param != null) {
                            username = param.getValor();
                        }
                        param = paramGSBusiness.obtenerParametro(tvPlusPwd);
                        if (param != null) {
                            passwd = param.getValor();
                        }
                        if (passwd == null) {
                            passwd = "";
                        }
                        if (username == null) {
                            username = "";
                        }

                        Map<String, String> header = new HashMap<>();
                        header.put(HTTPUtils.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());

                        HttpResponse response = HTTPUtils.client.send(METHOD.POST, header, urlService + "auth/login",
                                "{ \"username\": \"" + username + "\", \"password\": \"" + passwd + "\"}", ContentType.APPLICATION_JSON);
                        if (response != null && response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                            ObjectMapper omap = new ObjectMapper();
                            omap.configure(DeserializationConfig.Feature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                            LoginTVPlusDTO ldto = omap.readValue(response.getEntity().getContent(), new TypeReference<LoginTVPlusDTO>() {
                            });
                            if (ldto != null && !StringUtils.isBlank(ldto.getToken())) {
                                manageToken.put(String.format("%s_%s", tvPlusUsr.name(), gsuser.getSessionProfile().name()), ldto.getToken());
                                token = ldto.getToken();
                            }
                        }

                    }
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }
            }

        }
        return token;
    }

    public UserTVPlusDTO createUser(UserTVPlusDTO dto) throws RuleException, BusinessException {
        try {
            ObjectMapper omap = new ObjectMapper();
            omap.setSerializationInclusion(Inclusion.NON_NULL);
            if (StringUtils.isBlank(dto.getPassword())) {
                dto.setPassword(null);
            }

            addDomainCarrier(dto);

            HttpResponse response = doRequest(METHOD.POST, urlBase + "user/register", omap.writeValueAsString(dto));
            if (response != null) {
                if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                    omap.configure(DeserializationConfig.Feature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    return omap.readValue(response.getEntity().getContent(), new TypeReference<UserTVPlusDTO>() {
                    });
                } else {
                    // IOUtils.toString(response.getEntity().getContent(), "UTF-8");
                    Map<String, String> map = omap.readValue(response.getEntity().getContent(), Map.class);
                    if (map.containsKey("message")) {
                        throw new RuleException(map.get("message"));
                    }
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            "Error: " + String.valueOf(response.getStatusLine().getStatusCode()));
                }
            }
        } catch (BusinessException | RuleException be) {
            throw be;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return null;
    }

    public void addDomainCarrier(UserTVPlusDTO dto) {
        // se añade el dominio del usuario como carrier.
        GosUser guser = JSFUtils.instance.getUser();
        if (guser != null) {
            List<DomainDTO> li = guser.getDominios();
            if (li != null && !li.isEmpty()) { // nos quedamos con el por defecto, si no tiene con el primero.
                dto.setCarrier(String.valueOf(li.get(0).getId()));
                for (DomainDTO d : li) {
                    if (d.getDf() != null && d.getDf() == 1) {
                        dto.setCarrier(d.getName());
                        break;
                    }
                }
            }
        }
    }

    public UserTVPlusReadDTO updateUser(UserTVPlusDTO dto) throws RuleException, BusinessException {
        try {
            ObjectMapper omap = new ObjectMapper();
            omap.setSerializationInclusion(Inclusion.NON_NULL);
            if (StringUtils.isBlank(dto.getPassword())) {
                dto.setPassword(null);
            }

            // addDomainCarrier(dto);

            HttpResponse response = doRequest(METHOD.PUT, urlBase + "user/" + String.valueOf(dto.getUsername()), omap.writeValueAsString(dto));
            if (response != null) {
                if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                    omap.configure(DeserializationConfig.Feature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    return omap.readValue(response.getEntity().getContent(), new TypeReference<UserTVPlusReadDTO>() {
                    });
                } else {
                    // IOUtils.toString(response.getEntity().getContent(), "UTF-8");
                    Map<String, String> map = omap.readValue(response.getEntity().getContent(), Map.class);
                    if (map != null && map.containsKey("message")) {
                        throw new RuleException(map.get("message"));
                    }
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            "Error: " + String.valueOf(response.getStatusLine().getStatusCode()));
                }
            }
        } catch (BusinessException | RuleException be) {
            throw be;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return null;
    }

    public UserTVPlusReadDTO getUser(UserTVPlusAbstractDTO dto) throws BusinessException {
        try {
            ObjectMapper omap = new ObjectMapper();
            HttpResponse response = doRequest(METHOD.GET, urlBase + "user/id/" + String.valueOf(dto.getId()), "");
            if (response != null) {
                if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                    omap.configure(DeserializationConfig.Feature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    return omap.readValue(response.getEntity().getContent(), new TypeReference<UserTVPlusReadDTO>() {
                    });
                } else {
                    if (response.getStatusLine().getStatusCode() == HttpStatus.SC_NOT_FOUND
                            || response.getStatusLine().getStatusCode() == HttpStatus.SC_FORBIDDEN) {
                        return null;
                    }
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            "Error: " + String.valueOf(response.getStatusLine().getStatusCode()));
                }
            }
        } catch (BusinessException be) {
            throw be;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return null;
    }

    public List<PlanTVPlusDTO> getPlans() throws BusinessException {
        try {
            ObjectMapper omap = new ObjectMapper();
            HttpResponse response = doRequest(METHOD.GET, urlBase + "carrier/plans", "");
            if (response != null) {
                if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                    omap.configure(DeserializationConfig.Feature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    return omap.readValue(response.getEntity().getContent(), new TypeReference<List<PlanTVPlusDTO>>() {
                    });
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            "Error: " + String.valueOf(response.getStatusLine().getStatusCode()));
                }
            }
        } catch (BusinessException be) {
            throw be;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return null;
    }

    public List<ParamValuesTVPlusDTO> statusUser() throws BusinessException {
        try {
            ObjectMapper omap = new ObjectMapper();
            HttpResponse response = doRequest(METHOD.GET, urlBase + "config/param/statusUser", "");
            if (response != null) {
                if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                    omap.configure(DeserializationConfig.Feature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    ParamTVPlusDTO p = omap.readValue(response.getEntity().getContent(), new TypeReference<ParamTVPlusDTO>() {
                    });
                    if (p != null)
                        return p.getValues();
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            "Error: " + String.valueOf(response.getStatusLine().getStatusCode()));
                }
            }
        } catch (BusinessException be) {
            throw be;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return null;
    }

    public UserTVPlusReadDTO deleteUser(UserTVPlusAbstractDTO dto) throws BusinessException {
        try {
            ObjectMapper omap = new ObjectMapper();
            HttpResponse response = doRequest(METHOD.DELETE, urlBase + "user/delete?username=" + String.valueOf(dto.getId()), "");
            if (response != null) {
                if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                    omap.configure(DeserializationConfig.Feature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    return omap.readValue(response.getEntity().getContent(), new TypeReference<UserTVPlusReadDTO>() {
                    });
                } else {
                    if (response.getStatusLine().getStatusCode() == HttpStatus.SC_NOT_FOUND
                            || response.getStatusLine().getStatusCode() == HttpStatus.SC_FORBIDDEN) {
                        return null;
                    }
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            "Error: " + String.valueOf(response.getStatusLine().getStatusCode()));
                }
            }
        } catch (BusinessException be) {
            throw be;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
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
