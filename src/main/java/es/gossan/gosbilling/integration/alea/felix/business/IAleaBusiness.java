package es.gossan.gosbilling.integration.alea.felix.business;

import java.io.Serializable;
import java.util.List;

import es.gossan.alea.felix.rest.dto.CPEStatusDTO;
import es.gossan.alea.felix.rest.dto.CustomerDTO;
import es.gossan.alea.felix.rest.dto.CustomerNewDTO;
import es.gossan.alea.felix.rest.dto.CustomerTechnicalInfoReportDTO;
import es.gossan.alea.felix.rest.dto.DialContextDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageGroupDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageGroupUPDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageTemplateDTO;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.WrapperDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.provision.pr.dto.FelixPRDTO;

public interface IAleaBusiness extends Serializable {

    void configure(ClienteCCDTO cliente) throws RuleException, BusinessException;

    FelixPRDTO connectionInfo();

    String connectionID();

    /**
     * Si existe devuelve su id, en caso contrario devuelve null
     * 
     * @param cliente
     * @return
     */
    String existeCliente(ClienteCCDTO cliente) throws BusinessException;

    CustomerDTO obtenerCliente(String idgossan) throws BusinessException;

    CustomerDTO obtenerClienteIDFelix(String id) throws BusinessException;

    void crearClienteFelix(CustomerNewDTO dto) throws BusinessException, RuleException;

    CustomerDTO actualizarCliente(ClienteCCDTO cliente) throws BusinessException, RuleException;

    void eliminarCliente(ClienteCCDTO cliente) throws BusinessException;

    ProductPackageGroupDTO obtenerPaquete(String id) throws BusinessException;

    boolean asociarCliente(CustomerDTO dto, String idgossan) throws BusinessException;

    List<DialContextDTO> obtenerDialConext() throws BusinessException;

    List<WrapperDTO<String, String>> obtenerMailBoxLanguage();

    List<ProductPackageTemplateDTO> obtenerProductPackageTemplate() throws BusinessException;

    void actualizarProductPackages(ProductPackageGroupDTO paquete, ProductPackageGroupUPDTO paqueteUP) throws BusinessException, RuleException;

    void addProductPackages(String idFelix, ProductPackageGroupUPDTO paqueteUP) throws BusinessException, RuleException;

    void activarCliente(ClienteCCDTO cliente) throws BusinessException;

    void desactivarCliente(ClienteCCDTO cliente) throws BusinessException;

    void eliminarPaquete(ClienteCCDTO cliente, ProductPackageGroupDTO productPacakge) throws BusinessException;

    void desactivarONT(ClienteCCDTO cliente, ProductPackageGroupDTO productPacakge) throws BusinessException;

    void activarONT(ClienteCCDTO cliente, ProductPackageGroupDTO productPacakge) throws BusinessException;

    CPEStatusDTO cpeStatus(String serialNumber) throws BusinessException;

    CustomerTechnicalInfoReportDTO customerTechnicalInfoReport(String serialNumber) throws BusinessException;
}
