package es.gossan.gosbilling.integracion.masmovil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import es.gossan.core.utils.HTTPUtils;
import es.gossan.core.utils.HTTPUtils.METHOD;
import es.gossan.gosbilling.clientes.cc.bean.TipoIdentificacionEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.services.dto.telefonia.movil.ClienteTelfoniaDTO;
import es.gossan.services.dto.telefonia.movil.CodDescDTO;
import es.gossan.services.dto.telefonia.movil.LineaTelefonicaDTO;
import es.gossan.services.dto.telefonia.movil.TarifaTelefoniaDTO;
import es.gossan.services.dto.telefonia.movil.mm.MasMovilConstantes;

public class MasMovilBusiness implements IMasMovilBusiness {

    private static final long serialVersionUID = 1907354252855956905L;

    private static final Logger logger = Logger.getLogger(MasMovilBusiness.class);

    private IParamGSBusiness paramGSBusiness;
    private String urlService = "";
    private String apiToken = "";
    private ObjectMapper omapper = null;

    public MasMovilBusiness() {
        omapper = new ObjectMapper();
        omapper.setSerializationInclusion(Include.NON_NULL);
    }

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

    public Map<String, String> headers() {
        Map<String, String> header = new HashMap<>();
        header.put("Accept", ContentType.APPLICATION_JSON.toString());
        header.put("Content-Type", ContentType.APPLICATION_JSON.toString());
        header.put(Constantes.Header.TOKEN_ID, apiToken);
        return header;
    }

