package es.gossan.gosbilling.integration.iptv.dao;

import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.integration.iptv.dto.IPTVIntegrationDTO;

public interface IIPTVIntegrationDAO {

    void createUser(IPTVIntegrationDTO dto) throws GossanMapperException;

    void createUserPackage(IPTVIntegrationDTO dto) throws GossanMapperException;

    void deleteUserPackage4User(IPTVIntegrationDTO dto) throws GossanMapperException;

    void deleteUser(IPTVIntegrationDTO dto) throws GossanMapperException;

    Long getUserId(IPTVIntegrationDTO dto) throws GossanMapperException;

    void updatePasswd(IPTVIntegrationDTO dto) throws GossanMapperException;

    void closeConn();
}
