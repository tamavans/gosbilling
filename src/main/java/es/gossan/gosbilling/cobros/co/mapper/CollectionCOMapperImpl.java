package es.gossan.gosbilling.cobros.co.mapper;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;

import org.apache.ibatis.type.JdbcType;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import es.gossan.core.dao.TemplateProcedureDAO;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.cobros.co.dto.CollectionsCODTO;

@Deprecated
public class CollectionCOMapperImpl implements CollectionCOMapper {

    private static final String PROC_REFINANCIAR = "{? = call  CO_COLLECTIONS.\"putRefinanciaDeuda\"(?,?,?,?,?,?,?,?)}";
    private static final String PROC_DESAPLICAR = "{? = call  CO_COLLECTIONS.\"bfnDesAplicarPago\" (?)}";
    private static final String PROC_PAGOS = "{? = call  CO_COLLECTIONS.\"vfnPagos\" (?,?,?,?,?,?,?,?,?,?,?,?)}";
    private static final String PROC_PASO_A_COBROS = "{call  CO_COLLECTIONS.\"bfnPasoACobros\" (?,?,?,?)}";
    // DEFAULT CALL {? = call CO_COLLECTIONS.\"vfnPagos\" (?,?,NULL,?,?,?,?,?,?,?,?,?)}

    private DataSourceTransactionManager dsManager;

    @Override
    public Integer bfnDesAplicarPago(final CollectionsCODTO dto) throws GossanMapperException {

        TemplateProcedureDAO procedure = new TemplateProcedureDAO() {
            @Override
            public Object doQuery(Connection conn, CallableStatement ocs) throws SQLException {
                ocs.registerOutParameter(1, JdbcType.NUMERIC.TYPE_CODE);
                if (dto.getCodIntroCartera() != null) {
                    ocs.setInt(2, dto.getCodIntroCartera().intValue());
                } else {
                    ocs.setNull(2, JdbcType.INTEGER.TYPE_CODE);
                }

                ocs.execute();

                return ocs.getInt(1);
            }
        };
        return (Integer) procedure.doProcedurePLSQL(dsManager, PROC_DESAPLICAR);
    }

    @Override
    public Double refinanciarDeuda(final CollectionsCODTO dto) throws GossanMapperException {

        TemplateProcedureDAO procedure = new TemplateProcedureDAO() {

            @Override
            public Object doQuery(Connection conn, CallableStatement ocs) throws SQLException {
                Double resultado = null;
                ocs.registerOutParameter(1, JdbcType.NUMERIC.TYPE_CODE);

                // if (dto.getNumFacturas() != null && !dto.getNumFacturas().isEmpty()) {
                // ArrayDescriptor structdesc = ArrayDescriptor.createDescriptor("STRING_VARRAY", conn);
                // Array aArray = new ARRAY(structdesc, conn, dto.getNumFacturas().toArray());
                // ocs.setObject(2, aArray);
                // } else {
                // ocs.setNull(2, JdbcType.ARRAY.TYPE_CODE);
                // }
                //
                // if (dto.getImpSegur() != null) {
                // ocs.setDouble(3, dto.getImpSegur());
                // } else {
                // ocs.setNull(3, JdbcType.DOUBLE.TYPE_CODE);
                // }
                //
                // if (dto.getFecIni() != null) {
                // ocs.setDate(4, new java.sql.Date(dto.getFecIni().getTime()));
                // } else {
                // ocs.setNull(4, JdbcType.DATE.TYPE_CODE);
                // }
                //
                // if (dto.getNumMeses() != null) {
                // ocs.setInt(5, dto.getNumMeses().intValue());
                // } else {
                // ocs.setNull(5, JdbcType.INTEGER.TYPE_CODE);
                // }
                //
                // if (dto.getCodCliente() != null) {
                // ocs.setInt(6, dto.getCodCliente().intValue());
                // } else {
                // ocs.setNull(6, JdbcType.INTEGER.TYPE_CODE);
                // }
                //
                // if (dto.getCodFormaPago() != null) {
                // ocs.setInt(7, dto.getCodFormaPago().intValue());
                // } else {
                // ocs.setNull(7, JdbcType.INTEGER.TYPE_CODE);
                // }
                //
                // if (dto.getTxtFormaPago() != null) {
                // ocs.setString(8, dto.getTxtFormaPago());
                // ocs.setString(9, dto.getTxtFormaPago());
                // } else {
                // ocs.setNull(8, JdbcType.VARCHAR.TYPE_CODE);
                // ocs.setNull(9, JdbcType.VARCHAR.TYPE_CODE);
                // }
                //
                // ocs.execute();
                //
                // resultado = ocs.getDouble(1);
                //
                // if (resultado != null && resultado.doubleValue() == 0.0) {
                // if (!conn.getAutoCommit()) {
                // conn.commit();
                // }
                // } else {
                // conn.rollback();
                // }

                return resultado;
            }
        };
        return (Double) procedure.doProcedurePLSQL(dsManager, PROC_REFINANCIAR);

    }

