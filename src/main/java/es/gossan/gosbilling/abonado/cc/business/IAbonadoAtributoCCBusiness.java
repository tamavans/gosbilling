package es.gossan.gosbilling.abonado.cc.business;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadoAtributoCCMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon *
 */

public interface IAbonadoAtributoCCBusiness extends IBasicBusiness<AbonadoAtributoCCDTO, AbonadoAtributoCCMapper> {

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
    AbonadoAtributoCCDTO persistir(AbonadoAtributoCCDTO dto) throws BusinessException, RuleException;

    /**
     * Obtiene el listado de atributos de un usuario.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<AbonadoAtributoCCDTO> obtenerAtributosAbonado(AbonadoAtributoCCDTO dto) throws BusinessException, RuleException;

    void deleteAllByAttrib(AbonadoAtributoCCDTO dto) throws BusinessException, RuleException;

    /**
     * Obtiene el historico de atributos dado un id de cliente y atributo.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    List<AbonadoAtributoCCDTO> obtenerHistoricoAtributosAbonado(AbonadoAtributoCCDTO dto) throws BusinessException;
}