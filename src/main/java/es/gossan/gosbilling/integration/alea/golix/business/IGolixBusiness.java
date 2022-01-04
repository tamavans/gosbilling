package es.gossan.gosbilling.integration.alea.golix.business;

import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.provision.pr.bean.GolixStatusEnum;
import es.gossan.it.golix.client.model.CadenaId;
import es.gossan.it.golix.client.model.Cliente;
import es.gossan.it.golix.client.model.ClienteDTO;
import es.gossan.it.golix.client.model.ConfigurationVoIpDTO;
import es.gossan.it.golix.client.model.DeviceConfiguration;
import es.gossan.it.golix.client.model.DialContextDTO;
import es.gossan.it.golix.client.model.OptareDiagnosticDTO;
import es.gossan.it.golix.client.model.OptareParam;
import es.gossan.it.golix.client.model.ProductPackageTemplateDTO;

public interface IGolixBusiness {

    List<String> templates() throws BusinessException;

    List<String> sugiereProvincia(String provincia) throws BusinessException;

    List<String> sugierePoblacion(String provincia, String poblacion) throws BusinessException;

    List<String> sugiereTipoVia(String provincia, String poblacion) throws BusinessException;

    List<String> sugiereCalleFull(String provincia, String poblacion, String tipoVia, String calle) throws BusinessException;

    List<String> sugiereNumeros(String provincia, String poblacion, String tipoVia, String calle) throws BusinessException;

    List<CadenaId> sugiereUnidad(String provincia, String poblacion, String tipoVia, String calle, String numero) throws BusinessException;

    Cliente confirmarReserva(DeviceConfiguration deviceConfiguration) throws BusinessException, RuleException;

    List<Cliente> buscarCliente(ClienteDTO cliente) throws BusinessException;

    void cancelarReserva(Integer clienteId) throws BusinessException, RuleException;

    String generarIdExterno(AbonadosCCDTO abonado);

    void origitalTemplate(Cliente cliente) throws BusinessException;

    Cliente obtenerCliente(Integer id) throws BusinessException;

    List<ProductPackageTemplateDTO> felixProductPackageTemplate() throws BusinessException;

    GolixStatusEnum provisionStatus(String idExterno) throws BusinessException;

    List<OptareParam> tiposTest(String idHogar) throws BusinessException;

    OptareDiagnosticDTO test(String tipo, Integer idCliente) throws BusinessException;

    Cliente buscarCliente(String idExterno) throws BusinessException;

    List<DialContextDTO> felixDialConext() throws BusinessException;

    ConfigurationVoIpDTO configurationVoIp() throws BusinessException;

    String originalTemplate(Cliente cliente) throws BusinessException;

    DeviceConfiguration deviceConfiguration(String idExterno) throws BusinessException;

}