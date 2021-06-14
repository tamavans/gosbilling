package es.gossan.gosbilling.integration.iptv.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.integration.iptv.dto.IPTVIntegrationDTO;

public class IPTVIntegrationDAO implements IIPTVIntegrationDAO {

    private static final Logger logger = Logger.getLogger(IPTVIntegrationDAO.class);

    private final String GET_USER_ID = " SELECT id FROM users WHERE login = ?";
    private final String CREATE_USER = " INSERT INTO users (fname, login,password, tariff_plan_id, created_by) VALUES (?, ?, ?, 0, 'GOSSAN') ";
    private final String UPDATE_PASWD = " UPDATE users SET password = ?, login = ?  WHERE id = ? ";
    private final String DELETE_USER = " DELETE FROM users WHERE login= ? ";
    private final String CREATE_PKG_USER = " INSERT INTO user_package_subscription (user_id,package_id) VALUES (?,?) ";
    private final String DELETE_USER_PKG_BY_PKG = "DELETE FROM user_package_subscription WHERE user_id= ? ";

    protected Connection conn = null;

    public IPTVIntegrationDAO(Connection conn) {
        this.conn = conn;
    }

    @Override
    public Long getUserId(IPTVIntegrationDTO dto) throws GossanMapperException {
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            if (conn != null) {
                ps = conn.prepareStatement(GET_USER_ID);
                ps.setString(1, dto.getUsername());
                rs = ps.executeQuery();
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (Exception ex) {
            throw new GossanMapperException(ex.getMessage(), ex);
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    logger.error(e.getMessage(), e);
                }
            }
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
        return null;
    }

    @Override
    public void createUser(IPTVIntegrationDTO dto) throws GossanMapperException {
        PreparedStatement ps = null;
        try {
            if (conn != null) {
                ps = conn.prepareStatement(CREATE_USER);
                ps.setString(1, dto.getName() + (!StringUtils.isBlank(dto.getLastName()) ? dto.getLastName() : ""));
                ps.setString(2, dto.getUsername());
                ps.setString(3, dto.getPass());
                ps.execute();
            }
        } catch (Exception ex) {
            throw new GossanMapperException(ex.getMessage(), ex);
        } finally {
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
    }

    @Override
    public void updatePasswd(IPTVIntegrationDTO dto) throws GossanMapperException {
        PreparedStatement ps = null;
        try {
            if (conn != null) {
                ps = conn.prepareStatement(UPDATE_PASWD);
                ps.setString(1, dto.getPass());
                ps.setString(2, dto.getUsername());
                ps.setString(3, String.valueOf(dto.getUserid()));
                ps.execute();
            }
        } catch (Exception ex) {
            throw new GossanMapperException(ex.getMessage(), ex);
        } finally {
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
    }

    @Override
    public void deleteUser(IPTVIntegrationDTO dto) throws GossanMapperException {
        PreparedStatement ps = null;
        try {
            if (conn != null) {
                ps = conn.prepareStatement(DELETE_USER);
                ps.setString(1, dto.getUsername());
                ps.execute();
            }
        } catch (Exception ex) {
            throw new GossanMapperException(ex.getMessage(), ex);
        } finally {
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
    }

    @Override
    public void createUserPackage(IPTVIntegrationDTO dto) throws GossanMapperException {
        PreparedStatement ps = null;
        try {
            if (conn != null) {
                ps = conn.prepareStatement(CREATE_PKG_USER);
                ps.setLong(1, dto.getUserid());
                ps.setString(2, dto.getPackId());
                ps.execute();
            }
        } catch (Exception ex) {
            throw new GossanMapperException(ex.getMessage(), ex);
        } finally {
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
    }

    @Override
    public void deleteUserPackage4User(IPTVIntegrationDTO dto) throws GossanMapperException {
        PreparedStatement ps = null;
        try {
            if (conn != null) {
                ps = conn.prepareStatement(DELETE_USER_PKG_BY_PKG);
                ps.setLong(1, dto.getUserid());
                ps.execute();
            }
        } catch (Exception ex) {
            throw new GossanMapperException(ex.getMessage(), ex);
        } finally {
            if (ps != null) {
                try {
                    ps.close();
                } catch (SQLException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
    }

    @Override
    public void closeConn() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

}