    @Override
    @Deprecated
    public Integer vfnPagos(final CollectionsCODTO dto) throws GossanMapperException {
        TemplateProcedureDAO procedure = new TemplateProcedureDAO() {

            @Override
            public Object doQuery(Connection conn, CallableStatement ocs) throws SQLException {
                Integer resultado = null;

                ocs.registerOutParameter(1, JdbcType.NUMERIC.TYPE_CODE);

                if (dto.getNumfactinterno() != null) {
                    ocs.setInt(2, dto.getNumfactinterno().intValue());
                } else {
                    ocs.setNull(2, JdbcType.INTEGER.TYPE_CODE);
                }

                if (dto.getCodCentroEmisor() != null) {
                    ocs.setInt(3, dto.getCodCentroEmisor().intValue());
                } else {
                    ocs.setNull(3, JdbcType.INTEGER.TYPE_CODE);
                }

                if (dto.getCodtipdocum() != null) {
                    ocs.setInt(4, dto.getCodtipdocum().intValue());
                } else {
                    ocs.setNull(4, JdbcType.INTEGER.TYPE_CODE);
                }

                if (dto.getCodCliente() != null) {
                    ocs.setInt(5, dto.getCodCliente().intValue());
                } else {
                    ocs.setNull(5, JdbcType.INTEGER.TYPE_CODE);
                }

                if (dto.getNumFact() != null) {
                    ocs.setString(6, dto.getNumFact());
                } else {
                    ocs.setNull(6, JdbcType.VARCHAR.TYPE_CODE);
                }

                if (dto.getFecCargo() != null) {
                    ocs.setDate(7, new java.sql.Date(dto.getFecCargo().getTime()));
                    ocs.setDate(8, new java.sql.Date(dto.getFecCargo().getTime()));
                } else {
                    ocs.setNull(7, JdbcType.DATE.TYPE_CODE);
                    ocs.setNull(8, JdbcType.DATE.TYPE_CODE);
                }

                if (dto.getCodFormaPago() != null) {
                    ocs.setInt(9, dto.getCodFormaPago().intValue());
                } else {
                    ocs.setNull(9, JdbcType.INTEGER.TYPE_CODE);
                }

                if (dto.getTxtFormaPago() != null) {
                    ocs.setString(10, dto.getTxtFormaPago());
                } else {
                    ocs.setNull(10, JdbcType.VARCHAR.TYPE_CODE);
                }

                if (dto.getCodProceso() != null) {
                    ocs.setInt(11, dto.getCodProceso());
                } else {
                    ocs.setNull(11, JdbcType.INTEGER.TYPE_CODE);
                }

                if (dto.getImporte() != null) {
                    ocs.setDouble(12, dto.getImporte().doubleValue());
                } else {
                    ocs.setNull(12, JdbcType.DOUBLE.TYPE_CODE);
                }

                if (dto.getRealizaPago() != null) {
                    ocs.setDouble(13, dto.getRealizaPago().intValue());
                } else {
                    ocs.setNull(13, JdbcType.DOUBLE.TYPE_CODE);
                }

                ocs.execute();

                resultado = ocs.getInt(1);
                return resultado;
            }
        };
        return (Integer) procedure.doProcedurePLSQL(dsManager, PROC_PAGOS);
    }

