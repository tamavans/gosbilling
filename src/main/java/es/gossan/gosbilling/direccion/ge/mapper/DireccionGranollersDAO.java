package es.gossan.gosbilling.direccion.ge.mapper;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;

import es.gossan.gosbilling.direccion.cc.bean.DireccionGranollersDTO;

public class DireccionGranollersDAO {

    // private static final String PAISES = "select distinct PAYS from adresse WHERE PAYS LIKE ? ORDER BY PAYS ";
    // private static final String PROVINCIAS = "select distinct PROVINCE from adresse WHERE PAYS LIKE ? AND PROVINCE LIKE ? ORDER BY PROVINCE";
    private static final String LOCALIDADES = "SELECT DISTINCT AUTMUNICIPI FROM VUECLIENTSITE_ESTABANELL WHERE AUTMUNICIPI LIKE ? ORDER BY AUTMUNICIPI";
    private static final String CODIGOS_POSTALES = "SELECT DISTINCT AUTCODI_POSTAL FROM VUECLIENTSITE_ESTABANELL WHERE AUTMUNICIPI LIKE ? AND AUTCODI_POSTAL LIKE ? ORDER BY AUTCODI_POSTAL";
    private static final String CALLES = "SELECT DISTINCT AUTNOM_VIA FROM VUECLIENTSITE_ESTABANELL WHERE AUTMUNICIPI LIKE ? AND AUTNOM_VIA like ? ORDER BY AUTNOM_VIA";
    private static final String TIPO_CALLE = "SELECT DISTINCT AUTTIPU_VIA FROM VUECLIENTSITE_ESTABANELL ORDER BY AUTTIPU_VIA";
    // private static final String SERVICIABILIDAD =
    // "SELECT * FROM VUECLIENTSITE_ESTABANELL WHERE UPPER(AUTSERVICIABILITAT) LIKE '%OPERATIU%' AND AUTMUNICIPI LIKE ? AND AUTTIPU_VIA LIKE ? AND AUTNOM_VIA LIKE ? AND AUTNUMERO_POLICIA LIKE ? AND AUTLLETRA LIKE ? AND AUTBLOC LIKE ? AND AUTPLANTA LIKE ? AND AUTPORTA LIKE ? AND AUTCODI_POSTAL LIKE ?";
    private static final String SERVICIABILIDAD = "SELECT AUTSERVICIABILITAT FROM VUECLIENTSITE_ESTABANELL WHERE AUTMUNICIPI LIKE ? AND AUTTIPU_VIA LIKE ? AND AUTNOM_VIA LIKE ? AND AUTCODI_POSTAL LIKE ? AND AUTNUMERO_POLICIA LIKE ? AND AUTESCALA LIKE ? AND AUTPLANTA LIKE ? AND AUTPORTA LIKE ?";

    private static final Logger logger = Logger.getLogger(DireccionGranollersDAO.class);

