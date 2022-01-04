package es.gossan.gosbilling.integration.alea.golix.business;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.integration.alea.golix.connector.GolixConnector;
import es.gossan.gosbilling.provision.pr.bean.GolixStatusEnum;
import es.gossan.it.golix.client.ApiException;
import es.gossan.it.golix.client.api.ControlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi;
import es.gossan.it.golix.client.api.ControllerRestClienteApi;
import es.gossan.it.golix.client.api.ControllerRestFelixApi;
import es.gossan.it.golix.client.api.ControllerRestOrquestadorApi;
import es.gossan.it.golix.client.model.CadenaId;
import es.gossan.it.golix.client.model.Cliente;
import es.gossan.it.golix.client.model.ClienteDTO;
import es.gossan.it.golix.client.model.ConfigurationVoIpDTO;
import es.gossan.it.golix.client.model.CustomerDTO;
import es.gossan.it.golix.client.model.DeviceConfiguration;
import es.gossan.it.golix.client.model.DialContextDTO;
import es.gossan.it.golix.client.model.OptareDiagnosticDTO;
import es.gossan.it.golix.client.model.OptareParam;
import es.gossan.it.golix.client.model.ProductPackageDTO;
import es.gossan.it.golix.client.model.ProductPackageGroupDTO;
import es.gossan.it.golix.client.model.ProductPackageTemplateDTO;

