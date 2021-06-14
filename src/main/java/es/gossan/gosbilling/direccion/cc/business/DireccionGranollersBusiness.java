package es.gossan.gosbilling.direccion.cc.business;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.direccion.cc.bean.DireccionGranollersDTO;
import es.gossan.gosbilling.direccion.ge.mapper.DireccionGranollersDAO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class DireccionGranollersBusiness implements IDireccionGranollersBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 9083801665544419775L;

    private static final Logger logger = Logger.getLogger(DireccionGranollersBusiness.class);

    private IParamGSBusiness paramGSBusiness;
    private DireccionGranollersDAO dao;

    private String queryConn = null;
    private String user = null;
    private String password = null;

    public DireccionGranollersBusiness() {
        dao = new DireccionGranollersDAO();
    }

    public void init() {
        try {
            ParamGSDTO param;

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GRANOLLERS_SQL_SERVER);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                queryConn = StringUtils.trim(param.getValor());
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GRANOLLERS_SQL_SERVER_USER);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                user = StringUtils.trim(param.getValor());
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GRANOLLERS_SQL_SERVER_PASSWORD);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                password = StringUtils.trim(param.getValor());
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    public List<String> obtenerPaises(DireccionGranollersDTO dir) throws BusinessException {
        List<String> list = null;
        Connection conn = null;
        try {
            conn = dao.getConn(queryConn, user, password);
            if (StringUtils.isBlank(dir.getPais())) {
                dir.setPais("%");
            } else {
                dir.setPais("%" + StringUtils.trim(dir.getPais()) + "%");
            }
            list = dao.obtenerPaises(conn, dir);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        } finally {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
        }
        return list;
    }

    public List<String> obtenerProvincia(DireccionGranollersDTO dir) throws BusinessException {
        List<String> list = null;
        Connection conn = null;
        try {
            conn = dao.getConn(queryConn, user, password);
            if (StringUtils.isBlank(dir.getProvincia())) {
                dir.setProvincia("%");
            } else {
                dir.setProvincia("%" + StringUtils.trim(dir.getProvincia()) + "%");
            }
            list = dao.obtenerProvincia(conn, dir);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        } finally {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
        }
        return list;
    }

    public List<String> obtenerLocalidad(DireccionGranollersDTO dir) throws BusinessException {
        List<String> list = null;
        Connection conn = null;
        try {
            conn = dao.getConn(queryConn, user, password);

            if (StringUtils.isBlank(dir.getProvincia())) {
                dir.setLocalidad("%");
            } else {
                dir.setLocalidad("%" + StringUtils.trim(dir.getLocalidad()) + "%");
            }
            list = dao.obtenerLocalidad(conn, dir);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        } finally {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
        }
        return list;
    }

    public List<String> obtenerCodigoPostal(DireccionGranollersDTO dir) throws BusinessException {
        List<String> list = null;
        Connection conn = null;
        try {
            conn = dao.getConn(queryConn, user, password);

            if (StringUtils.isBlank(dir.getCodigoPostal())) {
                dir.setCodigoPostal("%");
            } else {
                dir.setCodigoPostal("%" + StringUtils.trim(dir.getCodigoPostal()) + "%");
            }
            list = dao.obtenerCodigoPostal(conn, dir);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        } finally {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
        }
        return list;
    }

    public List<String> obtenerTipoCalle() throws BusinessException {
        List<String> list = null;
        Connection conn = null;
        try {
            conn = dao.getConn(queryConn, user, password);
            list = dao.obtenerTipoCalle(conn);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        } finally {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
        }
        return list;
    }

    public List<String> obtenerCalle(DireccionGranollersDTO dir) throws BusinessException {
        List<String> list = null;
        Connection conn = null;
        try {
            conn = dao.getConn(queryConn, user, password);
            if (StringUtils.isBlank(dir.getCalle())) {
                dir.setCalle("%");
            } else {
                dir.setCalle("%" + StringUtils.trim(dir.getCalle()) + "%");
            }
            list = dao.obtenerCalle(conn, dir);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        } finally {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
        }
        return list;
    }

    public String obtenerServiciabilidad(DireccionGranollersDTO dir) throws BusinessException {
        Connection conn = null;
        String serviciabilidad = null;

        try {
            conn = dao.getConn(queryConn, user, password);

            if (StringUtils.isBlank(dir.getLocalidad())) {
                dir.setLocalidad("%");
            } else {
                dir.setLocalidad(StringUtils.trim(dir.getLocalidad()));
            }

            if (StringUtils.isBlank(dir.getTipoCalle())) {
                dir.setTipoCalle("%");
            } else {
                dir.setTipoCalle(StringUtils.trim(dir.getTipoCalle()));
            }

            if (StringUtils.isBlank(dir.getCalle())) {
                dir.setCalle("%");
            } else {
                dir.setCalle(StringUtils.trim(dir.getCalle()));
            }

            if (StringUtils.isBlank(dir.getCodigoPostal())) {
                dir.setCodigoPostal("%");
            } else {
                dir.setCodigoPostal(StringUtils.trim(dir.getCodigoPostal()));
            }

            if (StringUtils.isBlank(dir.getNumero())) {
                dir.setNumero("%");
            } else {
                dir.setNumero(StringUtils.trim(dir.getNumero()));
            }

            if (StringUtils.isBlank(dir.getEscalera())) {
                dir.setEscalera("%");
            } else {
                dir.setEscalera(StringUtils.trim(dir.getEscalera()));
            }

            if (StringUtils.isBlank(dir.getPlanta())) {
                dir.setPlanta("%");
            } else {
                dir.setPlanta(StringUtils.trim(dir.getPlanta()));
            }

            if (StringUtils.isBlank(dir.getPuerta())) {
                dir.setPuerta("%");
            } else {
                dir.setPuerta(StringUtils.trim(dir.getPuerta()));
            }

            serviciabilidad = dao.obtenerServiciabilidad(conn, dir);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        } finally {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
        }
        return serviciabilidad;
    }

    /**
     * @return the paramGSBusiness
     */
    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
