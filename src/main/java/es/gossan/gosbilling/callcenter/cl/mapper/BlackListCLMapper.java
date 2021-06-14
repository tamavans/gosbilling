package es.gossan.gosbilling.callcenter.cl.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.callcenter.cl.dto.BlackListCLDTO;

/** * Contiene las operaciones básicas de la capa de persistencia para el dominio BlackListCL. * * @author jmsanchezmartagon * */
public interface BlackListCLMapper extends BaseMapperInterface<BlackListCLDTO> {
    /**
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<BlackListCLDTO> identificacionFiscalUnica(BlackListCLDTO dto) throws SQLException, GossanMapperException;

    List<BlackListCLDTO> findOR(BlackListCLDTO dto) throws SQLException, GossanMapperException;
}