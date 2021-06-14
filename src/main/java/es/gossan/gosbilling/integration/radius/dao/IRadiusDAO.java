package es.gossan.gosbilling.integration.radius.dao;

import java.util.List;

import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.integration.radius.dto.RadiusDTO;
import es.gossan.gosbilling.integration.radius.dto.RadiusServiceDTO;
import es.gossan.gosbilling.integration.radius.dto.RadiusUserGroupDTO;

public interface IRadiusDAO {

    void save(RadiusDTO dto) throws GossanMapperException;

    void delete(RadiusDTO dto) throws GossanMapperException;

    int existeUsuario(RadiusDTO dto) throws GossanMapperException;

    void disable(RadiusDTO dto) throws GossanMapperException;

    void enable(RadiusDTO dto) throws GossanMapperException;

    int isEnable(RadiusDTO dto) throws GossanMapperException;

    List<RadiusServiceDTO> services() throws GossanMapperException;

    List<RadiusUserGroupDTO> userGroups() throws GossanMapperException;
}
