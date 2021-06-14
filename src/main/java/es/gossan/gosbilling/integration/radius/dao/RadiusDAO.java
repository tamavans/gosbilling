package es.gossan.gosbilling.integration.radius.dao;

import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.log4j.Logger;

import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.integration.radius.dto.RadiusDTO;
import es.gossan.gosbilling.integration.radius.dto.RadiusServiceDTO;
import es.gossan.gosbilling.integration.radius.dto.RadiusUserGroupDTO;

public abstract class RadiusDAO implements IRadiusDAO, Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 4511414160201947260L;

    private static final Logger logger = Logger.getLogger(RadiusDAO.class);
    private static final String EXISTE_USUARIO = "SELECT count(*) FROM radcheck r where username = ?";

    protected Connection conn = null;

    public static synchronized void closeDao(IRadiusDAO dao) throws GossanMapperException {
        if (dao instanceof RadiusDAO) {
            RadiusDAO rdao = (RadiusDAO) dao;
            if (rdao.conn != null) {
                try {
                    rdao.conn.close();
                } catch (SQLException e) {
                    throw new GossanMapperException(e.getMessage(), e);
                }

            }
        } else {
            throw new GossanMapperException("No puede cerrar una conexión que implementa",
                    new Exception("No puede cerrar una conexión que implementa"));
        }
    }

    /**
     * Devuelve un valor mayor que 0 si existe el usuario, 0 en caso contrario
     * 
     * @param dto
     * @return
     * @throws GossanMapperException
     */
    @Override
    public int existeUsuario(RadiusDTO dto) throws GossanMapperException {
        PreparedStatement preparedStatement = null;
        ResultSet rs = null;
        int resultado = 0;
        try {
            preparedStatement = conn.prepareStatement(EXISTE_USUARIO);
            preparedStatement.setString(1, dto.getUsername());
            rs = preparedStatement.executeQuery();
            while (rs.next()) {
                resultado = rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new GossanMapperException(e.getMessage(), e);
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    logger.error(e.getMessage(), e);
                }
            }
            if (preparedStatement != null) {
                try {
                    preparedStatement.close();
                } catch (SQLException e) {
                    throw new GossanMapperException(e.getMessage(), e);
                }
            }
        }
        return resultado;
    }

    @Override
    public void disable(RadiusDTO dto) throws GossanMapperException {
        // Nada que hacer
    }

    @Override
    public void enable(RadiusDTO dto) throws GossanMapperException {
        // Nada que hacer
    }

    @Override
    public int isEnable(RadiusDTO dto) throws GossanMapperException {
        return 1;
    }

    @Override
    public List<RadiusServiceDTO> services() throws GossanMapperException {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<RadiusUserGroupDTO> userGroups() throws GossanMapperException {
        // TODO Auto-generated method stub
        return null;
    }
}