    public DireccionGranollersDAO() {
        try {

        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    /**
     * @param connection
     * @return
     * @throws ClassNotFoundException
     * @throws SQLException
     */
    public Connection getConn(String url, String user, String password) throws ClassNotFoundException, SQLException {
        // com.microsoft.sqlserver.jdbc.SQLServerDriver
        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        return DriverManager.getConnection(url, user, password);
    }

    public List<String> obtenerPaises(Connection conn, DireccionGranollersDTO dir) {
        PreparedStatement ps = null;
        ResultSet rs = null;

        List<String> list = new ArrayList<String>();
        try {
            // ps = conn.prepareStatement(PAISES);
            // ps.setString(1, dir.getPais());
            // rs = ps.executeQuery();
            // while (rs.next()) {
            // list.add(rs.getString(1));
            // }
            list.add("ESPAÑA");
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        } finally {
            try {
                if (rs != null && !rs.isClosed()) {
                    rs.close();
                }
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }
            try {
                if (ps != null && ps.isClosed()) {
                    ps.close();
                }
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }
        }
        return list;
    }

    public List<String> obtenerProvincia(Connection conn, DireccionGranollersDTO dir) {
        PreparedStatement ps = null;
        ResultSet rs = null;

        List<String> list = new ArrayList<String>();
        try {
            // ps = conn.prepareStatement(PROVINCIAS);
            // ps.setString(1, dir.getPais());
            // ps.setString(2, dir.getLocalidad());
            // rs = ps.executeQuery();
            // while (rs.next()) {
            // list.add(rs.getString(1));
            // }
            list.add("BARCELONA");
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        } finally {
            try {
                if (rs != null && !rs.isClosed()) {
                    rs.close();
                }
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }
            try {
                if (ps != null && ps.isClosed()) {
                    ps.close();
                }
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }
        }
        return list;
    }

    public List<String> obtenerLocalidad(Connection conn, DireccionGranollersDTO dir) {
        PreparedStatement ps = null;
        ResultSet rs = null;

        List<String> list = new ArrayList<String>();
        try {
            ps = conn.prepareStatement(LOCALIDADES);
            // PAYS LIKE ? AND PROVINCE LIKE ?
            // ps.setString(1, dir.getPais());
            // ps.setString(2, dir.getProvincia());
            ps.setString(1, dir.getLocalidad());
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        } finally {
            try {
                if (rs != null && !rs.isClosed()) {
                    rs.close();
                }
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }
            try {
                if (ps != null && ps.isClosed()) {
                    ps.close();
                }
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }
        }
        return list;
    }

    public List<String> obtenerCodigoPostal(Connection conn, DireccionGranollersDTO dir) {
        PreparedStatement ps = null;
        ResultSet rs = null;

        List<String> list = new ArrayList<String>();
        try {
            ps = conn.prepareStatement(CODIGOS_POSTALES);
            // PAYS LIKE ? AND PROVINCE LIKE ? AND VILLE LIKE ?
            // ps.setString(1, dir.getPais());
            // ps.setString(2, dir.getProvincia());
            ps.setString(1, dir.getLocalidad());
            ps.setString(2, dir.getCodigoPostal());
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        } finally {
            try {
                if (rs != null && !rs.isClosed()) {
                    rs.close();
                }
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }
            try {
                if (ps != null && ps.isClosed()) {
                    ps.close();
                }
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }
        }
        return list;
    }

    public List<String> obtenerTipoCalle(Connection conn) {
        PreparedStatement ps = null;
        ResultSet rs = null;

        List<String> list = new ArrayList<String>();
        try {
            ps = conn.prepareStatement(TIPO_CALLE);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        } finally {
            try {
                if (rs != null && !rs.isClosed()) {
                    rs.close();
                }
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }
            try {
                if (ps != null && ps.isClosed()) {
                    ps.close();
                }
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }
        }
        return list;
    }

    public List<String> obtenerCalle(Connection conn, DireccionGranollersDTO dir) {
        PreparedStatement ps = null;
        ResultSet rs = null;

        List<String> list = new ArrayList<String>();
        try {
            ps = conn.prepareStatement(CALLES);
            // PAYS LIKE ? AND PROVINCE LIKE ? AND VILLE LIKE ?
            // ps.setString(1, dir.getPais());
            // ps.setString(2, dir.getProvincia());
            ps.setString(1, dir.getLocalidad());
            ps.setString(2, dir.getCalle());
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        } finally {
            try {
                if (rs != null && !rs.isClosed()) {
                    rs.close();
                }
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }
            try {
                if (ps != null && ps.isClosed()) {
                    ps.close();
                }
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }
        }
        return list;
    }

    public String obtenerServiciabilidad(Connection conn, DireccionGranollersDTO dir) {
        PreparedStatement ps = null;
        ResultSet rs = null;
        String serviciabilidad = null;

        try {
            ps = conn.prepareStatement(SERVICIABILIDAD);
            ps.setString(1, dir.getLocalidad());
            ps.setString(2, dir.getTipoCalle());
            ps.setString(3, dir.getCalle());
            ps.setString(4, dir.getCodigoPostal());
            ps.setString(5, dir.getNumero());
            ps.setString(6, dir.getEscalera());
            ps.setString(7, dir.getPlanta());
            ps.setString(8, dir.getPuerta());
            rs = ps.executeQuery();
            if (rs.next()) {
                serviciabilidad = rs.getString(1).trim();
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        } finally {
            try {
                if (rs != null && !rs.isClosed()) {
                    rs.close();
                }
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }
            try {
                if (ps != null && ps.isClosed()) {
                    ps.close();
                }
            } catch (SQLException e) {
                logger.error(e.getMessage(), e);
            }
        }
        return serviciabilidad;
    }
}