public class GolixRestImpl implements Serializable, IGolixBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -2149444470616155093L;

    private static final String TOKEN_ID_SEPARATOR = "#";

    private GolixConnector golixConnector;
    private ControllerRestOrquestadorApi controllerRestOrquestadorApi;
    private ControlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi;
    private ControllerRestClienteApi controllerRestClienteApi;
    private ControllerRestFelixApi controllerRestFelixApi;

    public void init() {
        if (golixConnector != null) {
            controllerRestOrquestadorApi.getApiClient().setApiKey(golixConnector.getToken());
            controllerRestOrquestadorApi.getApiClient().setBasePath(golixConnector.getUrl());
            controllerRestOrquestadorApi.getApiClient().setVerifyingSsl(false);

            controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi.getApiClient().setApiKey(golixConnector.getToken());
            controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi.getApiClient().setBasePath(golixConnector.getUrl());
            controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi.getApiClient().setVerifyingSsl(false);

            controllerRestClienteApi.getApiClient().setApiKey(golixConnector.getToken());
            controllerRestClienteApi.getApiClient().setBasePath(golixConnector.getUrl());
            controllerRestClienteApi.getApiClient().setVerifyingSsl(false);

            controllerRestFelixApi.getApiClient().setApiKey(golixConnector.getToken());
            controllerRestFelixApi.getApiClient().setBasePath(golixConnector.getUrl());
            controllerRestFelixApi.getApiClient().setVerifyingSsl(false);
        }
    }

    @Override
    public String generarIdExterno(AbonadosCCDTO abonado) {
        if (golixConnector != null) {
            if (StringUtils.isBlank(golixConnector.getPerfil())) {
                return abonado.getId().toString();
            } else {
                return new StringBuilder(golixConnector.getPerfil()).append(TOKEN_ID_SEPARATOR).append(abonado.getId()).toString();
            }
        }

        return StringUtils.EMPTY;
    }

    @Override
    public List<String> templates() throws BusinessException {
        try {
            if (golixConnector != null) {
                return controllerRestOrquestadorApi.templatesUsingGET1();
            }

            return Collections.emptyList();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<String> sugiereProvincia(String provincia) throws BusinessException {
        try {
            if (golixConnector != null) {
                return controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi.sugiereProvinciaUsingGET(provincia);
            }

            return Collections.emptyList();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<String> sugierePoblacion(String provincia, String poblacion) throws BusinessException {
        try {
            if (golixConnector != null) {
                return controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi.sugierePoblacionUsingGET(provincia,
                        poblacion);
            }

            return Collections.emptyList();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<String> sugiereTipoVia(String provincia, String poblacion) throws BusinessException {
        try {
            if (golixConnector != null) {
                return controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi.sugiereTipoviaUsingGET(provincia,
                        poblacion);
            }

            return Collections.emptyList();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<String> sugiereCalleFull(String provincia, String poblacion, String tipoVia, String calle) throws BusinessException {
        try {
            if (golixConnector != null) {
                return controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi.sugiereCalleFullUsingGET(provincia,
                        poblacion, tipoVia, calle);
            }

            return Collections.emptyList();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<String> sugiereNumeros(String provincia, String poblacion, String tipoVia, String calle) throws BusinessException {
        try {
            if (golixConnector != null) {
                return controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi.sugiereNumerosUsingGET(provincia,
                        poblacion, tipoVia, calle);
            }

            return Collections.emptyList();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<CadenaId> sugiereUnidad(String provincia, String poblacion, String tipoVia, String calle, String numero) throws BusinessException {
        try {
            if (golixConnector != null) {
                return controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi.sugiereUnidadUsingGET(provincia,
                        poblacion, tipoVia, calle, numero);
            }

            return Collections.emptyList();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public Cliente confirmarReserva(DeviceConfiguration deviceConfiguration) throws BusinessException, RuleException {
        try {
            if (golixConnector != null) {
                return controllerRestOrquestadorApi.altaReservaUsingPOST(deviceConfiguration);
            }

            return null;
        } catch (ApiException e) {
            throw new RuleException(e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public void cancelarReserva(Integer clienteId) throws BusinessException, RuleException {
        try {
            if (golixConnector != null) {
                controllerRestOrquestadorApi.cancelarReservaUsingPOST(clienteId.toString());
            }
        } catch (ApiException e) {
            throw new RuleException(e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<Cliente> buscarCliente(ClienteDTO cliente) throws BusinessException {
        try {
            if (golixConnector != null) {
                return controllerRestClienteApi.buscarClientesUsingPOST(cliente);
            }

            return Collections.emptyList();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public void origitalTemplate(Cliente cliente) throws BusinessException {
        try {
            if (golixConnector != null) {
                controllerRestOrquestadorApi.originalTemplateUsingPOST(cliente, cliente.getOpTemplate());
            }
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public Cliente obtenerCliente(Integer id) throws BusinessException {
        try {
            return controllerRestClienteApi.obtenerClienteUsingGET(id);
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<ProductPackageTemplateDTO> felixProductPackageTemplate() throws BusinessException {
        try {
            return controllerRestFelixApi.obtenerProductPackageTemplateUsingGET();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<DialContextDTO> felixDialConext() throws BusinessException {
        try {
            return controllerRestFelixApi.obtenerDialConextUsingGET();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public ConfigurationVoIpDTO configurationVoIp() throws BusinessException {
        try {
            return controllerRestFelixApi.obtenerConfigurationVoIpUsingGET();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public GolixStatusEnum provisionStatus(String idExterno) throws BusinessException {
        ClienteDTO clienteDto = new ClienteDTO();
        clienteDto.setIdExterno(idExterno);

        List<Cliente> listClientes = buscarCliente(clienteDto);

        if (listClientes != null && !listClientes.isEmpty() && listClientes.size() == 1) {

            if (listClientes.get(0).getStatusOptare().equals("0") && listClientes.get(0).getStatusAlea().equals("0")) {
                return GolixStatusEnum.RESERVATION_EMPTY;
            } else if (listClientes.get(0).getStatusOptare().equals("0") && listClientes.get(0).getStatusAlea().equals("1")) {
                return GolixStatusEnum.RGW_OK;
            } else if (listClientes.get(0).getStatusOptare().equals("1")) {
                return GolixStatusEnum.RESERVATION_OK;
            } else if (listClientes.get(0).getStatusOptare().equals("2") && listClientes.get(0).getStatusAlea().equals("1")) {
                return GolixStatusEnum.CONFIRMED_OK;
            } else if (listClientes.get(0).getStatusOptare().equals("2") && !listClientes.get(0).getStatusAlea().equals("1")) {
                return GolixStatusEnum.ERROR;
            }
        }

        return null;
    }

    @Override
    public List<OptareParam> tiposTest(String idHogar) throws BusinessException {
        try {
            if (golixConnector != null) {
                return controllerRestOrquestadorApi.tiposTestUsingGET(idHogar);
            }

            return Collections.emptyList();
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public OptareDiagnosticDTO test(String tipo, Integer idCliente) throws BusinessException {
        try {
            if (golixConnector != null) {
                return controllerRestOrquestadorApi.testUsingGET(tipo, idCliente.toString());
            }

            return null;
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public Cliente buscarCliente(String idExterno) throws BusinessException {
        try {
            ClienteDTO cliente = new ClienteDTO();

            cliente.idExterno(idExterno);

            List<Cliente> listCliente = buscarCliente(cliente);

            if (listCliente == null || listCliente.isEmpty()) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se ha encontrado el cliente en Golix");
            }

            if (listCliente.size() > 1) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                        "Se ha econtrado más de un cliente en Golix para el mismo identificador");
            }

            return listCliente.get(0);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public String originalTemplate(Cliente cliente) throws BusinessException {
        try {
            if (golixConnector != null) {
                return controllerRestOrquestadorApi.originalTemplateUsingPOST(cliente, cliente.getOpTemplate());
            }

            return StringUtils.EMPTY;
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public DeviceConfiguration deviceConfiguration(String idExterno) throws BusinessException {
        try {
            if (golixConnector != null) {
                Cliente clienteGolix = buscarCliente(idExterno);

                CustomerDTO customer = controllerRestFelixApi.felixGetCustomerUsingGET(clienteGolix.getId());

                if (customer.getProductPackageGroups().isEmpty()) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            "No se ha encontrado ProductPackage en Felix para el cliente de golix " + clienteGolix.getId());
                }

                if (customer.getProductPackageGroups().size() > 1) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            "Se ha encontrado más de un ProductPackage en Felix para el cliente de golix " + clienteGolix.getId());
                }

                ProductPackageGroupDTO productPackageGroup = controllerRestFelixApi
                        .obtenerPaqueteUsingGET(StringUtils.substringAfterLast(customer.getProductPackageGroups().get(0), "/"));

                DeviceConfiguration deviceConfiguration = new DeviceConfiguration();
                deviceConfiguration.setCustom1(null); // No he podido identificar como ver el valor
                deviceConfiguration.setCustom2(null); // No he podido identificar como ver el valor
                deviceConfiguration.setCustom3(null); // No he podido identificar como ver el valor
                deviceConfiguration.setCatv(false);
                deviceConfiguration.setIptv(false);
                deviceConfiguration.setVoip(false);

                for (ProductPackageDTO productPackage : productPackageGroup.getProductPackages()) {
                    if (productPackage.getTechnology().equalsIgnoreCase("huawei_gpon")) {
                        deviceConfiguration.setTemplate(productPackage.getTemplate().getLabel());
                    } else if (productPackage.getTechnology().equalsIgnoreCase("tv")) {
                        deviceConfiguration.setCatv(true);
                    } else if (productPackage.getTechnology().equalsIgnoreCase("iptv")) {
                        deviceConfiguration.setIptv(true);
                    } else if (productPackage.getTechnology().equalsIgnoreCase("voip")) {
                        deviceConfiguration.setVoip(true);
                        deviceConfiguration.setLinesVoip(deviceConfiguration.getLinesVoip());
                    }
                }

                if (StringUtils.isBlank(deviceConfiguration.getTemplate())) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            "No se ha encontrado la plantilla en Felix para el cliente de golix " + clienteGolix.getId());
                }

                return deviceConfiguration;
            }

            return null;
        } catch (ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getResponseBody());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    public void setGolixConnector(GolixConnector golixConnector) {
        this.golixConnector = golixConnector;
    }

    public void setControllerRestOrquestadorApi(ControllerRestOrquestadorApi controllerRestOrquestadorApi) {
        this.controllerRestOrquestadorApi = controllerRestOrquestadorApi;
    }

    public void setControlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi(
            ControlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi) {
        this.controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi = controlerJsonUsarSiempreEnOrdenCorrectoProvinciaPoblacionTipoviaCalleNumerosUnidadApi;
    }

    public void setControllerRestClienteApi(ControllerRestClienteApi controllerRestClienteApi) {
        this.controllerRestClienteApi = controllerRestClienteApi;
    }

    public void setControllerRestFelixApi(ControllerRestFelixApi controllerRestFelixApi) {
        this.controllerRestFelixApi = controllerRestFelixApi;
    }
}
