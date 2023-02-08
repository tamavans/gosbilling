package es.gossan.gosbilling.clientes.cc.business;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.entity.ContentType;
import org.apache.log4j.Logger;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.ItemDTO;
import es.gossan.core.dto.StreamDTO;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.core.utils.HTTPUtils.METHOD;
import es.gossan.gosbilling.integration.be.connector.GossanBEConnector;
import es.gossan.gosbilling.integration.lleidaNet.dto.ConfigDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class SignatureREBusiness implements ISignatureREBusiness {

    private static final String URI_LLEIDA_NET = "/app/re/signature/lleida-net";
    private static final String URI_VID_SIGNER = "/app/re/signature/vid-signer";

    private static final Logger lOGGER = Logger.getLogger(SignatureREBusiness.class);

    private static final long serialVersionUID = -4639761046921481594L;

    private IParamGSBusiness paramGSBusiness;

    private GossanBEConnector gossanBEConnector;

    private ObjectMapper mapper;

    public void init() {
        mapper = new ObjectMapper();
        mapper.setSerializationInclusion(Include.NON_NULL);
    }

    @Override
    public boolean lleidaNetIsActive() throws BusinessException {
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LLEIDA_NET_URL);
        return param != null && StringUtils.isNoneBlank(param.getValor());
    }

    @Override
    public List<ConfigDTO> lleidaNetGetConfigList() throws BusinessException, RuleException {
        HttpResponse response = null;
        List<ConfigDTO> configList = new ArrayList<>();

        try {
            StringBuilder url = new StringBuilder().append(gossanBEConnector.urlService()).append(URI_LLEIDA_NET).append("/config");

            response = HTTPUtils.client.send(METHOD.GET, gossanBEConnector.headerWithToken(), url.toString(), null, null);

            configList = HTTPUtils.client.readJsonResponse(response, mapper, new TypeReference<List<ConfigDTO>>() {
            });
        } catch (Exception e) {
            lOGGER.error(e.getMessage(), e);
        }

        return configList;
    }

    @Override
    public void lleidaNetSign(Integer configId, StreamDTO streamContrato, Long codCliente) throws BusinessException, RuleException {
        HttpResponse response = null;

        try {
            StringBuilder url = new StringBuilder().append(gossanBEConnector.urlService()).append(URI_LLEIDA_NET).append("/signature/")
                    .append(configId).append("/").append(codCliente);

            response = HTTPUtils.client.send(METHOD.POST, gossanBEConnector.headerWithToken(), url.toString(),
                    mapper.writeValueAsString(streamContrato), ContentType.APPLICATION_JSON);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        HTTPUtils.client.readResponseEmpty(response);
    }

    @Override
    public void lleidaNetSign(Integer configId, StreamDTO streamContrato, Long codCliente, Long codAbonado) throws BusinessException, RuleException {
        HttpResponse response = null;

        try {
            StringBuilder url = new StringBuilder().append(gossanBEConnector.urlService()).append(URI_LLEIDA_NET).append("/signature/")
                    .append(configId).append("/").append(codCliente).append("/").append(codAbonado);

            response = HTTPUtils.client.send(METHOD.POST, gossanBEConnector.headerWithToken(), url.toString(),
                    mapper.writeValueAsString(streamContrato), ContentType.APPLICATION_JSON);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        HTTPUtils.client.readResponseEmpty(response);
    }

    @Override
    public boolean vidSignerIsActive() throws BusinessException {
        HttpResponse response = null;
        boolean isActive = false;

        try {
            StringBuilder url = new StringBuilder().append(gossanBEConnector.urlService()).append(URI_VID_SIGNER).append("/is-active");

            response = HTTPUtils.client.send(METHOD.GET, gossanBEConnector.headerWithToken(), url.toString(), null, null);

            isActive = HTTPUtils.client.readJsonResponse(response, mapper, new TypeReference<Boolean>() {
            });
        } catch (Exception e) {
            lOGGER.error(e.getMessage(), e);
        }

        return isActive;
    }

    @Override
    public List<ItemDTO<String>> vIDsignerDevices() throws BusinessException, RuleException {
        HttpResponse response = null;
        List<ItemDTO<String>> listDevice = new ArrayList<>();

        try {
            StringBuilder url = new StringBuilder().append(gossanBEConnector.urlService()).append(URI_VID_SIGNER).append("/devices");

            response = HTTPUtils.client.send(METHOD.GET, gossanBEConnector.headerWithToken(), url.toString(), null, null);

            listDevice = HTTPUtils.client.readJsonResponse(response, mapper, new TypeReference<List<ItemDTO<String>>>() {
            });
        } catch (Exception e) {
            lOGGER.error(e.getMessage(), e);
        }

        return listDevice;
    }

    @Override
    public void vIDsignerBioSign(String deviceName, StreamDTO streamContrato, Long codCliente) throws BusinessException, RuleException {
        HttpResponse response = null;

        try {
            StringBuilder url = new StringBuilder().append(gossanBEConnector.urlService()).append(URI_VID_SIGNER).append("/signature/bio/")
                    .append(deviceName).append("/").append(codCliente);

            response = HTTPUtils.client.send(METHOD.POST, gossanBEConnector.headerWithToken(), url.toString(),
                    mapper.writeValueAsString(streamContrato), ContentType.APPLICATION_JSON);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        HTTPUtils.client.readResponseEmpty(response);
    }

    @Override
    public void vIDsignerBioSign(String deviceName, StreamDTO streamContrato, Long codCliente, Long codAbonado)
            throws BusinessException, RuleException {
        HttpResponse response = null;

        try {
            StringBuilder url = new StringBuilder().append(gossanBEConnector.urlService()).append(URI_VID_SIGNER).append("/signature/bio/")
                    .append(deviceName).append("/").append(codCliente).append("/").append(codAbonado);

            response = HTTPUtils.client.send(METHOD.POST, gossanBEConnector.headerWithToken(), url.toString(),
                    mapper.writeValueAsString(streamContrato), ContentType.APPLICATION_JSON);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        HTTPUtils.client.readResponseEmpty(response);
    }

    @Override
    public void vIDsignerEmailAndSmsSign(StreamDTO streamContrato, Long codCliente) throws BusinessException, RuleException {
        HttpResponse response = null;

        try {
            StringBuilder url = new StringBuilder().append(gossanBEConnector.urlService()).append(URI_VID_SIGNER).append("/signature/email-and-sms/")
                    .append(codCliente);

            response = HTTPUtils.client.send(METHOD.POST, gossanBEConnector.headerWithToken(), url.toString(),
                    mapper.writeValueAsString(streamContrato), ContentType.APPLICATION_JSON);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        HTTPUtils.client.readResponseEmpty(response);
    }

    @Override
    public void vIDsignerEmailAndSmsSign(StreamDTO streamContrato, Long codCliente, Long codAbonado) throws BusinessException, RuleException {
        HttpResponse response = null;

        try {
            StringBuilder url = new StringBuilder().append(gossanBEConnector.urlService()).append(URI_VID_SIGNER).append("/signature/email-and-sms/")
                    .append(codCliente).append("/").append(codAbonado);

            response = HTTPUtils.client.send(METHOD.POST, gossanBEConnector.headerWithToken(), url.toString(),
                    mapper.writeValueAsString(streamContrato), ContentType.APPLICATION_JSON);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        HTTPUtils.client.readResponseEmpty(response);
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public GossanBEConnector getGossanBEConnector() {
        return gossanBEConnector;
    }

    public void setGossanBEConnector(GossanBEConnector gossanBEConnector) {
        this.gossanBEConnector = gossanBEConnector;
    }
}