    /*
     * V_NUM_FACTINTERNO IN NUMBER, V_COD_PERIODO IN NUMBER, V_COD_CLIENTE_INICIAL IN NUMBER, V_COD_CLIENTE_FINAL IN NUMBER
     */
    @Override
    public void bfnPasoACobros(final CollectionsCODTO dto) throws GossanMapperException {
        TemplateProcedureDAO procedure = new TemplateProcedureDAO() {

            @Override
            public Object doQuery(Connection conn, CallableStatement ocs) throws SQLException {

                if (dto.getNumfactinterno() != null) {
                    ocs.setInt(1, dto.getNumfactinterno().intValue());
                } else {
                    ocs.setNull(1, JdbcType.INTEGER.TYPE_CODE);
                }

                if (dto.getCodPeriodo() != null) {
                    ocs.setInt(2, dto.getCodPeriodo().intValue());
                } else {
                    ocs.setNull(2, JdbcType.INTEGER.TYPE_CODE);
                }

                if (dto.getCodClienteIni() != null) {
                    ocs.setInt(3, dto.getCodClienteIni().intValue());
                } else {
                    ocs.setNull(3, JdbcType.INTEGER.TYPE_CODE);
                }

                if (dto.getCodClienteFin() != null) {
                    ocs.setInt(4, dto.getCodClienteFin().intValue());
                } else {
                    ocs.setNull(4, JdbcType.INTEGER.TYPE_CODE);
                }
                ocs.execute();

                return null;
            }
        };
        procedure.doProcedurePLSQL(dsManager, PROC_PASO_A_COBROS);
    }

    /**
     * @return the dsManager
     */
    public DataSourceTransactionManager getDsManager() {
        return dsManager;
    }

    /**
     * @param dsManager
     *            the dsManager to set
     */
    public void setDsManager(DataSourceTransactionManager dsManager) {
        this.dsManager = dsManager;
    }

    /*
     * 
     * public Integer bfnDesAplicarPagoDevolucion(CollectionsCODTO dto) throws GossanMapperException { Connection conn = null; CallableStatement ocs =
     * null; Integer result = null;
     * 
     * try { conn = dsManager.getDataSource().getConnection();
     * 
     * ocs = conn.prepareCall("{? = call  CO_COLLECTIONS.\"bfnDesAplicarPagoDevolucion\" (?,?,?)}"); ocs.registerOutParameter(1,
     * JdbcType.NUMERIC.TYPE_CODE); if (dto.getCodIntroCartera() != null) { ocs.setInt(2, dto.getCodIntroCartera().intValue()); } else {
     * ocs.setNull(2, JdbcType.INTEGER.TYPE_CODE); }
     * 
     * if (dto.getCodCausa() != null) { ocs.setInt(3, dto.getCodCausa() != null ? dto.getCodCausa().intValue() : null); } else { ocs.setNull(3,
     * JdbcType.INTEGER.TYPE_CODE); } if (dto.getNomFichero() != null) { ocs.setString(4, dto.getNomFichero() != null ? dto.getNomFichero() : null); }
     * else { ocs.setNull(4, JdbcType.VARCHAR.TYPE_CODE); } ocs.execute();
     * 
     * result = ocs.getInt(1);
     * 
     * } catch (SQLException e) { throw new GossanMapperException(e.getMessage(), e); } finally { if (ocs != null) { try { ocs.close(); } catch
     * (SQLException e) { throw new GossanMapperException(e.getMessage(), e); } } if (conn != null) { try { conn.close(); } catch (SQLException e) {
     * throw new GossanMapperException(e.getMessage(), e); } } }
     * 
     * return result; }
     */
}
