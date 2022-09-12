package es.gossan.gosbilling.query.ge.bean;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.query.ge.dto.QueryGEDTO;
import es.gossan.gosbilling.query.ge.dto.QueryInfoDTO;

public class QueryThread implements Runnable {

    private static final Logger logger = Logger.getLogger(QueryThread.class);

    private Connection conn;
    private List<QueryGEDTO> list;
    private int contador = 0; // contador de query's
    private QueryTHAction listener = null;
    private Map<String, ?> params = null;

    public QueryThread(Connection conn, List<QueryGEDTO> list, Map<String, ?> params) {
        this.list = list;
        this.conn = conn;
        contador = 1;
        listener = null;
        this.params = params != null ? params : new HashMap<String, Object>();
    }

    public void addListener(QueryTHAction listener) {
        this.listener = listener;
    }

    @Override
    public void run() {
        try {

            if (conn != null && list != null && !list.isEmpty()) {
                List<Map<String, Object>> values = null;
                Map<String, Object> map = null;
                QueryInfoDTO dto = null;
                boolean error = false;

                for (QueryGEDTO item : list) {
                    if (!StringUtils.isBlank(item.getTxtQuery())) {
                        dto = new QueryInfoDTO();

                        if (item.getCodClase() != null && item.getCodClase().intValue() == ClaseQueryEnum.SELECT.getValor()) {
                            if (!StringUtils.isBlank(item.getTxtField())) {
                                values = new ArrayList<Map<String, Object>>();
                                PreparedStatement pstmt = conn.prepareStatement(item.getTxtQuery());
                                setQueryParams(item, pstmt);

                                ResultSet rs = pstmt.executeQuery();
                                try {

                                    while (rs.next()) {
                                        map = new HashMap<String, Object>();
                                        for (String columnName : item.getTxtField().split(",")) {
                                            map.put(columnName.split("#")[0].trim().toUpperCase(), rs.getString(columnName.split("#")[0].trim()));
                                        }
                                        values.add(map); // fila
                                    }
                                } catch (SQLException sqle) {
                                    dto.setError(1);
                                    error = true;
                                    dto.setMsg(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_THREAD_ERROR));
                                    logger.error(sqle.getMessage(), sqle);
                                } finally {
                                    if (rs != null) {
                                        try {
                                            rs.close();
                                        } catch (Exception ex) {
                                            logger.error(ex.getMessage(), ex);
                                        }
                                    }

                                    if (pstmt != null) {
                                        try {
                                            pstmt.close();
                                        } catch (Exception ex) {
                                            logger.error(ex.getMessage(), ex);
                                        }
                                    }
                                }

                            }
                            if (listener != null) {
                                dto.setDatos(values);
                                listener.processResult(item, dto, contador);

                                contador++;
                            }
                        } else {
                            PreparedStatement pstm = null;
                            try {
                                int num = 0;

                                pstm = conn.prepareStatement(item.getTxtQuery());
                                setQueryParams(item, pstm);
                                num = pstm.executeUpdate();

                                if (item.getCodClase().intValue() == ClaseQueryEnum.INSERT.getValor()) {
                                    dto.setMsg(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_THREAD_INSERT,
                                            String.valueOf(num)));
                                } else {
                                    if (item.getCodClase().intValue() == ClaseQueryEnum.UPDATE.getValor()) {
                                        dto.setMsg(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_THREAD_UPDATE,
                                                String.valueOf(num)));
                                    } else {
                                        if (item.getCodClase().intValue() == ClaseQueryEnum.DELETE.getValor()) {
                                            dto.setMsg(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_THREAD_DELETE,
                                                    String.valueOf(num)));
                                        }
                                    }
                                }

                            } catch (SQLException sqle) {
                                logger.error((item != null && item.getId() != null) ? "id Query: " + String.valueOf(item.getId()) : "");
                                logger.error(sqle.getMessage(), sqle);
                                error = true;
                                dto.setError(1);
                                dto.setMsg(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_THREAD_ERROR));
                            } finally {
                                if (pstm != null) {
                                    try {
                                        pstm.close();
                                    } catch (Exception ex) {
                                        logger.error(ex.getMessage(), ex);
                                    }
                                }

                            }

                            if (listener != null) {
                                dto.setDatos(null);
                                listener.processResult(item, dto, contador);
                                contador++;
                            }
                        }

                    }
                }

                if (!error) {
                    if (!conn.getAutoCommit()) {
                        conn.commit();
                        conn.setAutoCommit(true);
                    }
                } else {
                    conn.rollback();
                }
            }

            if (listener != null) {
                listener.stopAction();
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }

    }

    /**
     * @param item
     * @param pstmt
     * @throws SQLException
     */
    private void setQueryParams(QueryGEDTO item, PreparedStatement pstmt) throws SQLException {
        if (!StringUtils.isBlank(item.getTxtParam())) {
            int paramPos = 1;
            Object value = null;
            for (String key : StringUtils.split(item.getTxtParam(), ",")) {
                value = params.get(key);

                if (value == null) { // se deconoce el tipo por tanto se asume q si es nulo lo tratamos como cadena
                    pstmt.setNull(paramPos, java.sql.Types.VARCHAR);
                } else {
                    if (value instanceof Integer) {
                        pstmt.setInt(paramPos, (Integer) value);
                    } else {
                        if (value instanceof Long) {
                            pstmt.setLong(paramPos, (Long) value);
                        } else {
                            if (value instanceof Double) {
                                pstmt.setDouble(paramPos, (Double) value);
                            } else {
                                if (value instanceof Float) {
                                    pstmt.setFloat(paramPos, (Float) value);
                                } else {
                                    if (value instanceof BigDecimal) {
                                        pstmt.setBigDecimal(paramPos, (BigDecimal) value);
                                    } else {
                                        if (value instanceof String) {
                                            pstmt.setString(paramPos, (String) value);
                                        } else {
                                            if (value instanceof Date) {
                                                pstmt.setDate(paramPos, new java.sql.Date(((Date) value).getTime()));
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                paramPos++;
            }
        }
    }

}
