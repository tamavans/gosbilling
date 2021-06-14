package es.gossan.gosbilling.provision.pr.mapper;

import java.sql.SQLException;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.provision.pr.dto.FelixTemplatePRDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio FelixTemplatePRMapper. *
 * 
 * * @author jmsanchezmartagon *
 */
public interface FelixTemplatePRMapper extends BaseMapperInterface<FelixTemplatePRDTO> {
    void deleteAll(FelixTemplatePRDTO dto) throws GossanMapperException, SQLException;
}