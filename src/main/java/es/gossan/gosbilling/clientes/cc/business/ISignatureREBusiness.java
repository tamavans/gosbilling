package es.gossan.gosbilling.clientes.cc.business;

import java.io.Serializable;
import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.ItemDTO;
import es.gossan.core.dto.StreamDTO;
import es.gossan.gosbilling.integration.lleidaNet.dto.ConfigDTO;

public interface ISignatureREBusiness extends Serializable {

    List<ConfigDTO> lleidaNetGetConfigList() throws BusinessException, RuleException;

    boolean lleidaNetIsActive() throws BusinessException;

    void lleidaNetSign(Integer configId, StreamDTO streamContrato, Long codCliente) throws BusinessException, RuleException;

    void lleidaNetSign(Integer configId, StreamDTO streamContrato, Long codCliente, Long codAbonado) throws BusinessException, RuleException;

    boolean vidSignerIsActive() throws BusinessException;

    List<ItemDTO<String>> vIDsignerDevices() throws BusinessException, RuleException;

    void vIDsignerBioSign(String deviceName, StreamDTO streamContrato, Long codCliente) throws BusinessException, RuleException;

    void vIDsignerBioSign(String deviceName, StreamDTO streamContrato, Long codCliente, Long codAbonado) throws BusinessException, RuleException;

    void vIDsignerEmailAndSmsSign(StreamDTO streamContrato, Long codCliente) throws BusinessException, RuleException;

    void vIDsignerEmailAndSmsSign(StreamDTO streamContrato, Long codCliente, Long codAbonado) throws BusinessException, RuleException;

}
