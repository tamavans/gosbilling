package es.gossan.gosbilling.integracion.telefonia;

import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.entity.ContentType;
import org.apache.log4j.Logger;
import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jackson.map.annotate.JsonSerialize.Inclusion;
import org.codehaus.jackson.type.TypeReference;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.core.utils.HTTPUtils.METHOD;
import es.gossan.core.utils.RestUtils;
import es.gossan.core.utils.RestUtils.AUTH_HEADER;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.validate.ValidateCCCIBAN;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.bean.TipoIdentificacionEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.services.dto.telefonia.movil.BonoDTO;
import es.gossan.services.dto.telefonia.movil.CambioTarifaDTO;
import es.gossan.services.dto.telefonia.movil.ClienteTelfoniaDTO;
import es.gossan.services.dto.telefonia.movil.CodDescDTO;
import es.gossan.services.dto.telefonia.movil.ConsentimientoClienteAire;
import es.gossan.services.dto.telefonia.movil.DocumentoTelefoniaDTO;
import es.gossan.services.dto.telefonia.movil.ErrorDTO;
import es.gossan.services.dto.telefonia.movil.LineaTelefonicaDTO;
import es.gossan.services.dto.telefonia.movil.TarifaTelefoniaDTO;
import es.gossan.services.dto.telefonia.movil.TipoClienteAire;
import es.gossan.services.dto.telefonia.movil.TipoDocumentacionAire;

public class AireBusiness implements IAireBusiness {

    private static Logger logger = Logger.getLogger(AireBusiness.class);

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

    private Map<String, String> generaCabeceras() throws BusinessException {
        Map<String, String> header = new HashMap<>();

        header.put("Accept", ContentType.APPLICATION_JSON.toString());
        header.put("Content-Type", ContentType.APPLICATION_JSON.toString());
        header.put(HTTPUtils.AUTH_HEADER.tokenId.name(), this.apiToken);

        return header;
    }

    @Override
    public ErrorDTO createUser(ClienteCCDTO dto, Date birthdate, String documento, String nameDoc, String tipoCliente, String consentimiento)
            throws BusinessException {

        ErrorDTO err = null;
        try {
            ClienteTelfoniaDTO clienteTelef = null;

            try {
                clienteTelef = cliente2Telefonia(dto, Integer.parseInt(tipoCliente));
            } catch (Exception ex) {
                clienteTelef = cliente2Telefonia(dto, TipoClienteAire.RESIDENCIAL.getValue());
            }

            SimpleDateFormat sdf = new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT);
            clienteTelef.setBirthday(sdf.format(birthdate));
            clienteTelef.setDocumento(documento);
            clienteTelef.setNombreDocumento(nameDoc);
            try {
                clienteTelef.setMarketingConsent(Integer.parseInt(consentimiento));
            } catch (Exception ex) {

            }

            // String urlService = "";
            // param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOSSERVICES_API);
            // if (param != null && !StringUtils.isBlank(param.getValor())) {
            // urlService = param.getValor();
            // }
            // String apiToken = "";
            // param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOSSERVICES_TOKEN);
            // if (param != null && !StringUtils.isBlank(param.getValor())) {
            // apiToken = param.getValor();
            // }

            ObjectMapper mapper = new ObjectMapper();
            // mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.POST, AUTH_HEADER.tokenId, urlService + "/telefonia/aire/cliente/",
                    apiToken, mapper.writeValueAsString(clienteTelef), "application/json; charset=utf-8", "application/json; charset=utf-8",
                    ContentType.APPLICATION_JSON);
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
    public ErrorDTO modifyUser(ClienteCCDTO dto) throws BusinessException {
        ErrorDTO err = null;
        try {
            dto.setTxtIndfiscal(StringUtils.replace(StringUtils.replace(dto.getTxtIndfiscal(), "-", ""), " ", ""));
            ClienteTelfoniaDTO clienteTelef = null;
            ParamGSDTO param = paramGSBusiness
                    .obtenerParametro(FinalParamGSEnum.AIRE_CAT_CLIENTE + "_" + String.valueOf(dto.getCatCliente().getId()));
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                try {
                    clienteTelef = cliente2Telefonia(dto, Integer.parseInt(param.getValor()));
                } catch (Exception ex) {
                    clienteTelef = cliente2Telefonia(dto, TipoClienteAire.RESIDENCIAL.getValue());
                }
            } else {
                clienteTelef = cliente2Telefonia(dto, TipoClienteAire.RESIDENCIAL.getValue());
            }

            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);

