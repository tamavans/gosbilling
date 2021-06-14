/**
 * 
 */
package es.gossan.gosbilling.clientes.cc.test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import junit.framework.Assert;

import org.springframework.beans.factory.annotation.Autowired;

import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.core.test.BasicTest;
import es.gossan.gosbilling.direccion.cc.business.IDireccionCCBusiness;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.facturas.bi.dto.CatImpositivaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.ge.dto.TipoImpresionGEDTO;
import es.gossan.gosbilling.param.cc.dto.CATClienteDTO;
import es.gossan.gosbilling.param.cc.dto.GRPImpresionDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class TestCCClientes extends BasicTest {

    private static final String FORMATO_FECHA = "dd/MM/yyyy";

    @Autowired(required = true)
    private IClienteCCBusiness clienteCCBusiness;

    @Autowired(required = true)
    private IDireccionCCBusiness direccionCCBusiness;

    // constantes
    String COD_CICLO = "1";
    String COD_PERIODO = COD_CICLO + "0314";
    String PFEC_DESDE = "to_date('01/03/2014','DD/MM/YYYY')";
    String PFEC_HASTA = "to_date('31/03/2014','DD/MM/YYYY')";
    String PFEC_VENCIMIENTO = PFEC_HASTA;

    @Override
    protected void init() {
        Connection con = null;
        try {
            con = getDSource().getConnection();
            crearDireccion(con);
            prepareDataSetBASIC(con);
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
     * @param con
     * @throws SQLException
     */
    private void prepareDataSetBASIC(Connection con) throws SQLException {
        PreparedStatement preparedStatement = null;
        String insertTableSQL = "";

        insertTableSQL = " INSERT INTO BI_CICLOS (COD_CICLO,DES_CICLO,IND_PERIODICIDAD) VALUES (" + COD_CICLO + ",'CICLO MENSUAL 1',1)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_PERIODOS (COD_PERIODO,COD_CICLO,FEC_DESDE,FEC_HASTA,IND_FACTURADO,FEC_GENERACION,FEC_VENCIMIENTO,IND_MOSTRAR,FEC_DESDE_FACT,FEC_HASTA_FACT,FEC_DESDE_MOVIL,FEC_HASTA_MOVIL)"
                + "                           VALUES ("
                + COD_PERIODO
                + ","
                + COD_CICLO
                + ","
                + PFEC_DESDE
                + ","
                + PFEC_HASTA
                + ",0,"
                + PFEC_DESDE
                + "," + PFEC_VENCIMIENTO + ",1,null,null,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_CICLOS (COD_CICLO,DES_CICLO,IND_PERIODICIDAD) VALUES (" + COD_CICLO + ",'CICLO MENSUAL 1',1)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_CATIMPOSITIVA (COD_CATIMPOSITIVA,TXT_CATIMPOSITIVA) VALUES (1,'Categroría Impositiva')";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO GE_TIPO_IMPRESION (COD_TIPO_IMPRESION,DES_TIPO_IMPRESION,COD_EMPRESA,IND_ENTREGA,TXT_FICHERO) VALUES (1,'Tipo Impresion',0,0,'s')";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO GE_TIPO_IMPRESION (COD_TIPO_IMPRESION,DES_TIPO_IMPRESION,COD_EMPRESA,IND_ENTREGA,TXT_FICHERO) VALUES (1,'Tipo Impresion',0,0,'s')";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO CO_FORMAPAGO (COD_FORMAPAGO,TXT_FORMAPAGO,COD_N19,COD_CCC_COBRO,IND_FISCAL,IND_SUFIJO_ENVIO,TXT_PRESENTADOR,TXT_DESCRIPCION_DEFECTO,COD_OFICINA_N19,COD_BANCO_N19,IND_PAGO_COBRADO) VALUES (1,'s',0,'s','s','s','s','s',0,0,0)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO CC_CAT_CLIENTE (COD_CAT_CLIENTE,TXT_CAT_CLIENTE,IND_DEFECTO,COD_EMPRESA,TXT_FICHERO) VALUES (1,'s',0,0,'s')";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

    }

    /**
     * MODIFICIAR CLIENTE
     * 
     * @param con
     * @throws SQLException
     */
    private void prepareDataSetTest002(Connection con) throws SQLException {
        PreparedStatement preparedStatement = null;
        String insertTableSQL = "";
        String FEC_ALTA = "to_date('15/03/2014','DD/MM/YYYY')";
        String FEC_BAJA = "null";
        String FEC_DESDE = FEC_ALTA;
        String FEC_HASTA = "null";
        long COD_CLIENTE = 200;

        insertTableSQL = "INSERT INTO  CC_CLIENTES "
                + "   (COD_CLIENTE,COD_SEC,COD_CLIENTE_P,FEC_ALTA,FEC_BAJA,FEC_DESDE,FEC_HASTA,IND_ALTA,IND_ACTUACION,IND_IMPRESION,IND_FACTURABLE,COD_CATIMPOSITIVA,COD_CDESCUENTO,NUM_DIASVENC,TXT_NOMBRE,TXT_APELLIDO,TXT_LAST_APELLIDO,IND_FORMAPAGO,TXT_NUMFORMATOPAGO,COD_TIPINDFISCAL,TXT_INDFISCAL,COD_CATCLIENTE,COD_GRPIMPRESION,COD_CICLO,COD_TIPCLIENTE,TXT_NUMTELF1,TXT_NUMTELF2,TXT_NUMFAX,TXT_EMAIL,TXT_OBSERVACIONES,TXT_TITULAR,TXT_OBS_FACTURA,TXT_USUARIO_WEB,TXT_PASSWORD_WEB ) "
                + " VALUES "
                + " ("
                + String.valueOf(COD_CLIENTE)
                + ",1,null,"
                + FEC_ALTA
                + ","
                + FEC_BAJA
                + ","
                + FEC_DESDE
                + ","
                + FEC_HASTA
                + ",0,0,1,1,1,null,1,'NOMBRE 1','APLL1','APLL2',0,null,1,'123456789Z',1,1,1,1,'666555444','666555555','666555555','jmsanchez@gossan.es',null,null,null,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = "INSERT INTO BI_CLIENTES ( COD_CLIENTE, COD_CLIENTE_P, COD_PERIODO, FEC_DESDE, FEC_HASTA,IND_ALTA, IND_ACTUACION, IND_IMPRESION, IND_FACTURABLE, COD_CATIMPOSITIVA,COD_CDESCUENTO, NUM_DIASVENC, TXT_NOMBRE, TXT_APELLIDO, TXT_LAST_APELLIDO,TXT_CALLE, COD_LOCALIDAD, COD_PROVINCIA,COD_PAIS, IND_FORMAPAGO, TXT_NUMFORMATOPAGO, TXT_INDFISCAL,COD_CATCLIENTE, COD_GRPIMPRESION, COD_CICLO, COD_POSTAL,COD_TIPCLIENTE,IND_FACTURADO) "
                + "   VALUES ("
                + String.valueOf(COD_CLIENTE)
                + ",null,"
                + COD_PERIODO
                + ","
                + FEC_DESDE
                + ","
                + PFEC_HASTA
                + ",2, 0,"
                + "1, 1, 1, null, 1, 'NOMBRE 1', 'APLL1', 'APLL2', 'C FUENTE SANTA', 30542,41,340, 1, null, '123456789Z', 1, 1, null,"
                + COD_CICLO
                + ",'41000', 1)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();
    }

    /**
     * BAJA CLIENTE
     * 
     * @param con
     * @throws SQLException
     */
    private void prepareDataSetTest003(Connection con) throws SQLException {
        PreparedStatement preparedStatement = null;
        String insertTableSQL = "";
        String FEC_ALTA = "to_date('15/03/2014','DD/MM/YYYY')";
        String FEC_BAJA = "null";
        String FEC_DESDE = FEC_ALTA;
        String FEC_HASTA = "null";
        long COD_CLIENTE = 300;

        insertTableSQL = "INSERT INTO  CC_CLIENTES "
                + "   (COD_CLIENTE,COD_SEC,COD_CLIENTE_P,FEC_ALTA,FEC_BAJA,FEC_DESDE,FEC_HASTA,IND_ALTA,IND_ACTUACION,IND_IMPRESION,IND_FACTURABLE,COD_CATIMPOSITIVA,COD_CDESCUENTO,NUM_DIASVENC,TXT_NOMBRE,TXT_APELLIDO,TXT_LAST_APELLIDO,IND_FORMAPAGO,TXT_NUMFORMATOPAGO,COD_TIPINDFISCAL,TXT_INDFISCAL,COD_CATCLIENTE,COD_GRPIMPRESION,COD_CICLO,COD_TIPCLIENTE,TXT_NUMTELF1,TXT_NUMTELF2,TXT_NUMFAX,TXT_EMAIL,TXT_OBSERVACIONES,TXT_TITULAR,TXT_OBS_FACTURA,TXT_USUARIO_WEB,TXT_PASSWORD_WEB ) "
                + " VALUES "
                + " ("
                + String.valueOf(COD_CLIENTE)
                + ",1,null,"
                + FEC_ALTA
                + ","
                + FEC_BAJA
                + ","
                + FEC_DESDE
                + ","
                + FEC_HASTA
                + ",0,0,1,1,1,null,1,'NOMBRE 1','APLL1','APLL2',0,null,1,'123456789Z',1,1,1,1,'666555444','666555555','666555555','jmsanchez@gossan.es',null,null,null,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = "INSERT INTO BI_CLIENTES ( COD_CLIENTE, COD_CLIENTE_P, COD_PERIODO, FEC_DESDE, FEC_HASTA,IND_ALTA, IND_ACTUACION, IND_IMPRESION, IND_FACTURABLE, COD_CATIMPOSITIVA,COD_CDESCUENTO, NUM_DIASVENC, TXT_NOMBRE, TXT_APELLIDO, TXT_LAST_APELLIDO,TXT_CALLE, COD_LOCALIDAD, COD_PROVINCIA,COD_PAIS, IND_FORMAPAGO, TXT_NUMFORMATOPAGO, TXT_INDFISCAL,COD_CATCLIENTE, COD_GRPIMPRESION, COD_CICLO, COD_POSTAL,COD_TIPCLIENTE,IND_FACTURADO) "
                + "   VALUES ("
                + String.valueOf(COD_CLIENTE)
                + ",null,"
                + COD_PERIODO
                + ","
                + FEC_DESDE
                + ","
                + PFEC_HASTA
                + ",2, 0,"
                + "1, 1, 1, null, 1, 'NOMBRE 1', 'APLL1', 'APLL2', 'C FUENTE SANTA', 30542,41,340, 1, null, '123456789Z', 1, 1, null,"
                + COD_CICLO
                + ",'41000', 1, 0)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();
    }

    /**
     * Borrar cliente
     * 
     * @param con
     * @throws SQLException
     */
    private void prepareDataSetTest004(Connection con) throws SQLException {
        PreparedStatement preparedStatement = null;
        String insertTableSQL = "";
        String FEC_ALTA = "to_date('15/03/2014','DD/MM/YYYY')";
        String FEC_BAJA = "null";
        String FEC_DESDE = FEC_ALTA;
        String FEC_HASTA = "null";
        long COD_CLIENTE = 400;

        insertTableSQL = "INSERT INTO  CC_CLIENTES "
                + "   (COD_CLIENTE,COD_SEC,COD_CLIENTE_P,FEC_ALTA,FEC_BAJA,FEC_DESDE,FEC_HASTA,IND_ALTA,IND_ACTUACION,IND_IMPRESION,IND_FACTURABLE,COD_CATIMPOSITIVA,COD_CDESCUENTO,NUM_DIASVENC,TXT_NOMBRE,TXT_APELLIDO,TXT_LAST_APELLIDO,IND_FORMAPAGO,TXT_NUMFORMATOPAGO,COD_TIPINDFISCAL,TXT_INDFISCAL,COD_CATCLIENTE,COD_GRPIMPRESION,COD_CICLO,COD_TIPCLIENTE,TXT_NUMTELF1,TXT_NUMTELF2,TXT_NUMFAX,TXT_EMAIL,TXT_OBSERVACIONES,TXT_TITULAR,TXT_OBS_FACTURA,TXT_USUARIO_WEB,TXT_PASSWORD_WEB ) "
                + " VALUES "
                + " ("
                + String.valueOf(COD_CLIENTE)
                + ",1,null,"
                + FEC_ALTA
                + ","
                + FEC_BAJA
                + ","
                + FEC_DESDE
                + ","
                + FEC_HASTA
                + ",0,0,1,1,1,null,1,'NOMBRE 1','APLL1','APLL2',0,null,1,'123456789Z',1,1,1,1,'666555444','666555555','666555555','jmsanchez@gossan.es',null,null,null,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = "INSERT INTO BI_CLIENTES ( COD_CLIENTE, COD_CLIENTE_P, COD_PERIODO, FEC_DESDE, FEC_HASTA,IND_ALTA, IND_ACTUACION, IND_IMPRESION, IND_FACTURABLE, COD_CATIMPOSITIVA,COD_CDESCUENTO, NUM_DIASVENC, TXT_NOMBRE, TXT_APELLIDO, TXT_LAST_APELLIDO,TXT_CALLE, COD_LOCALIDAD, COD_PROVINCIA,COD_PAIS, IND_FORMAPAGO, TXT_NUMFORMATOPAGO, TXT_INDFISCAL,COD_CATCLIENTE, COD_GRPIMPRESION, COD_CICLO, COD_POSTAL,COD_TIPCLIENTE,IND_FACTURADO) "
                + "   VALUES ("
                + String.valueOf(COD_CLIENTE)
                + ",null,"
                + COD_PERIODO
                + ","
                + FEC_DESDE
                + ","
                + PFEC_HASTA
                + ",2, 0,"
                + "1, 1, 1, null, 1, 'NOMBRE 1', 'APLL1', 'APLL2', 'C FUENTE SANTA', 30542,41,340, 1, null, '123456789Z', 1, 1, null,"
                + COD_CICLO
                + ",'41000', 1, 0)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();
    }

    // @Test No se puede probar en test.
    public void altaCliente() {
        SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_FECHA);
        try {
            ClienteCCDTO cliente = new ClienteCCDTO();
            cliente.setAgrupacion(new AgrupacionesMKDTO(null, null));
            cliente.setCatCliente(new CATClienteDTO(1l));
            cliente.setCatImpositiva(new CatImpositivaBIDTO(1l));
            cliente.setCiclo(new CiclosBIDTO(Long.parseLong(COD_CICLO)));
            cliente.setCodTipcliente(1l);
            cliente.setDirecciones(new ArrayList<DireccionClienteCCDTO>());

            for (TipoDireccionEnum td : TipoDireccionEnum.values()) {
                DireccionCCDTO dir = new DireccionCCDTO(Long.parseLong(BasicTest.COD_DIRECCION));
                dir = direccionCCBusiness.findById(dir);
                dir.setId(null);
                dir.getTipoDireccion().setId(td.getValor());
                cliente.getDirecciones().add(new DireccionClienteCCDTO(cliente, dir));
            }

            cliente.setFacturable(true);
            cliente.setFecAlta(sdf.parse("04/03/2014"));
            cliente.setFecBaja(null);
            cliente.setFecDesde(cliente.getFecAlta());
            cliente.setFecHasta(null);
            cliente.setFormapago(new FormaPagoCODTO(1l));
            cliente.setGrpImpresion(new GRPImpresionDTO(1l));
            cliente.setIndActuacion(0);
            cliente.setIndAlta(2);
            cliente.setIndFacturable(1);
            cliente.setNumDiasvenc("1");
            cliente.setTipoImpresion(new TipoImpresionGEDTO(1l, null));
            cliente.setTxtApellido("Apellido 1");
            cliente.setTxtEmail("jmsanchez@gossan.es");
            cliente.setTxtIndfiscal("123456789z");
            cliente.setTxtNombre("Nombre");
            cliente.setTxtLastApellido("Apellido 2");
            cliente.setTxtNumformatopago(null);
            cliente.setTxtNumtelf1("666644441");
            cliente.setTxtTitular(null);

            clienteCCBusiness.create(cliente);

            cliente = clienteCCBusiness.findById(cliente);

            Assert.assertNotNull(cliente);
            Assert.assertNotNull(cliente.getFecDesde());
            Assert.assertNotNull(cliente.getTxtApellido());
            Assert.assertNotNull(cliente.getTxtNombre());

            Connection conn = null;
            PreparedStatement pstmt = null;
            ResultSet rs = null;
            try {
                conn = getDSource().getConnection();
                pstmt = conn
                        .prepareStatement(" SELECT FEC_DESDE, FEC_HASTA, IND_ACTUACION, IND_ALTA, IND_FACTURABLE FROM BI_CLIENTES WHERE COD_CLIENTE = "
                                + String.valueOf(cliente.getId()));
                rs = pstmt.executeQuery();
                Assert.assertTrue(rs.next());

                Assert.assertNotNull(rs.getDate("FEC_DESDE"));
                Assert.assertTrue(UtilsEnum.instance.compararFechas(new Date(rs.getDate("FEC_DESDE").getTime()), cliente.getFecDesde()) == 0);
                Assert.assertNotNull(rs.getDate("FEC_HASTA"));
                Assert.assertTrue(UtilsEnum.instance.compararFechas(rs.getDate("FEC_HASTA"), sdf.parse("31/03/2014")) == 0);
                Assert.assertEquals(rs.getInt("IND_ACTUACION"), 2);
                Assert.assertEquals(rs.getInt("IND_ALTA"), 0);
                Assert.assertEquals(rs.getInt("IND_FACTURABLE"), 1);

            } catch (Exception ex) {
                ex.printStackTrace();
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
        } catch (Exception ex) {
            ex.printStackTrace();
            Assert.assertFalse(ex.getMessage(), true);
        }
    }
}
