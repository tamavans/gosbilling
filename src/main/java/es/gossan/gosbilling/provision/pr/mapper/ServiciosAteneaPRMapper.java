package es.gossan.gosbilling.provision.pr.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.provision.pr.dto.ServiciosAteneaPRDTO;

public interface ServiciosAteneaPRMapper extends BaseMapperInterface<ServiciosAteneaPRDTO> {

    List<ServiciosAteneaPRDTO> findByPackage(Long codPackage) throws GossanMapperException, SQLException;

}