            HttpResponse response = HTTPUtils.client.send(METHOD.PUT, this.generaCabeceras(),
                    urlService + "/telefonia/aire/cliente/" + URLEncoder.encode(dto.getTxtIndfiscal(), "UTF-8"),
                    mapper.writeValueAsString(clienteTelef), ContentType.APPLICATION_JSON);

            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                err = mapper.readValue(response.getEntity().getContent(), ErrorDTO.class);
                logger.debug(err.getMessage());
            } else {
                logger.error(HTTPUtils.client.readResponse(response));
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_GENERICO));
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return err;
    }

    @Override
    public ClienteCCDTO buscarCliente(ClienteCCDTO dto) throws BusinessException {
        ClienteCCDTO cliente = null;
        try {

            // String urlService = "";
            // ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOSSERVICES_API);
            // if (param != null && !StringUtils.isBlank(param.getValor())) {
            // urlService = param.getValor();
            // }
            // String apiToken = "";
            // param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOSSERVICES_TOKEN);
            // if (param != null && !StringUtils.isBlank(param.getValor())) {
            // apiToken = param.getValor();
            // }

            dto.setTxtIndfiscal(StringUtils.replace(StringUtils.replace(dto.getTxtIndfiscal(), "-", ""), " ", ""));

            ClienteTelfoniaDTO telefonia = null;
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/telefonia/aire/cliente/" + URLEncoder.encode(dto.getTxtIndfiscal(), "UTF-8"), apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                telefonia = mapper.readValue(response.toString().getBytes(), new TypeReference<ClienteTelfoniaDTO>() {
                });
                cliente = telefonia2Cliente(telefonia);
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return cliente;
    }

    public void canclearSolicitud(AbonadosCCDTO ab) throws BusinessException {
        try {

            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.DELETE, AUTH_HEADER.tokenId, urlService + "/telefonia/aire/linea/"
                    + StringUtils.trim(ab.getTxtTerminal()) + "/cliente/" + URLEncoder.encode(ab.getCliente().getTxtIndfiscal(), "UTF-8"), apiToken,
                    null);

            logger.debug(response);

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private ClienteTelfoniaDTO cliente2Telefonia(ClienteCCDTO dto, int tipoCliente) {
        ClienteTelfoniaDTO telefonia = new ClienteTelfoniaDTO();
        telefonia.setSubscriberType(TipoClienteAire.inverse(tipoCliente).getValue());
        telefonia.setMarketingConsent(ConsentimientoClienteAire.NINGUNO.getValue());

        switch (TipoIdentificacionEnum.inverse(dto.getTipoIdentificador().getId().intValue())) {
            case PASAPORTE:
                telefonia.setDocumentType(TipoDocumentacionAire.PASAPORTE.getValue());
                break;
            case CIF:
                telefonia.setDocumentType(TipoDocumentacionAire.CIF.getValue());
                break;
            case NIE:
                telefonia.setDocumentType(TipoDocumentacionAire.NIE.getValue());
                break;
            default:
                telefonia.setDocumentType(TipoDocumentacionAire.DNI.getValue());
        }

        telefonia.setFiscalId(StringUtils.replace(StringUtils.replace(dto.getTxtIndfiscal(), "-", ""), " ", ""));
        telefonia.setName(dto.getName());
        telefonia.setContactName(dto.getTxtNombre());
        telefonia.setContactFamilyName1(dto.getTxtApellido());
        telefonia.setContactFamilyName2(dto.getTxtLastApellido());
        telefonia.setBirthday(null);
        telefonia.setEmailAddress(dto.getTxtEmail());
        if (StringUtils.isBlank(dto.getTxtNumtelf1()))
            telefonia.setContactPhone("000000000");
        else
            telefonia.setContactPhone(dto.getTxtNumtelf1());
        telefonia.setAddressRegion("-");

        if (dto.getDireccion() == null && dto.getDirecciones() != null) {
            for (DireccionClienteCCDTO dc : dto.getDirecciones()) {
                dto.setDireccion(dc.getDireccion());
                if (dto.getDireccion().getTipoDireccion() != null && dto.getDireccion().getTipoDireccion().getId() != null
                        && TipoDireccionEnum.FACTURACION.getValor() == dto.getDireccion().getTipoDireccion().getId())
                    break;
            }
        }
        telefonia.setAddressProvince(dto.getDireccion().getLocalidad().getProvinciaGEDTO().getName());
        telefonia.setAddressCity(dto.getDireccion().getLocalidad().getName());
        telefonia.setAddressPostalCode(dto.getDireccion().getCodPostal());
        telefonia.setAddressStreet(dto.getDireccion().getTxtCalle());
        telefonia.setAddressNumber(DireccionCCConverter.generarNumero(dto.getDireccion()));

        if (ValidateCCCIBAN.instance.validarIBAN(dto.getTxtNumformatopago())) {
            telefonia.setIban(dto.getTxtNumformatopago());
        }

        return telefonia;
    }

    private ClienteCCDTO telefonia2Cliente(ClienteTelfoniaDTO dto) {
        ClienteCCDTO c = null;
        if (dto != null) {
            c = new ClienteCCDTO();
            c.setTxtIndfiscal(dto.getFiscalId());
        }
        return c;
    }

    @Override
    public List<CodDescDTO> obtenerTipoCliente() throws BusinessException {
        List<CodDescDTO> list = null;
        try {

            // String urlService = "";
            // ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOSSERVICES_API);
            // if (param != null && !StringUtils.isBlank(param.getValor())) {
            // urlService = param.getValor();
            // }
            // String apiToken = "";
            // param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOSSERVICES_TOKEN);
            // if (param != null && !StringUtils.isBlank(param.getValor())) {
            // apiToken = param.getValor();
            // }

            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/telefonia/aire/tipo-cliente/", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.toString().getBytes(), new TypeReference<List<CodDescDTO>>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return list;
    }

    @Override
    public List<CodDescDTO> obtenerConsentimientos() throws BusinessException {
        List<CodDescDTO> list = null;
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/telefonia/aire/consentimiento-cliente/", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.toString().getBytes(), new TypeReference<List<CodDescDTO>>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return list;
    }

    @Override
    public List<CodDescDTO> obtenerModalidadContrato() throws BusinessException {
        List<CodDescDTO> list = null;
        try {

            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/telefonia/aire/linea/modalidad/", apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.toString().getBytes(), new TypeReference<List<CodDescDTO>>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return list;
    }

    @Override
    public List<TarifaTelefoniaDTO> obtenerTarifas() throws BusinessException {
        List<TarifaTelefoniaDTO> list = null;
        try {

            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId, urlService + "/telefonia/aire/tarifas/",
                    apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.toString().getBytes(), new TypeReference<List<TarifaTelefoniaDTO>>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return list;
    }

    @Override
    public ErrorDTO altaLinea(LineaTelefonicaDTO linea) throws BusinessException {
        ErrorDTO er = null;
        try {
            linea.setNif(StringUtils.replace(StringUtils.replace(linea.getNif(), "-", ""), " ", ""));
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.POST, AUTH_HEADER.tokenId, urlService + "/telefonia/aire/linea/",
                    apiToken, mapper.writeValueAsString(linea));
            logger.debug(response);

            if (!StringUtils.isBlank(response)) {
                er = mapper.readValue(response.toString().getBytes(), new TypeReference<ErrorDTO>() {
                });
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return er;
    }

    public LineaTelefonicaDTO consultaLinea(AbonadosCCDTO dto) throws BusinessException {
        LineaTelefonicaDTO linea = null;
        try {
            dto.getCliente().setTxtIndfiscal(StringUtils.replace(StringUtils.replace(dto.getCliente().getTxtIndfiscal(), "-", ""), " ", ""));
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId, urlService + "/telefonia/aire/linea/"
                    + StringUtils.trim(dto.getTxtTerminal()) + "/cliente/" + URLEncoder.encode(dto.getCliente().getTxtIndfiscal(), "UTF-8"), apiToken,
                    null);
            logger.debug(response);
            if (!StringUtils.isBlank(response)) {
                linea = mapper.readValue(response.toString().getBytes(), new TypeReference<LineaTelefonicaDTO>() {
                });
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return linea;
    }

    @Override
    public List<BonoDTO> obtenerBonos(BonoDTO filtro) throws BusinessException {
        List<BonoDTO> list = null;
        try {

            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId,
                    urlService + "/telefonia/aire/bonos/" + URLEncoder.encode(StringUtils.trim(filtro.getTarifa()), "UTF-8") + "/"
                            + URLEncoder.encode(StringUtils.trim(filtro.getTipoBono()), "UTF-8"),
                    apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.toString().getBytes(), new TypeReference<List<BonoDTO>>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return list;
    }

    @Override
    public void actualizarLinea(LineaTelefonicaDTO linea) throws BusinessException {
        try {
            linea.setNif(StringUtils.replace(StringUtils.replace(linea.getNif(), "-", ""), " ", ""));
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.PUT, AUTH_HEADER.tokenId,
                    urlService + "/telefonia/aire/linea/" + URLEncoder.encode(linea.getTelefono(), "UTF-8"), apiToken,
                    mapper.writeValueAsString(linea));
            logger.debug(response);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<CodDescDTO> obtenerReservaTelefonos() throws BusinessException {
        List<CodDescDTO> list = null;
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId, urlService + "/telefonia/aire/linea/pool",
                    apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                list = mapper.readValue(response.toString().getBytes(), new TypeReference<List<CodDescDTO>>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return list;
    }

    @Override
    public ErrorDTO subirDocumento(DocumentoTelefoniaDTO dto) throws BusinessException {
        ErrorDTO err = null;
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            // @RequestMapping(value = "/documento/subir", method = RequestMethod.POST)
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.POST, AUTH_HEADER.tokenId,
                    urlService + "/telefonia/aire/linea/documento/subir", apiToken, mapper.writeValueAsString(dto));

            logger.info(response);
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
    public DocumentoTelefoniaDTO descargaDocumento(DocumentoTelefoniaDTO dto) throws BusinessException {
        DocumentoTelefoniaDTO file = null;
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            // @RequestMapping(value = "/documento/{codigo}/descarga/tipo_documento/{tipo}", method = RequestMethod.POST)
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.GET, AUTH_HEADER.tokenId, urlService
                    + "/telefonia/aire/linea/documento/" + dto.getCodigoSolicitud() + "/descarga/tipo_documento/" + dto.getTipoDocumento().name(),
                    apiToken, null);

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                file = mapper.readValue(response.toString().getBytes(), new TypeReference<DocumentoTelefoniaDTO>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return file;
    }

    @Override
    public ErrorDTO setTarifas(CambioTarifaDTO dto) throws BusinessException {
        ErrorDTO err = new ErrorDTO();

        try {

            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(Inclusion.NON_NULL);
            String response = RestUtils.instance.doRequest(RestUtils.HTTP_METHOD.POST, AUTH_HEADER.tokenId, urlService + "/telefonia/aire/tarifas/",
                    apiToken, mapper.writeValueAsString(dto));

            logger.info(response);
            if (!StringUtils.isBlank(response)) {
                err = mapper.readValue(response.toString().getBytes(), new TypeReference<ErrorDTO>() {
                });
            }

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return err;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
