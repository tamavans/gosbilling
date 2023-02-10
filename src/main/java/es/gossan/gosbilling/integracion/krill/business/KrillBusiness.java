package es.gossan.gosbilling.integracion.krill.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.dto.ErrorDTO;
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

public class KrillBusiness implements IKrillBusiness {

    private static final Logger logger = Logger.getLogger(KrillBusiness.class);
    private IParamGSBusiness paramGSBusiness;
    private IKrillBusiness service;

    public void init() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.KRILL_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                service = new KrillWSBusiness(paramGSBusiness);
            } else {
                service = new KrillRESTBusiness(paramGSBusiness);
            }

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public ErrorDTO createCustomer(CustomerDTO dto) {
        return service.createCustomer(dto);
    }

    @Override
    public KrillCustomerDTO readCustomer(String idExterno) throws BusinessException {
        return service.readCustomer(idExterno);
    }

    @Override
    public KrillCustomerDTO readCustomerFull(String idExterno) throws BusinessException {
        return service.readCustomerFull(idExterno);
    }

    @Override
    public ErrorDTO updateCustomer(CustomerDTO dto) throws BusinessException {
        return service.updateCustomer(dto);
    }

    @Override
    public ErrorDTO deleteCustomer(String idCustomer) throws BusinessException {
        return service.deleteCustomer(idCustomer);
    }

    @Override
    public ErrorDTO createCPE(KrillCPEDTO dto) throws BusinessException {
        return service.createCPE(dto);
    }

    @Override
    public KrillCPEDTO readCPE(String idCPE) throws BusinessException {
        return service.readCPE(idCPE);
    }

    @Override
    public KrillCPEDTO readCPERef(String referencia) throws BusinessException {
        return service.readCPERef(referencia);
    }

    @Override
    public ErrorDTO updateCPE(KrillCPEDTO dto) throws BusinessException {
        return service.updateCPE(dto);
    }

    @Override
    public ErrorDTO deleteCPE(String idCPE) throws BusinessException {
        return service.deleteCPE(idCPE);
    }

    @Override
    public List<CPEModelDTO> readCPEModels() throws BusinessException {
        return service.readCPEModels();
    }

    @Override
    public List<CPEProfileDTO> readCPEProfile(String tech) throws BusinessException {
        return service.readCPEProfile(tech);
    }

    @Override
    public List<ContextDTO> readContexts() throws BusinessException {
        return service.readContexts();
    }

    @Override
    public List<PBXDTO> readPBXs() throws BusinessException {
        return service.readPBXs();
    }

    @Override
    public List<TVProfileDTO> readTVProfiles() throws BusinessException {
        return service.readTVProfiles();
    }

    @Override
    public List<LineaProfileDTO> readLineaProfiles() throws BusinessException {
        return service.readLineaProfiles();
    }

    @Override
    public List<AddressProfileDTO> readAddressProfile() throws BusinessException {
        return service.readAddressProfile();
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public IKrillBusiness getService() {
        return service;
    }

    public void setService(IKrillBusiness service) {
        this.service = service;
    }

}
