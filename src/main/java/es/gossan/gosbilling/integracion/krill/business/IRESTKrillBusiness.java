package es.gossan.gosbilling.integracion.krill.business;

import java.util.List;

import org.springframework.web.bind.annotation.PathVariable;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.dto.ErrorDTO;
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

public interface IRESTKrillBusiness {
    // @RequestMapping(value = "/customer", method = RequestMethod.POST)
    // @ResponseStatus(HttpStatus.OK)
    ErrorDTO createCustomer(CustomerDTO dto);

    // @RequestMapping(value = "/customer/{idExterno}", method = RequestMethod.GET)
    // @ResponseStatus(HttpStatus.OK)
    KrillCustomerDTO readCustomer(String idExterno) throws BusinessException;

    // @RequestMapping(value = "/customer/{idExterno}/full", method = RequestMethod.GET)
    // @ResponseStatus(HttpStatus.OK)
    KrillCustomerDTO readCustomerFull(String idExterno) throws BusinessException;

    // @RequestMapping(value = "/customer", method = RequestMethod.PUT)
    // @ResponseStatus(HttpStatus.OK)
    ErrorDTO updateCustomer(CustomerDTO dto) throws BusinessException;

    // @RequestMapping(value = "/customer/{idCustomer}", method = RequestMethod.DELETE)
    // @ResponseStatus(HttpStatus.OK)
    ErrorDTO deleteCustomer(String idCustomer) throws BusinessException;

    // @RequestMapping(value = "/cpe", method = RequestMethod.POST)
    // @ResponseStatus(HttpStatus.OK)
    ErrorDTO createCPE(KrillCPEDTO dto) throws BusinessException;

    // @RequestMapping(value = "/cpe/{idCPE}", method = RequestMethod.GET)
    // @ResponseStatus(HttpStatus.OK)
    KrillCPEDTO readCPE(@PathVariable String idCPE) throws BusinessException;

    // @RequestMapping(value = "/cpe/mac/{referencia}", method = RequestMethod.GET)
    // @ResponseStatus(HttpStatus.OK)
    KrillCPEDTO readCPERef(String referencia) throws BusinessException;

    // @RequestMapping(value = "/cpe", method = RequestMethod.PUT)
    // @ResponseStatus(HttpStatus.OK)
    ErrorDTO updateCPE(KrillCPEDTO dto) throws BusinessException;

    // @RequestMapping(value = "/cpe/{idCPE}", method = RequestMethod.DELETE)
    // @ResponseStatus(HttpStatus.OK)
    ErrorDTO deleteCPE(String idCPE) throws BusinessException;

    // @RequestMapping(value = "/cpe_models", method = RequestMethod.GET)
    List<CPEModelDTO> readCPEModels() throws BusinessException;

    // @RequestMapping(value = "/cpe_profile", method = RequestMethod.GET)
    List<CPEProfileDTO> readCPEProfile(String tech) throws BusinessException;

    // @RequestMapping(value = "/contexts", method = RequestMethod.GET)
    List<ContextDTO> readContexts() throws BusinessException;

    // @RequestMapping(value = "/bpxs", method = RequestMethod.GET)
    List<PBXDTO> readPBXs() throws BusinessException;

    // @RequestMapping(value = "/bpxs", method = RequestMethod.GET)
    List<TVProfileDTO> readTVProfiles() throws BusinessException;

    // @RequestMapping(value = "/bpxs", method = RequestMethod.GET)
    List<LineaProfileDTO> readLineaProfiles() throws BusinessException;

    // @RequestMapping(value = "/bpxs", method = RequestMethod.GET)
    List<AddressProfileDTO> readAddressProfile() throws BusinessException;
}
