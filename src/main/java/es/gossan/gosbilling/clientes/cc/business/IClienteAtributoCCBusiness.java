package es.gossan.gosbilling.clientes.cc.business;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.mapper.ClienteAtributoCCMapper;

/** * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * * @author jmsanchezmartagon * */
public interface IClienteAtributoCCBusiness extends IBasicBusiness<ClienteAtributoCCDTO, ClienteAtributoCCMapper> {

    /**
     * Persiste la información en base de datos. Si el objeto existe y no tiene historico lo actualiza, en el resto de casos lo crea.
     * 
     * @param dto
     *            objeto a persistir.
     * @return objeto persistido.
     * @throws BusinessException
     *             Error de sistema.
     * @throws RuleException
     *             Error de validación.
     */
    ClienteAtributoCCDTO persistir(ClienteAtributoCCDTO dto) throws BusinessException, RuleException;

    /**
     * Obtiene el listado de atributos de un usuario.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<ClienteAtributoCCDTO> obtenerAtributosCliente(ClienteAtributoCCDTO dto) throws BusinessException, RuleException;

    /**
     * Obtiene el historico de atributos dado un id de cliente y atributo.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    List<ClienteAtributoCCDTO> obtenerHistoricoAtributosCliente(ClienteAtributoCCDTO dto) throws BusinessException;

    String findMaxValue(ClienteAtributoCCDTO dto) throws BusinessException;

    /**
     * Obtiene el idioma de un cliente. Si no lo tiene definido coge el del sistema.
     * 
     * @param cliente
     * @return
     * @throws BusinessException
     */
    String obtenerIdiomaCliente(ClienteCCDTO cliente) throws BusinessException;
}