    @Override
    public void createCustomer(ClienteCCDTO cliente) throws BusinessException, RuleException {

        try {
            ClienteTelfoniaDTO entity = new ClienteTelfoniaDTO();
            if (cliente.getTipoIdentificador() != null && cliente.getTipoIdentificador().getId() != null) {
                switch (TipoIdentificacionEnum.inverse(cliente.getTipoIdentificador().getId())) {
                    case CIF:
                        entity.setDocumentType(MasMovilConstantes.TipoDocumentoFiscal.CIF.getValue());
                        break;
                    case DNI:
                    case DNI_SIN_VALIDAR:
                        entity.setDocumentType(MasMovilConstantes.TipoDocumentoFiscal.DNI.getValue());
                        break;
                    case NIE:
                        entity.setDocumentType(MasMovilConstantes.TipoDocumentoFiscal.NIE.getValue());
                        break;
                    case NIF:
                        entity.setDocumentType(MasMovilConstantes.TipoDocumentoFiscal.NIF.getValue());
                        break;
                    case PASAPORTE:
                        entity.setDocumentType(MasMovilConstantes.TipoDocumentoFiscal.PAS.getValue());
                        break;
                    default:
                        entity.setDocumentType(MasMovilConstantes.TipoDocumentoFiscal.DNI.getValue());
                }
            } else {
                entity.setDocumentType(MasMovilConstantes.TipoDocumentoFiscal.DNI.getValue());
            }
            entity.setFiscalId(cliente.getTxtIndfiscal());
            entity.setName(cliente.getName());

            entity.setEmailAddress(cliente.getTxtEmail());
            entity.setContactPhone(cliente.getTxtNumtelf1());
            entity.setContactMobile(cliente.getTxtDesctelf2());
            entity.setContactFax(cliente.getTxtNumfax());
            entity.setContactName(cliente.getName());

            if (cliente.getDireccion() != null) {
                if (!StringUtils.isBlank(cliente.getDireccion().getLocalidad().getPaisGEDTO().getCodIso())) {
                    entity.setAddressCountry(cliente.getDireccion().getLocalidad().getPaisGEDTO().getCodIso());
                }
                entity.setAddressCity(cliente.getDireccion().getLocalidad().getName());
                entity.setAddressPostalCode(cliente.getDireccion().getCodPostal());
                entity.setAddressStreet(DireccionCCConverter.generarCalle(cliente.getDireccion()));
            }

            HttpResponse response = null;
            try {
                response = HTTPUtils.client.send(METHOD.POST, headers(), urlService + "/telefonia/mm/customer/", omapper.writeValueAsString(entity),
                        ContentType.APPLICATION_JSON);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
            HTTPUtils.client.readResponseEmpty(response);
        } catch (IllegalStateException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

    }

    @Override
    public void updateCustomer(String refCliente, ClienteCCDTO cliente) throws BusinessException, RuleException {

        try {
            ClienteTelfoniaDTO entity = new ClienteTelfoniaDTO();

            entity.setReferencia(refCliente);
            if (cliente.getTipoIdentificador() != null && cliente.getTipoIdentificador().getId() != null) {
                switch (TipoIdentificacionEnum.inverse(cliente.getTipoIdentificador().getId())) {
                    case CIF:
                        entity.setDocumentType(MasMovilConstantes.TipoDocumentoFiscal.CIF.getValue());
                        break;
                    case DNI:
                    case DNI_SIN_VALIDAR:
                        entity.setDocumentType(MasMovilConstantes.TipoDocumentoFiscal.DNI.getValue());
                        break;
                    case NIE:
                        entity.setDocumentType(MasMovilConstantes.TipoDocumentoFiscal.NIE.getValue());
                        break;
                    case NIF:
                        entity.setDocumentType(MasMovilConstantes.TipoDocumentoFiscal.NIF.getValue());
                        break;
                    case PASAPORTE:
                        entity.setDocumentType(MasMovilConstantes.TipoDocumentoFiscal.PAS.getValue());
                        break;
                    default:
                        entity.setDocumentType(MasMovilConstantes.TipoDocumentoFiscal.DNI.getValue());
                }
            } else {
                entity.setDocumentType(MasMovilConstantes.TipoDocumentoFiscal.DNI.getValue());
            }
            entity.setFiscalId(cliente.getTxtIndfiscal());
            entity.setName(cliente.getName());

            entity.setEmailAddress(cliente.getTxtEmail());
            entity.setContactPhone(cliente.getTxtNumtelf1());
            entity.setContactMobile(cliente.getTxtDesctelf2());
            entity.setContactFax(cliente.getTxtNumfax());
            entity.setContactName(cliente.getName());

            if (cliente.getDireccion() != null) {
                if (!StringUtils.isBlank(cliente.getDireccion().getLocalidad().getPaisGEDTO().getCodIso())) {
                    entity.setAddressCountry(cliente.getDireccion().getLocalidad().getPaisGEDTO().getCodIso());
                }
                entity.setAddressCity(cliente.getDireccion().getLocalidad().getName());
                entity.setAddressPostalCode(cliente.getDireccion().getCodPostal());
                entity.setAddressStreet(DireccionCCConverter.generarCalle(cliente.getDireccion()));
            }

            HttpResponse response = null;
            try {
                response = HTTPUtils.client.send(METHOD.PUT, headers(), urlService + "/telefonia/mm/customer/", omapper.writeValueAsString(entity),
                        ContentType.APPLICATION_JSON);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
            HTTPUtils.client.readResponseEmpty(response);
        } catch (IllegalStateException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

    }

    @Override
    public List<ClienteTelfoniaDTO> findCustomer(ClienteCCDTO cliente) throws BusinessException, RuleException {

        try {
            HttpResponse response = null;
            try {
                ClienteTelfoniaDTO dto = new ClienteTelfoniaDTO();
                dto.setFiscalId(cliente.getTxtIndfiscal());
                response = HTTPUtils.client.send(METHOD.POST, headers(), urlService + "/telefonia/mm/customer/search",
                        omapper.writeValueAsString(dto), ContentType.APPLICATION_JSON);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
            return HTTPUtils.client.readJsonResponse(response, omapper, new TypeReference<List<ClienteTelfoniaDTO>>() {
            });
        } catch (IllegalStateException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    public List<LineaTelefonicaDTO> findLine(LineaTelefonicaDTO dto) throws BusinessException, RuleException {

        try {
            HttpResponse response = null;
            try {
                response = HTTPUtils.client.send(METHOD.POST, headers(), urlService + "/telefonia/mm/lineas/movil/search",
                        omapper.writeValueAsString(dto), ContentType.APPLICATION_JSON);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }

            return HTTPUtils.client.readJsonResponse(response, omapper, new TypeReference<List<LineaTelefonicaDTO>>() {
            });
        } catch (IllegalStateException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        // return Arrays.asList(new LineaTelefonicaDTO("", "654252177"));
    }

    @Override
    public void deleteCustomer(String refCliente) throws BusinessException, RuleException {
        try {
            HttpResponse response = null;
            try {
                response = HTTPUtils.client.send(METHOD.DELETE, headers(), urlService + "/telefonia/mm/customer/" + refCliente, StringUtils.EMPTY,
                        ContentType.APPLICATION_JSON);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
            HTTPUtils.client.readResponseEmpty(response);
        } catch (IllegalStateException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    public List<TarifaTelefoniaDTO> productos(String refCliente, boolean portabilidad) throws RuleException, BusinessException {

        try {
            HttpResponse response = null;
            try {
                response = HTTPUtils.client.send(METHOD.GET, headers(),
                        urlService + "/telefonia/mm/lineas/movil/productos/" + refCliente + (portabilidad ? "/protabilidad" : ""), StringUtils.EMPTY,
                        ContentType.APPLICATION_JSON);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
            return HTTPUtils.client.readJsonResponse(response, omapper, new TypeReference<List<TarifaTelefoniaDTO>>() {
            });
        } catch (IllegalStateException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    public List<LineaTelefonicaDTO> lineas(String refCliente) throws RuleException, BusinessException {

        try {
            HttpResponse response = null;
            try {
                response = HTTPUtils.client.send(METHOD.GET, headers(), urlService + "/telefonia/mm/lineas/movil/" + refCliente, StringUtils.EMPTY,
                        ContentType.APPLICATION_JSON);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
            return HTTPUtils.client.readJsonResponse(response, omapper, new TypeReference<List<LineaTelefonicaDTO>>() {
            });
        } catch (IllegalStateException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    public void createNewLine(LineaTelefonicaDTO linea) throws RuleException, BusinessException {

        try {
            HttpResponse response = null;
            try {
                response = HTTPUtils.client.send(METHOD.POST, headers(), urlService + "/telefonia/mm/lineas/movil/new-line",
                        omapper.writeValueAsString(linea), ContentType.APPLICATION_JSON);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
            HTTPUtils.client.readResponseEmpty(response);
        } catch (IllegalStateException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    public void updateLine(LineaTelefonicaDTO linea) throws RuleException, BusinessException {

        try {
            HttpResponse response = null;
            try {
                response = HTTPUtils.client.send(METHOD.PUT, headers(), urlService + "/telefonia/mm/lineas/movil/line",
                        omapper.writeValueAsString(linea), ContentType.APPLICATION_JSON);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
            HTTPUtils.client.readResponseEmpty(response);
        } catch (IllegalStateException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    public String createPortLine(LineaTelefonicaDTO linea) throws RuleException, BusinessException {

        try {
            HttpResponse response = null;
            try {
                response = HTTPUtils.client.send(METHOD.POST, headers(), urlService + "/telefonia/mm/lineas/movil/port-line",
                        omapper.writeValueAsString(linea), ContentType.APPLICATION_JSON);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
            return HTTPUtils.client.readJsonResponse(response, omapper, new TypeReference<String>() {
            });
        } catch (IllegalStateException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    public List<CodDescDTO> listadoOperadores(String refClientes) throws RuleException, BusinessException {
        try {
            HttpResponse response = null;
            try {
                response = HTTPUtils.client.send(METHOD.GET, headers(), urlService + "/telefonia/mm/lineas/movil/port-operadores/" + refClientes,
                        StringUtils.EMPTY, ContentType.APPLICATION_JSON);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
            return HTTPUtils.client.readJsonResponse(response, omapper, new TypeReference<List<CodDescDTO>>() {
            });
        } catch (IllegalStateException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

        // return Arrays.asList(new CodDescDTO("1", "ORANGE"), new CodDescDTO("2", "MOVISTAR"), new CodDescDTO("3", "VODAFONE"));
    }

    @Override
    public List<LineaTelefonicaDTO> consultaPortabilidades(LineaTelefonicaDTO dto) throws RuleException, BusinessException {

        try {
            HttpResponse response = null;
            try {
                response = HTTPUtils.client.send(METHOD.POST, headers(), urlService + "/telefonia/mm/lineas/movil/consulta-portabilidades",
                        omapper.writeValueAsString(dto), ContentType.APPLICATION_JSON);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
            return HTTPUtils.client.readJsonResponse(response, omapper, new TypeReference<List<LineaTelefonicaDTO>>() {
            });
        } catch (IllegalStateException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    public LineaTelefonicaDTO consultaDetallePortabilidades(String contrato) throws RuleException, BusinessException {

        if (!StringUtils.isBlank(contrato)) {
            try {
                HttpResponse response = null;
                try {
                    response = HTTPUtils.client.send(METHOD.GET, headers(), urlService + "/telefonia/mm/lineas/movil/port/detail/" + contrato,
                            StringUtils.EMPTY, ContentType.APPLICATION_JSON);
                } catch (Exception ex) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
                }
                return HTTPUtils.client.readJsonResponse(response, omapper, new TypeReference<LineaTelefonicaDTO>() {
                });
            } catch (IllegalStateException ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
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
