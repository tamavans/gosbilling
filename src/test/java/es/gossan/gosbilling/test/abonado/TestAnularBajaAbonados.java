package es.gossan.gosbilling.test.abonado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;

import junit.framework.Assert;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.core.test.BasicTest;

public class TestAnularBajaAbonados extends BasicTest {

    private static final String FORMATO_FECHA = "dd/MM/yyyy";
    private static final String COD_PAQUETE = "1";
    private static final String COD_PLANTARIF = "null";
    private static final long COD_CLIENTE = 2l;

    @Autowired(required = true)
    private IAbonadosCCBusiness abonadosCCBusiness;

    @Override
    protected void init() {
        Connection con = null;
        try {
            con = getDSource().getConnection();
            crearDireccion(con);
            prepareDataSetTest001(con);
            prepareDataSetTest002(con);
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
     * EL ABONADO NO ESTÁ EN BAJA
     * 
     * @param con
     * @throws SQLException
     */
    private void prepareDataSetTest001(Connection con) throws SQLException {
        PreparedStatement preparedStatement = null;
        String insertTableSQL = "";

        String FEC_ALTA = "to_date('01/01/2013','DD/MM/YYYY')";
        String FEC_DESDE = FEC_ALTA;
        String FEC_HASTA = "to_date('01/02/2013','DD/MM/YYYY')";
        String FEC_BAJA = "to_date('01/02/2013','DD/MM/YYYY')";
        String FEC_INSTALACION = null;

        insertTableSQL = " INSERT INTO CC_CLIENTES "
                + " (COD_CATCLIENTE,COD_CATIMPOSITIVA,COD_CDESCUENTO,COD_CICLO,COD_CLIENTE,COD_CLIENTE_P,COD_GRPIMPRESION,COD_SEC,COD_TIPCLIENTE,COD_TIPINDFISCAL,FEC_ALTA,FEC_BAJA,FEC_DESDE,FEC_HASTA,IND_ACTUACION,IND_ALTA,IND_FACTURABLE,IND_FORMAPAGO,IND_IMPRESION,NUM_DIASVENC,TXT_APELLIDO,TXT_EMAIL,TXT_INDFISCAL,TXT_LAST_APELLIDO,TXT_NOMBRE,TXT_NUMFAX,TXT_NUMFORMATOPAGO,TXT_NUMTELF1,TXT_NUMTELF2,TXT_OBSERVACIONES,TXT_OBS_FACTURA,TXT_PASSWORD_WEB,TXT_TITULAR,TXT_USUARIO_WEB) "
                + " VALUES"
                + " (1,1,1,1,1000,null,1,1,1,1,"
                + FEC_ALTA
                + ","
                + FEC_BAJA
                + ","
                + FEC_ALTA
                + ","
                + FEC_BAJA
                + ",1,1,1,1,1,1,'Primer Apellido','mail@mail.es','0193813424l','Segundo apellido','Nombre','999888777','777888998','777888998','777888998',null,null,null,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (100,1,1000,'INT4MB'," + COD_DIRECCION + "," + FEC_ALTA + "," + FEC_BAJA + "," + FEC_INSTALACION + "," + FEC_DESDE + ","
                + FEC_HASTA + "," + COD_PAQUETE + ",null," + COD_PLANTARIF + ",null,null,null,0,0,null,1,1,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (101,1," + String.valueOf(COD_CLIENTE) + ",'INT4MB'," + COD_DIRECCION + "," + FEC_ALTA + "," + FEC_BAJA + "," + FEC_INSTALACION
                + "," + FEC_DESDE + "," + FEC_HASTA + "," + COD_PAQUETE + ",null," + COD_PLANTARIF + ",null,null,null,0,0,null,1,1,null,null)";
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
        String FEC_HASTA = "to_date('01/04/2013','DD/MM/YYYY')";
        String FEC_BAJA = "to_date('01/04/2013','DD/MM/YYYY')";
        String FEC_INSTALACION = "to_date('01/02/2013','DD/MM/YYYY')";

        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (200,1," + String.valueOf(COD_CLIENTE) + ",'INT4MB'," + COD_DIRECCION + "," + FEC_ALTA + "," + FEC_BAJA + "," + FEC_INSTALACION
                + "," + FEC_DESDE + "," + FEC_HASTA + "," + COD_PAQUETE + ",null," + COD_PLANTARIF + ",null,null,null,0,0,null,1,1,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO cc_abonado_servicio "
                + " (COD_SEC,COD_ABONADO,COD_SERVICIO,FEC_DESDE,FEC_HASTA,IMP_PRECIO,NUM_CICLOS_FACT,NUM_CICLOS_APLICAR,IND_FACTURABLE,COD_EMPRESA,IND_PRORRATEO,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_ARTICULOS,NUM_CICLOS_APLICAR_SERVICIO,TXT_CONCEPTO,FEC_BAJA) VALUES"
                + " (1,200,3000," + FEC_INSTALACION + "," + FEC_HASTA + ",5,1,null,1,null,1,null,null,null,null,null," + FEC_BAJA + ")";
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

        insertTableSQL = " INSERT INTO BI_ABONADOSERVICIO "
                + " (COD_ABONADO,COD_SEC,COD_SERVICIO,FEC_DESDE,FEC_HASTA,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_EMPRESA,IMP_SERVICIO,NUM_CICLOS_APLICAR_SERVICIO,IND_PRORRATEO) VALUES"
                + " (200,1,3000," + FEC_INSTALACION + "," + FEC_HASTA + ",1,1,null,5,null,0)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

    }

    @Test
    public void t001AnularBajaSinInstalar() {
        SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_FECHA);
        AbonadosCCDTO abonado = new AbonadosCCDTO(100l);

        try {
            abonado.setCodSec(1l);
            abonado.setFecBaja(sdf.parse("01/04/2013"));
            abonado.setCliente(new ClienteCCDTO(1000l));
            try {
                abonadosCCBusiness.anularBajaAbonado(abonado);
                Assert.assertTrue("Se esperaba un error de validación", false);
            } catch (RuleException re) {
                Assert.assertTrue(true);
            }

            abonado.setId(101l);
            abonado.getCliente().setCodCliente(COD_CLIENTE);
            abonadosCCBusiness.anularBajaAbonado(abonado);
            abonado = abonadosCCBusiness.findById(abonado);
            Assert.assertNotNull(abonado.getFecAlta());
            Assert.assertNotNull(abonado.getFecDesde());
            Assert.assertNotNull(abonado.getCodSec());
            Assert.assertTrue(abonado.getCodSec() == 1l);
            Assert.assertNull(abonado.getFecBaja());
            Assert.assertNull(abonado.getFecHasta());
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }
    }

    @Test
    public void t002AnularBajaInstalada() {
        SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_FECHA);
        AbonadosCCDTO abonado = new AbonadosCCDTO(100l);

        long COD_ABONADO = 200l;
        try {
            abonado.setId(COD_ABONADO);
            abonado.setCodSec(1l);
            abonado.setFecBaja(sdf.parse("01/02/2014"));

            abonado.setCliente(new ClienteCCDTO(COD_CLIENTE));
            abonadosCCBusiness.anularBajaAbonado(abonado);
            abonado = abonadosCCBusiness.findById(abonado);
            Assert.assertNotNull(abonado.getFecAlta());
            Assert.assertNotNull(abonado.getFecDesde());
            Assert.assertNotNull(abonado.getCodSec());
            Assert.assertTrue(abonado.getCodSec() == 1l);
            Assert.assertNull(abonado.getFecBaja());
            Assert.assertNull(abonado.getFecHasta());

            Connection conn = null;
            PreparedStatement pstmt = null;
            ResultSet rs = null;
            try {
                conn = getDSource().getConnection();
                pstmt = conn.prepareStatement(" SELECT COD_SEC, FEC_BAJA, FEC_DESDE, FEC_HASTA FROM CC_ABONADO_SERVICIO b  WHERE COD_ABONADO = "
                        + COD_ABONADO + " ORDER BY COD_SEC ASC ");
                rs = pstmt.executeQuery();
                Date fhasta = null, fdesde = null, fbaja = null;
                Long codSec = null;

                while (rs.next()) {
                    // id = rs.getLong("COD_ABONADO");
                    codSec = rs.getLong("COD_SEC");
                    Assert.assertNotNull(codSec);
                    if (codSec.longValue() == 1) {
                        fdesde = rs.getDate("FEC_DESDE");
                        Assert.assertNotNull(fdesde);
                        fhasta = rs.getDate("FEC_HASTA");
                        Assert.assertNull(fhasta);
                        fbaja = rs.getDate("FEC_BAJA");
                        Assert.assertNull(fbaja);

                    } else {
                        Assert.assertFalse("CodSec mayor de lo esperado", true);
                    }
                    Assert.assertFalse(codSec.equals(3l));
                }
                rs.close();
                pstmt.close();

                pstmt = conn.prepareStatement(" SELECT COD_SEC, FEC_DESDE, FEC_HASTA FROM BI_ABONADOSERVICIO b  WHERE COD_ABONADO = " + COD_ABONADO
                        + " ORDER BY COD_SEC ASC ");
                rs = pstmt.executeQuery();

                while (rs.next()) {
                    // id = rs.getLong("COD_ABONADO");
                    codSec = rs.getLong("COD_SEC");
                    Assert.assertNotNull(codSec);
                    if (codSec.longValue() == 1) {
                        fdesde = rs.getDate("FEC_DESDE");
                        Assert.assertNotNull(fdesde);
                        fhasta = rs.getDate("FEC_HASTA");
                        Assert.assertTrue(fhasta == null || !fhasta.equals(sdf.parse("01/02/2014")));

                    } else {
                        Assert.assertFalse("CodSec mayor de lo esperado", true);
                    }
                    Assert.assertFalse(codSec.equals(3l));
                }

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

        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }
    }
}
