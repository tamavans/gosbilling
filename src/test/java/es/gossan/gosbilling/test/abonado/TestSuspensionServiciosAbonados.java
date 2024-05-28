package es.gossan.gosbilling.test.abonado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import es.gossan.core.utils.Constantes;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoServicioCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoServicioCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.core.test.BasicTest;

public class TestSuspensionServiciosAbonados extends BasicTest {

    private static final String FORMATO_FECHA = Constantes.DateFormat.SHORT;
    private static final String COD_PAQUETE = "1";
    private static final String COD_PLANTARIF = "null";
    private static final long COD_CLIENTE = 2l;

    @Autowired(required = true)
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;

    @Override
    protected void init() {
        Connection con = null;
        try {
            con = getDSource().getConnection();
            crearDireccion(con);
            prepareDataSetTest001(con);
            prepareDataSetTest002(con);
            prepareDataSetTest003(con);
            prepareDataSetTest004(con);
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            if (con != null) {
                try {
                    con.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * EL ABONADO no está en suspensión
     * 
     * @param con
     * @throws SQLException
     */
    private void prepareDataSetTest001(Connection con) throws SQLException {
        PreparedStatement preparedStatement = null;
        String insertTableSQL = "";

        String FEC_ALTA = "to_date('01/01/2013','DD/MM/YYYY')";
        String FEC_DESDE = FEC_ALTA;
        String FEC_HASTA = "null";
        String FEC_BAJA = "null";
        String FEC_INSTALACION = FEC_ALTA;

        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (100,1," + String.valueOf(COD_CLIENTE) + ",'INT4MB'," + COD_DIRECCION + "," + FEC_ALTA + "," + FEC_BAJA + "," + FEC_INSTALACION
                + "," + FEC_DESDE + "," + FEC_HASTA + "," + COD_PAQUETE + ",null," + COD_PLANTARIF + ",null,null,null,0,0,null,1,1,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,FEC_DESDE,FEC_HASTA,TXT_TERMINAL,COD_PATRONTASABLE,COD_PAQUETESERVICIO,COD_AGRUPACIONDESCUENTOS,NUM_FACTINTERNO,COD_EMPRESA,IND_ACTUACION,COD_PATRONTASABLE_DESCUENTO,COD_CICLO,COD_PERIODO_FACTURADO,COD_PREPAGO,NUM_MINUTOSLIBRES,COD_CTAFACTURABLE) VALUES"
                + " (100,1,2," + FEC_INSTALACION + "," + FEC_HASTA + ",'INT4MB'," + COD_PLANTARIF + "," + COD_PAQUETE
                + ",null,null,null,0,null,1,null,0,null,1)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

    }

    /**
     * ABONADO INSTALADO
     * 
     * @param con
     * @throws SQLException
     */
    private void prepareDataSetTest002(Connection con) throws SQLException {
        PreparedStatement preparedStatement = null;
        String insertTableSQL = "";

        String FEC_ALTA = "to_date('01/01/2013','DD/MM/YYYY')";
        String FEC_DESDE = FEC_ALTA;
        String FEC_HASTA = "null";
        String FEC_BAJA = "null";
        String FEC_INSTALACION = FEC_ALTA;

        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (200,1," + String.valueOf(COD_CLIENTE) + ",'INT4MB'," + COD_DIRECCION + "," + FEC_ALTA + "," + FEC_BAJA + "," + FEC_INSTALACION
                + "," + FEC_DESDE + "," + FEC_HASTA + "," + COD_PAQUETE + ",null," + COD_PLANTARIF + ",null,null,null,0,0,null,1,1,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,FEC_DESDE,FEC_HASTA,TXT_TERMINAL,COD_PATRONTASABLE,COD_PAQUETESERVICIO,COD_AGRUPACIONDESCUENTOS,NUM_FACTINTERNO,COD_EMPRESA,IND_ACTUACION,COD_PATRONTASABLE_DESCUENTO,COD_CICLO,COD_PERIODO_FACTURADO,COD_PREPAGO,NUM_MINUTOSLIBRES,COD_CTAFACTURABLE) VALUES"
                + " (200,1,2," + FEC_INSTALACION + "," + FEC_HASTA + ",'INT4MB'," + COD_PLANTARIF + "," + COD_PAQUETE
                + ",null,null,null,0,null,1,null,0,null,1)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO cc_abonado_servicio "
                + " (COD_SEC,COD_ABONADO,COD_SERVICIO,FEC_DESDE,FEC_HASTA,IMP_PRECIO,NUM_CICLOS_FACT,NUM_CICLOS_APLICAR,IND_FACTURABLE,COD_EMPRESA,IND_PRORRATEO,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_ARTICULOS,NUM_CICLOS_APLICAR_SERVICIO,TXT_CONCEPTO,FEC_BAJA) VALUES"
                + " (1,200,-999," + FEC_INSTALACION + "," + FEC_HASTA + ",5,1,null,1,null,1,null,null,null,null,null," + FEC_BAJA + ")";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOSERVICIO "
                + " (COD_ABONADO,COD_SEC,COD_SERVICIO,FEC_DESDE,FEC_HASTA,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_EMPRESA,IMP_SERVICIO,NUM_CICLOS_APLICAR_SERVICIO,IND_PRORRATEO) VALUES"
                + " (200,1,-999," + FEC_INSTALACION + "," + FEC_HASTA + ",1,1,null,5,null,0)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

    }

    /**
     * ABONADO INSTALADO
     * 
     * @param con
     * @throws SQLException
     */
    private void prepareDataSetTest003(Connection con) throws SQLException {
        PreparedStatement preparedStatement = null;
        String insertTableSQL = "";

        String FEC_ALTA = "to_date('01/01/2013','DD/MM/YYYY')";
        String FEC_DESDE = FEC_ALTA;
        String FEC_HASTA = "null";
        String FEC_BAJA = "null";
        String FEC_INSTALACION = FEC_ALTA;

        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (300,1," + String.valueOf(COD_CLIENTE) + ",'INT4MB'," + COD_DIRECCION + "," + FEC_ALTA + "," + FEC_BAJA + "," + FEC_INSTALACION
                + "," + FEC_DESDE + "," + FEC_HASTA + "," + COD_PAQUETE + ",null," + COD_PLANTARIF + ",null,null,null,0,0,null,1,1,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,FEC_DESDE,FEC_HASTA,TXT_TERMINAL,COD_PATRONTASABLE,COD_PAQUETESERVICIO,COD_AGRUPACIONDESCUENTOS,NUM_FACTINTERNO,COD_EMPRESA,IND_ACTUACION,COD_PATRONTASABLE_DESCUENTO,COD_CICLO,COD_PERIODO_FACTURADO,COD_PREPAGO,NUM_MINUTOSLIBRES,COD_CTAFACTURABLE) VALUES"
                + " (300,1,2," + FEC_INSTALACION + "," + FEC_HASTA + ",'INT4MB'," + COD_PLANTARIF + "," + COD_PAQUETE
                + ",null,null,null,0,null,1,null,0,null,1)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO cc_abonado_servicio "
                + " (COD_SEC,COD_ABONADO,COD_SERVICIO,FEC_DESDE,FEC_HASTA,IMP_PRECIO,NUM_CICLOS_FACT,NUM_CICLOS_APLICAR,IND_FACTURABLE,COD_EMPRESA,IND_PRORRATEO,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_ARTICULOS,NUM_CICLOS_APLICAR_SERVICIO,TXT_CONCEPTO,FEC_BAJA) VALUES"
                + " (1,300,-999," + FEC_INSTALACION + "," + FEC_HASTA + ",5,1,null,1,null,1,null,null,null,null,null," + FEC_BAJA + ")";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOSERVICIO "
                + " (COD_ABONADO,COD_SEC,COD_SERVICIO,FEC_DESDE,FEC_HASTA,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_EMPRESA,IMP_SERVICIO,NUM_CICLOS_APLICAR_SERVICIO,IND_PRORRATEO) VALUES"
                + " (300,1,-999," + FEC_INSTALACION + "," + FEC_HASTA + ",1,1,null,5,null,0)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

    }

    /**
     * EL ABONADO no está en suspensión ni instalado
     * 
     * @param con
     * @throws SQLException
     */
    private void prepareDataSetTest004(Connection con) throws SQLException {
        PreparedStatement preparedStatement = null;
        String insertTableSQL = "";

        String FEC_ALTA = "to_date('01/01/2013','DD/MM/YYYY')";
        String FEC_DESDE = FEC_ALTA;
        String FEC_HASTA = "null";
        String FEC_BAJA = "null";
        String FEC_INSTALACION = "null";

        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (400,1," + String.valueOf(COD_CLIENTE) + ",'INT4MB'," + COD_DIRECCION + "," + FEC_ALTA + "," + FEC_BAJA + "," + FEC_INSTALACION
                + "," + FEC_DESDE + "," + FEC_HASTA + "," + COD_PAQUETE + ",null," + COD_PLANTARIF + ",null,null,null,0,0,null,1,1,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

    }

    @Test
    public void t001altaSuspension() {
        SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_FECHA);
        AbonadoServicioCCDTO dto = new AbonadoServicioCCDTO();
        dto.setAbonado(new AbonadosCCDTO(100l));
        dto.setId(1l);
        dto.setServicio(new ServiciosMKDTO(-999l, null));

        try {
            dto.setFecDesde(sdf.parse("01/01/2014"));
        } catch (ParseException e) {
        }

        try {
            abonadoServicioCCBusiness.altaSuspension(dto);
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage(), false);
        }

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getDSource().getConnection();
            pstmt = conn.prepareStatement(
                    " SELECT COD_SEC, FEC_BAJA, FEC_DESDE, FEC_HASTA, IMP_PRECIO, IND_FACTURABLE, IND_PRORRATEO, NUM_CICLOS_APLICAR, NUM_CICLOS_FACT "
                            + " FROM CC_ABONADO_SERVICIO b  WHERE COD_ABONADO = 100 AND COD_SERVICIO = -999 ");
            rs = pstmt.executeQuery();
            Assert.assertTrue(rs.next());
            Assert.assertEquals(rs.getInt("COD_SEC"), 1);
            Assert.assertNotNull(rs.getString("FEC_DESDE"));
            Assert.assertNull(rs.getString("FEC_BAJA"));
            Assert.assertNull(rs.getString("FEC_HASTA"));
            Assert.assertEquals(rs.getInt("IND_PRORRATEO"), 0);

            Assert.assertFalse(rs.next());

            rs.close();
            pstmt.close();

            pstmt = conn.prepareStatement(
                    " SELECT COD_SEC, FEC_DESDE, FEC_HASTA, IMP_SERVICIO, IND_PRORRATEO, NUM_CICLOS_APLICAR_SERVICIO, NUM_CONTADOR_DESC, NUM_CONTADOR_ORIG "
                            + " FROM BI_ABONADOSERVICIO b  WHERE COD_ABONADO = 100 AND COD_SERVICIO = -999 ");
            rs = pstmt.executeQuery();
            Assert.assertTrue(rs.next());
            Assert.assertEquals(rs.getInt("COD_SEC"), 1);
            Assert.assertNotNull(rs.getString("FEC_DESDE"));
            Assert.assertNull(rs.getString("FEC_HASTA"));
            Assert.assertEquals(rs.getInt("IND_PRORRATEO"), 0);

            Assert.assertFalse(rs.next());
        } catch (Exception ex) {
            Assert.assertTrue(ex.getMessage(), false);
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }

    }

    @Test
    public void t002ModificarSuspension() {
        SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_FECHA);
        AbonadoServicioCCDTO dto = new AbonadoServicioCCDTO();
        dto.setAbonado(new AbonadosCCDTO(200l));
        dto.setId(1l);
        dto.setServicio(new ServiciosMKDTO(-999l, null));

        try {
            dto.setFecDesde(sdf.parse("01/01/2014"));
            dto.setFecHasta(sdf.parse("01/01/2015"));
        } catch (ParseException e) {
        }

        try {
            abonadoServicioCCBusiness.actualizarSuspension(dto);
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage(), false);
        }

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getDSource().getConnection();
            pstmt = conn.prepareStatement(
                    " SELECT COD_SEC, FEC_BAJA, FEC_DESDE, FEC_HASTA, IMP_PRECIO, IND_FACTURABLE, IND_PRORRATEO, NUM_CICLOS_APLICAR, NUM_CICLOS_FACT "
                            + " FROM CC_ABONADO_SERVICIO b  WHERE COD_ABONADO = 200 AND COD_SERVICIO = -999 ");
            rs = pstmt.executeQuery();
            Assert.assertTrue(rs.next());
            Assert.assertEquals(rs.getInt("COD_SEC"), 1);
            Assert.assertNotNull(rs.getString("FEC_DESDE"));
            Assert.assertNull(rs.getString("FEC_BAJA"));
            Assert.assertNotNull(rs.getString("FEC_HASTA"));
            Assert.assertEquals(rs.getInt("IND_PRORRATEO"), 0);

            Assert.assertFalse(rs.next());

            rs.close();
            pstmt.close();

            pstmt = conn.prepareStatement(
                    " SELECT COD_SEC, FEC_DESDE, FEC_HASTA, IMP_SERVICIO, IND_PRORRATEO, NUM_CICLOS_APLICAR_SERVICIO, NUM_CONTADOR_DESC, NUM_CONTADOR_ORIG "
                            + " FROM BI_ABONADOSERVICIO b  WHERE COD_ABONADO = 200 AND COD_SERVICIO = -999 ");
            rs = pstmt.executeQuery();
            Assert.assertTrue(rs.next());
            Assert.assertEquals(rs.getInt("COD_SEC"), 1);
            Assert.assertNotNull(rs.getString("FEC_DESDE"));
            Assert.assertNotNull(rs.getString("FEC_HASTA"));
            Assert.assertEquals(rs.getInt("IND_PRORRATEO"), 0);

            Assert.assertFalse(rs.next());
        } catch (Exception ex) {
            Assert.assertTrue(ex.getMessage(), false);
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    @Test
    public void t003EliminarSuspension() {
        AbonadoServicioCCDTO servicio = new AbonadoServicioCCDTO();

        servicio.setId(1l);
        servicio.setAbonado(new AbonadosCCDTO(300l));
        try {
            abonadoServicioCCBusiness.eliminarSuspension(servicio);
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage(), false);
        }

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getDSource().getConnection();
            pstmt = conn.prepareStatement(
                    " SELECT COD_SEC, FEC_BAJA, FEC_DESDE, FEC_HASTA FROM CC_ABONADO_SERVICIO b  WHERE COD_ABONADO = 300 AND COD_SERVICIO = -999 ");
            rs = pstmt.executeQuery();
            Assert.assertFalse(rs.next());
            rs.close();
            pstmt.close();
            pstmt = conn.prepareStatement(" SELECT COD_SEC " + " FROM BI_ABONADOSERVICIO b  WHERE COD_ABONADO = 300 AND COD_SERVICIO = -999 ");
            rs = pstmt.executeQuery();
            Assert.assertFalse(rs.next());
        } catch (Exception ex) {
            Assert.assertTrue(ex.getMessage(), false);
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }

    }

    @Test
    public void t004altaSuspension() {
        SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_FECHA);
        AbonadoServicioCCDTO dto = new AbonadoServicioCCDTO();
        dto.setAbonado(new AbonadosCCDTO(400l));
        dto.setId(1l);
        dto.setServicio(new ServiciosMKDTO(-999l, null));

        try {
            dto.setFecDesde(sdf.parse("01/01/2014"));
        } catch (ParseException e) {
        }

        try {
            abonadoServicioCCBusiness.altaSuspension(dto);
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage(), false);
        }

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getDSource().getConnection();
            pstmt = conn.prepareStatement(
                    " SELECT COD_SEC, FEC_BAJA, FEC_DESDE, FEC_HASTA, IMP_PRECIO, IND_FACTURABLE, IND_PRORRATEO, NUM_CICLOS_APLICAR, NUM_CICLOS_FACT "
                            + " FROM CC_ABONADO_SERVICIO b  WHERE COD_ABONADO = 400 AND COD_SERVICIO = -999 ");
            rs = pstmt.executeQuery();
            Assert.assertTrue(rs.next());
            Assert.assertEquals(rs.getInt("COD_SEC"), 1);
            Assert.assertNotNull(rs.getString("FEC_DESDE"));
            Assert.assertNull(rs.getString("FEC_BAJA"));
            Assert.assertNull(rs.getString("FEC_HASTA"));
            Assert.assertEquals(rs.getInt("IND_PRORRATEO"), 0);

            Assert.assertFalse(rs.next());

            rs.close();
            pstmt.close();

            pstmt = conn.prepareStatement(
                    " SELECT COD_SEC, FEC_DESDE, FEC_HASTA, IMP_SERVICIO, IND_PRORRATEO, NUM_CICLOS_APLICAR_SERVICIO, NUM_CONTADOR_DESC, NUM_CONTADOR_ORIG "
                            + " FROM BI_ABONADOSERVICIO b  WHERE COD_ABONADO = 400 AND COD_SERVICIO = -999 ");
            rs = pstmt.executeQuery();
            Assert.assertFalse(rs.next());
        } catch (Exception ex) {
            Assert.assertTrue(ex.getMessage(), false);
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }
    }
}
