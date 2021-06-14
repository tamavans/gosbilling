package es.gossan.gosbilling.integration.radius.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.log4j.Logger;

import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.DigestUtilsEnum;
import es.gossan.gosbilling.integration.radius.dto.RadiusDTO;
import es.gossan.gosbilling.integration.radius.dto.RadiusServiceDTO;
import es.gossan.gosbilling.integration.radius.dto.RadiusUserGroupDTO;

public class RadiusGeneralDAO extends RadiusDAO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2090808376204833586L;

    private static final Logger logger = Logger.getLogger(RadiusGeneralDAO.class);

    private static final String INSERT_RM_USERS = "insert into rm_users "
            + " (username,password,enableuser,srvid,firstname,lastname,phone,address,city,zip,groupid,uplimit,downlimit,comblimit,company,mobile,country,state,comment,gpslat,gpslong,mac,usemacauth,expiration,uptimelimit,staticipcm,staticipcpe,ipmodecm,ipmodecpe,poolidcm,poolidcpe,createdon,acctype,credits,cardfails,createdby,owner,taxid,email,maccm,custattr,warningsent,verifycode,verified,selfreg,verifyfails,verifysentnum,verifymobile,contractid,contractvalid,actcode,pswactsmsnum,alertemail,alertsms,lang) VALUES "
            + " (?       ,?       ,?         ,?    ,?        ,?       ,?    ,?      ,?   ,?  ,?      ,?      ,?        ,?        ,?      ,?     ,?      ,?    ,?      ,?     ,?      ,?  ,?         ,?         ,?          ,?         ,?          ,?       ,?        ,?       ,?        ,?        ,?      ,?      ,?        ,?        ,?    ,?    ,?    ,?    ,?       ,?          ,?         ,?       ,?      ,?          ,?            ,?,           ?         ,?            ,?      ,?           ,?         ,?       ,?);";
    private static final String INSERT_RAD_CHECK_SIMULTANEUS = "insert into radcheck (username,attribute,op,value) VALUES (?,'Simultaneous-Use',':=','1');";
    private static final String INSERT_RAD_CHECK_PASSWD = "insert into radcheck (username,attribute,op,value) VALUES (?,'Cleartext-Password',':=',?);";

    // Deshabilitar usuario
    private static final String DISABLE_RM_USERS = "update rm_users set enableuser='0' WHERE username = ?";
    private static final String ENABLE_RM_USERS = "update rm_users set enableuser='1' WHERE username = ?";

    // is enable
    private static final String IS_ENABLE_RM_USERS = "select enableuser from  rm_users  WHERE username = ?";

    // Eliminar usuario
    private static final String DELETE_RM = "delete from rm_users where username= ?";
    private static final String DELETE_RD = "delete from radcheck where username= ?";

    private static final String SELECT_SERVICES = "select srvid, srvname from rm_services order by srvname";

    private static final String SELECT_USER_GROUPS = "select groupid, groupname from rm_usergroups";

    public RadiusGeneralDAO(Connection conn) {
        super.conn = conn;
    }

    @Override
    public void save(RadiusDTO dto) throws GossanMapperException {
        PreparedStatement preparedStatement = null;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            preparedStatement = conn.prepareStatement(INSERT_RM_USERS);
            preparedStatement.setString(1, dto.getUsername());
            preparedStatement.setString(2, DigestUtilsEnum.instance.getStringMessageDigest(dto.getPasswd(), DigestUtilsEnum.AlgorithmDigest.MD5));
            preparedStatement.setString(3, "1");// enableuser
            preparedStatement.setString(4, dto.getServiceId());
            preparedStatement.setString(5, dto.getFirstname());
            preparedStatement.setString(6, dto.getLastname());
            preparedStatement.setString(7, dto.getPhone());
            preparedStatement.setString(8, dto.getAddress());
            preparedStatement.setString(9, dto.getCity());
            preparedStatement.setString(10, dto.getZip());
            preparedStatement.setString(11, dto.getGroupId());
            preparedStatement.setString(12, "0"); // uplimit
            preparedStatement.setString(13, "0"); // downlimit
            preparedStatement.setString(14, "0"); // comblimit
            preparedStatement.setString(15, ""); // company
            preparedStatement.setString(16, ""); // mobile
            preparedStatement.setString(17, "Spain"); // country
            preparedStatement.setString(18, ""); // state
            preparedStatement.setString(19, ""); // comment
            preparedStatement.setString(20, "0"); // gpslat
            preparedStatement.setString(21, "0"); // gpslong
            preparedStatement.setString(22, ""); // mac
            preparedStatement.setString(23, "0"); // usemacauth
            preparedStatement.setString(24, sdf.format(new Date())); // expiration
            preparedStatement.setString(25, "0"); // uptimelimit
            preparedStatement.setString(26, ""); // staticipcm
            preparedStatement.setString(27, ""); // staticipcpe
            preparedStatement.setString(28, "0"); // ipmodecm
            preparedStatement.setString(29, "0"); // ipmodecpe
            preparedStatement.setString(30, "0"); // poolidcm
            preparedStatement.setString(31, "0"); // poolidcpe
            preparedStatement.setString(32, sdf.format(new Date())); // createdon
            preparedStatement.setString(33, "0"); // acctype
            preparedStatement.setString(34, "0"); // credits
            preparedStatement.setString(35, "0"); // cardfails
            preparedStatement.setString(36, "gossan"); // createdby
            preparedStatement.setString(37, "gossan"); // owner
            preparedStatement.setString(38, ""); // taxid
            preparedStatement.setString(39, ""); // email
            preparedStatement.setString(40, ""); // maccm
            preparedStatement.setString(41, ""); // custattr
            preparedStatement.setString(42, "0"); // warningsent
            preparedStatement.setString(43, ""); // verifycode
            preparedStatement.setString(44, "0"); // verified
            preparedStatement.setString(45, "0"); // selfreg
            preparedStatement.setString(46, "0"); // verifyfails
            preparedStatement.setString(47, "0"); // verifysentnum
            preparedStatement.setString(48, ""); // verifymobile
            preparedStatement.setString(49, ""); // contractid
            preparedStatement.setString(50, sdf.format(new Date())); // contractvalid
            preparedStatement.setString(51, ""); // actcode
            preparedStatement.setString(52, "0"); // pswactsmsnum
            preparedStatement.setString(53, "1"); // alertemail
            preparedStatement.setString(54, "1"); // alertsms
            preparedStatement.setString(55, "Spanish"); // lang

            preparedStatement.executeUpdate();

            preparedStatement = conn.prepareStatement(INSERT_RAD_CHECK_SIMULTANEUS);
            preparedStatement.setString(1, dto.getUsername());
            preparedStatement.executeUpdate();

            preparedStatement = conn.prepareStatement(INSERT_RAD_CHECK_PASSWD);
            preparedStatement.setString(1, dto.getUsername());
            preparedStatement.setString(2, dto.getPasswd());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new GossanMapperException(e.getMessage(), e);
        } finally {
            if (preparedStatement != null) {
                try {
                    preparedStatement.close();
                } catch (SQLException e) {
                    throw new GossanMapperException(e.getMessage(), e);
                }
            }
        }
    }

    @Override
    public void disable(RadiusDTO dto) throws GossanMapperException {
        PreparedStatement preparedStatement = null;
        try {
            preparedStatement = conn.prepareStatement(DISABLE_RM_USERS);
            preparedStatement.setString(1, dto.getUsername());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new GossanMapperException(e.getMessage(), e);
        } finally {
            if (preparedStatement != null) {
                try {
                    preparedStatement.close();
                } catch (SQLException e) {
                    throw new GossanMapperException(e.getMessage(), e);
                }
            }
        }
    }

    @Override
    public void enable(RadiusDTO dto) throws GossanMapperException {
        PreparedStatement preparedStatement = null;
        try {
            preparedStatement = conn.prepareStatement(ENABLE_RM_USERS);
            preparedStatement.setString(1, dto.getUsername());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new GossanMapperException(e.getMessage(), e);
        } finally {
            if (preparedStatement != null) {
                try {
                    preparedStatement.close();
                } catch (SQLException e) {
                    throw new GossanMapperException(e.getMessage(), e);
                }
            }
        }
    }

    @Override
    public int isEnable(RadiusDTO dto) throws GossanMapperException {
        PreparedStatement preparedStatement = null;
        ResultSet rs = null;
        int resultado = 0;
        try {
            preparedStatement = conn.prepareStatement(IS_ENABLE_RM_USERS);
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
    public void delete(RadiusDTO dto) throws GossanMapperException {
        PreparedStatement preparedStatement = null;
        try {
            preparedStatement = conn.prepareStatement(DELETE_RM);
            preparedStatement.setString(1, dto.getUsername());
            preparedStatement.executeUpdate();
            preparedStatement = conn.prepareStatement(DELETE_RD);
            preparedStatement.setString(1, dto.getUsername());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new GossanMapperException(e.getMessage(), e);
        } finally {
            if (preparedStatement != null) {
                try {
                    preparedStatement.close();
                } catch (SQLException e) {
                    throw new GossanMapperException(e.getMessage(), e);
                }
            }
        }
    }

    @Override
    public List<RadiusServiceDTO> services() throws GossanMapperException {
        PreparedStatement preparedStatement = null;
        ResultSet rs = null;
        List<RadiusServiceDTO> listService = new ArrayList<>();
        try {
            preparedStatement = conn.prepareStatement(SELECT_SERVICES);
            rs = preparedStatement.executeQuery();
            while (rs.next()) {
                listService.add(new RadiusServiceDTO(rs.getLong("srvid"), rs.getString("srvname")));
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
        return listService;
    }

    @Override
    public List<RadiusUserGroupDTO> userGroups() throws GossanMapperException {
        PreparedStatement preparedStatement = null;
        ResultSet rs = null;
        List<RadiusUserGroupDTO> listUserGroups = new ArrayList<>();
        try {
            preparedStatement = conn.prepareStatement(SELECT_USER_GROUPS);
            rs = preparedStatement.executeQuery();
            while (rs.next()) {
                listUserGroups.add(new RadiusUserGroupDTO(rs.getLong("groupid"), rs.getString("groupname")));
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
        return listUserGroups;
    }
}
