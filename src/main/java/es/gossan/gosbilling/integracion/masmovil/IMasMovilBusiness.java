package es.gossan.gosbilling.integracion.masmovil;

import java.io.Serializable;
import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.services.dto.telefonia.movil.ClienteTelfoniaDTO;
import es.gossan.services.dto.telefonia.movil.CodDescDTO;
import es.gossan.services.dto.telefonia.movil.LineaTelefonicaDTO;
import es.gossan.services.dto.telefonia.movil.TarifaTelefoniaDTO;

public interface IMasMovilBusiness extends Serializable {

    void createCustomer(ClienteCCDTO cliente) throws BusinessException, RuleException;

    void updateCustomer(String refCliente, ClienteCCDTO cliente) throws BusinessException, RuleException;

    List<ClienteTelfoniaDTO> findCustomer(ClienteCCDTO cliente) throws BusinessException, RuleException;

    void deleteCustomer(String refCliente) throws BusinessException, RuleException;

    List<TarifaTelefoniaDTO> productos(String refCliente, boolean portabilidad) throws RuleException, BusinessException;

    List<LineaTelefonicaDTO> lineas(String refCliente) throws RuleException, BusinessException;

    void createNewLine(LineaTelefonicaDTO linea) throws RuleException, BusinessException;

    void updateLine(LineaTelefonicaDTO linea) throws RuleException, BusinessException;

    List<LineaTelefonicaDTO> findLine(LineaTelefonicaDTO dto) throws BusinessException, RuleException;

    String createPortLine(LineaTelefonicaDTO linea) throws RuleException, BusinessException;

    List<CodDescDTO> listadoOperadores(String refClientes) throws RuleException, BusinessException;

    List<LineaTelefonicaDTO> consultaPortabilidades(LineaTelefonicaDTO dto) throws RuleException, BusinessException;

    LineaTelefonicaDTO consultaDetallePortabilidades(String contrato) throws RuleException, BusinessException;
}
