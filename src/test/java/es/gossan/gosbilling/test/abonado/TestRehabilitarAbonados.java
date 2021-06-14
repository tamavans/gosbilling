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
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.abonado.cc.business.AbonadoObsCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoObsCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.core.test.BasicTest;
import es.gossan.gosbilling.ge.dto.MotivosOperGEDTO;

public class TestRehabilitarAbonados extends BasicTest {

    private static final String FORMATO_FECHA = "dd/MM/yyyy";
    private static final String COD_PAQUETE = "1";
    private static final String COD_PLANTARIF = "null";
    private static final long COD_CLIENTE = 2l;

    @Autowired(required = true)
    private IAbonadosCCBusiness abonadosCCBusiness;

    @Override
    protected void init() {
        System.out.println(System.getProperty("java.io.tmpdir"));
        Connection con = null;
        try {
            con = getDSource().getConnection();
            crearDireccion(con);
            prepareDataSetTest001(con);
            prepareDataSetTest002(con);
            prepareDataSetTest003(con);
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
        String FEC_DESDE = "to_date('01/01/2013','DD/MM/YYYY')";
        String FEC_HASTA = "null";
        String FEC_BAJA = "null";
        String FEC_INSTALACION = "null";

        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (100,1," + String.valueOf(COD_CLIENTE) + ",'INT4MB'," + COD_DIRECCION + "," + FEC_ALTA + "," + FEC_BAJA + "," + FEC_INSTALACION
                + "," + FEC_DESDE + "," + FEC_HASTA + "," + COD_PAQUETE + ",null," + COD_PLANTARIF + ",null,null,null,0,0,null,1,1,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        prepareDataSetTest001_2(con);
    }

    /**
     * EL ABONADO NO ESTÁ EN BAJA PERO NO EN BI
     * 
     * @param con
     * @throws SQLException
     */
    private void prepareDataSetTest001_2(Connection con) throws SQLException {
        PreparedStatement preparedStatement = null;
        String insertTableSQL = "";

        String FEC_ALTA = "to_date('01/01/2013','DD/MM/YYYY')";
        String FEC_DESDE = "to_date('01/01/2013','DD/MM/YYYY')";
        String FEC_HASTA = "to_date('01/01/2014','DD/MM/YYYY')";
        String FEC_BAJA = "to_date('01/01/2014','DD/MM/YYYY')";
        String FEC_INSTALACION = "null";

        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (101,1," + String.valueOf(COD_CLIENTE) + ",'INT4MB'," + COD_DIRECCION + "," + FEC_ALTA + "," + FEC_BAJA + "," + FEC_INSTALACION
                + "," + FEC_DESDE + "," + FEC_HASTA + "," + COD_PAQUETE + ",null," + COD_PLANTARIF + ",null,null,null,0,0,null,1,1,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

    }

    /**
     * EL ABONADO NO ESTÁ EN BAJA DESPUES DE UN CAMBIO CON HISTÓRICO PERO NO EN BI
     * 
     * @param con
     * @throws SQLException
     */
    private void prepareDataSetTest002(Connection con) throws SQLException {
        PreparedStatement preparedStatement = null;
        String insertTableSQL = "";

        String FEC_ALTA = "to_date('01/01/2014','DD/MM/YYYY')";
        String FEC_DESDE = "to_date('01/01/2014','DD/MM/YYYY')";
        String FEC_HASTA = "to_date('01/03/2014','DD/MM/YYYY')";
        String FEC_BAJA = "to_date('01/03/2014','DD/MM/YYYY')";
        String FEC_INSTALACION = "to_date('01/02/2014','DD/MM/YYYY')";

        // datos para probar modo no se cobra alta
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

        insertTableSQL = " INSERT INTO BI_PERIODOS "
                + " (COD_PERIODO,COD_CICLO,FEC_DESDE,FEC_HASTA,IND_FACTURADO,FEC_GENERACION,COD_EMPRESA,FEC_VENCIMIENTO,IND_MOSTRAR,FEC_DESDE_FACT,FEC_HASTA_FACT,FEC_DESDE_MOVIL,FEC_HASTA_MOVIL) VALUES "
                + " 10314,1,to_date('01/03/2014','DD/MM/YYYY'),to_date('31/03/2014','DD/MM/YYYY'),0,to_date('01/01/2014','DD/MM/YYYY'),null,to_date('01/04/2014','DD/MM/YYYY'), 1,to_date('01/03/2014','DD/MM/YYYY'),to_date('31/03/2014','DD/MM/YYYY'),to_date('01/03/2014','DD/MM/YYYY'),to_date('31/03/2014','DD/MM/YYYY')";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_CLIENTES "
                + " (COD_CLIENTE,COD_CLIENTE_P,COD_PERIODO,FEC_DESDE,FEC_HASTA,IND_ALTA,IND_ACTUACION,IND_IMPRESION,IND_FACTURABLE,COD_CATIMPOSITIVA,COD_CDESCUENTO,NUM_DIASVENC,TXT_NOMBRE,TXT_APELLIDO,TXT_LAST_APELLIDO,TXT_CALLE,COD_LOCALIDAD,COD_PROVINCIA,COD_PAIS,IND_FORMAPAGO,TXT_NUMFORMATOPAGO,TXT_INDFISCAL,COD_CATCLIENTE,COD_GRPIMPRESION,COD_EMPRESA,COD_CICLO,COD_POSTAL,COD_TIPCLIENTE,IND_FACTURADO,NUM_CICLOS_APLICAR_SERVICIO,NUM_CONTADOR_ORIG,NUM_CONTADOR_DESC,IND_ORDEN_FACT) VALUES  "
                + " ( 2,null,10314,to_date('01/03/2014','DD/MM/YYYY'),to_date('31/03/2014','DD/MM/YYYY'),0,0,0,1,0,0,0,'Test nombre', 'Test Apellido', 'Test segundo apellido', 'Calle', 4500, 4500,34,1,null,'qwerqwerqwer',1,1,null,1, 4500,1, 1,null, null, null,null) ";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        // Se cobra el alta
        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (201,1," + String.valueOf(COD_CLIENTE) + ",'INT4MB'," + COD_DIRECCION + "," + FEC_ALTA + "," + FEC_BAJA + "," + FEC_INSTALACION
                + "," + FEC_DESDE + "," + FEC_HASTA + "," + COD_PAQUETE + ",null," + COD_PLANTARIF + ",null,null,null,0,0,null,1,1,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,FEC_DESDE,FEC_HASTA,TXT_TERMINAL,COD_PATRONTASABLE,COD_PAQUETESERVICIO,COD_AGRUPACIONDESCUENTOS,NUM_FACTINTERNO,COD_EMPRESA,IND_ACTUACION,COD_PATRONTASABLE_DESCUENTO,COD_CICLO,COD_PERIODO_FACTURADO,COD_PREPAGO,NUM_MINUTOSLIBRES,COD_CTAFACTURABLE) VALUES"
                + " (201,1,2," + FEC_INSTALACION + "," + FEC_HASTA + ",'INT4MB'," + COD_PLANTARIF + "," + COD_PAQUETE
                + ",null,null,null,0,null,1,null,0,null,1)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        // rehabilitación el mismo día
        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (202,1," + String.valueOf(COD_CLIENTE) + ",'INT4MB'," + COD_DIRECCION + "," + FEC_ALTA + "," + FEC_BAJA + "," + FEC_INSTALACION
                + "," + FEC_DESDE + "," + FEC_HASTA + "," + COD_PAQUETE + ",null," + COD_PLANTARIF + ",null,null,null,0,0,null,1,1,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,FEC_DESDE,FEC_HASTA,TXT_TERMINAL,COD_PATRONTASABLE,COD_PAQUETESERVICIO,COD_AGRUPACIONDESCUENTOS,NUM_FACTINTERNO,COD_EMPRESA,IND_ACTUACION,COD_PATRONTASABLE_DESCUENTO,COD_CICLO,COD_PERIODO_FACTURADO,COD_PREPAGO,NUM_MINUTOSLIBRES,COD_CTAFACTURABLE) VALUES"
                + " (202,1,2," + FEC_INSTALACION + "," + FEC_HASTA + ",'INT4MB'," + COD_PLANTARIF + "," + COD_PAQUETE
                + ",null,null,null,0,null,1,null,0,null,1)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        // reahbilitar a pasado --> dará error
        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (203,1," + String.valueOf(COD_CLIENTE) + ",'INT4MB'," + COD_DIRECCION + "," + FEC_ALTA + "," + FEC_BAJA + "," + FEC_INSTALACION
                + "," + FEC_DESDE + "," + FEC_HASTA + "," + COD_PAQUETE + ",null," + COD_PLANTARIF + ",null,null,null,0,0,null,1,1,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,FEC_DESDE,FEC_HASTA,TXT_TERMINAL,COD_PATRONTASABLE,COD_PAQUETESERVICIO,COD_AGRUPACIONDESCUENTOS,NUM_FACTINTERNO,COD_EMPRESA,IND_ACTUACION,COD_PATRONTASABLE_DESCUENTO,COD_CICLO,COD_PERIODO_FACTURADO,COD_PREPAGO,NUM_MINUTOSLIBRES,COD_CTAFACTURABLE) VALUES"
                + " (203,1,2," + FEC_INSTALACION + "," + FEC_HASTA + ",'INT4MB'," + COD_PLANTARIF + "," + COD_PAQUETE
                + ",null,null,null,0,null,1,null,0,null,1)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

    }

    private void prepareDataSetTest003(Connection con) throws SQLException {
        PreparedStatement preparedStatement = null;
        String insertTableSQL = "";

        String FEC_ALTA = "to_date('01/01/2014','DD/MM/YYYY')";
        String FEC_DESDE = "to_date('01/01/2014','DD/MM/YYYY')";
        String FEC_HASTA = "to_date('01/03/2014','DD/MM/YYYY')";
        String FEC_BAJA = "to_date('01/03/2014','DD/MM/YYYY')";
        String FEC_INSTALACION = "to_date('01/02/2014','DD/MM/YYYY')";

        // ciclo
        insertTableSQL = " INSERT INTO MK_SERVICIOS "
                + " (COD_SERVICIO, COD_PRODUCTO, FEC_DESDE, FEC_HASTA,IND_ACTIVO, IND_FACTURACION, IND_PROVISONABLE, TXT_CLASE_PROVISION, TXT_SERVICIO,COD_CONCEPTO_CARGO, COD_CONCEPTO_DESCUENTO, COD_CONCEPTO_DEV_DESCUENTO, COD_CONCEPTO_DEVOLUCION, COD_EMPRESA) "
                + " VALUES ( 3000,1," + FEC_ALTA + ",null,1,1,1,'Clase','Servicio Ciclo',1,1,1,1,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        // alta
        insertTableSQL = " INSERT INTO MK_SERVICIOS "
                + " (COD_SERVICIO, COD_PRODUCTO, FEC_DESDE, FEC_HASTA,IND_ACTIVO, IND_FACTURACION, IND_PROVISONABLE, TXT_CLASE_PROVISION, TXT_SERVICIO,COD_CONCEPTO_CARGO, COD_CONCEPTO_DESCUENTO, COD_CONCEPTO_DEV_DESCUENTO, COD_CONCEPTO_DEVOLUCION, COD_EMPRESA) "
                + " VALUES ( 3001,1," + FEC_ALTA + ",null,1,0,1,'Clase','Servicio Ciclo',1,1,1,1,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        // datos para probar modo no se cobra alta
        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (300,1," + String.valueOf(COD_CLIENTE) + ",'INT4MB'," + COD_DIRECCION + "," + FEC_ALTA + "," + FEC_BAJA + "," + FEC_INSTALACION
                + "," + FEC_DESDE + "," + FEC_HASTA + "," + COD_PAQUETE + ",null," + COD_PLANTARIF + ",null,null,null,0,0,null,1,1,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO cc_abonado_servicio "
                + " (COD_SEC,COD_ABONADO,COD_SERVICIO,FEC_DESDE,FEC_HASTA,IMP_PRECIO,NUM_CICLOS_FACT,NUM_CICLOS_APLICAR,IND_FACTURABLE,COD_EMPRESA,IND_PRORRATEO,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_ARTICULOS,NUM_CICLOS_APLICAR_SERVICIO,TXT_CONCEPTO,FEC_BAJA) VALUES"
                + " (1,300,3000," + FEC_INSTALACION + "," + FEC_HASTA + ",5,1,null,1,null,1,null,null,null,null,null," + FEC_BAJA + ")";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO cc_abonado_servicio "
                + " (COD_SEC,COD_ABONADO,COD_SERVICIO,FEC_DESDE,FEC_HASTA,IMP_PRECIO,NUM_CICLOS_FACT,NUM_CICLOS_APLICAR,IND_FACTURABLE,COD_EMPRESA,IND_PRORRATEO,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_ARTICULOS,NUM_CICLOS_APLICAR_SERVICIO,TXT_CONCEPTO,FEC_BAJA) VALUES"
                + " (1, 300, 3001," + FEC_INSTALACION + "," + FEC_HASTA + ", 5, 1,null, 1,null,1,null,null,null,null,null," + FEC_BAJA + ")";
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

        insertTableSQL = " INSERT INTO BI_ABONADOSERVICIO "
                + " (COD_ABONADO,COD_SEC,COD_SERVICIO,FEC_DESDE,FEC_HASTA,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_EMPRESA,IMP_SERVICIO,NUM_CICLOS_APLICAR_SERVICIO,IND_PRORRATEO) VALUES"
                + " (300,1,3000," + FEC_INSTALACION + "," + FEC_HASTA + ",1,1,null,5,null,0)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOSERVICIO "
                + " (COD_ABONADO,COD_SEC,COD_SERVICIO,FEC_DESDE,FEC_HASTA,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_EMPRESA,IMP_SERVICIO,NUM_CICLOS_APLICAR_SERVICIO,IND_PRORRATEO) VALUES"
                + " (300,1,3001," + FEC_INSTALACION + "," + FEC_HASTA + ",1,1,null,5,null,0)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

    }

    /**
     * El abonado no está en bi: sin baja, con baja
     */
    @Test
    public void t001RehabilitarSoloCC() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_FECHA);
            Date fecOperacion = sdf.parse("01/05/2014");
            long COD_ABONADO = 100l;
            // Abonado no está en baja
            AbonadosCCDTO abonado = new AbonadosCCDTO(COD_ABONADO);
            abonado.setAbonadoObs(new AbonadoObsCCDTO());
            abonado.getAbonadoObs().setAbonado(abonado);
            abonado.setAbonadoObs(new AbonadoObsCCDTO());
            abonado.getAbonadoObs().setAbonado(abonado);
            abonado.getAbonadoObs().setMotivo(new MotivosOperGEDTO());
            abonado.getAbonadoObs().getMotivo().setId(1l);
            abonado.getAbonadoObs().setCodSec(null); // se calcula sólo
            abonado.getAbonadoObs().setFecOperacion(fecOperacion);
            abonado.getAbonadoObs().setTxtOperacion(AbonadoObsCCBusiness.OPERACIONES.REHABILITAR.name());
            abonado.getAbonadoObs().setTxtObservacion("TEST Operaciones");
            abonado.setIndFacturacion(1);
            abonado.setCliente(new ClienteCCDTO(COD_CLIENTE));
            try {
                abonadosCCBusiness.rehabilitarAbonado(abonado);
                Assert.assertTrue(false);
            } catch (RuleException re) {
                Assert.assertTrue(true);
            }

            // Abonado en baja sin bi
            abonado.setId(COD_ABONADO + 1);
            abonadosCCBusiness.rehabilitarAbonado(abonado);

            // Verificar ...
            abonado = abonadosCCBusiness.findById(abonado);

            Assert.assertTrue(UtilsEnum.instance.equalsObject(abonado.getFecDesde(), fecOperacion));
            Assert.assertNull(abonado.getFecHasta());
            Assert.assertNull(abonado.getFecBaja());

        } catch (Exception ex) {
            ex.printStackTrace();
            Assert.assertTrue(false);
        }
    }

    /**
     * El abonado está en bi y en baja, probamos facturación de alta y baja
     */
    @Test
    public void t002RehabilitarCCBISinServicios() {
        try {
            String FECHA_OPERACION = "02/03/2014";
            SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_FECHA);
            Date fecOperacion = sdf.parse(FECHA_OPERACION);
            final long COD_ABONADO = 200l;

            // ############## Abonado no está en baja
            AbonadosCCDTO abonado = new AbonadosCCDTO(COD_ABONADO);
            abonado.setAbonadoObs(new AbonadoObsCCDTO());
            abonado.getAbonadoObs().setAbonado(abonado);
            abonado.getAbonadoObs().setMotivo(new MotivosOperGEDTO());
            abonado.getAbonadoObs().getMotivo().setId(1l);
            abonado.getAbonadoObs().setCodSec(null); // se calcula sólo
            abonado.getAbonadoObs().setFecOperacion(fecOperacion);
            abonado.getAbonadoObs().setTxtOperacion(AbonadoObsCCBusiness.OPERACIONES.REHABILITAR.name());
            abonado.getAbonadoObs().setTxtObservacion("TEST Operaciones");
            abonado.setIndFacturacion(0);
            abonado.setCliente(new ClienteCCDTO(COD_CLIENTE));
            try {
                abonadosCCBusiness.rehabilitarAbonado(abonado);
            } catch (RuleException re) {
                Assert.assertTrue(re.getMessage(), false);
            }

            // Verificar ...
            abonado = abonadosCCBusiness.findById(abonado);

            Assert.assertTrue(UtilsEnum.instance.equalsObject(abonado.getFecDesde(), fecOperacion));
            Assert.assertNull(abonado.getFecHasta());
            Assert.assertNull(abonado.getFecBaja());

            comprobarAbonado(FECHA_OPERACION, COD_ABONADO, 3);

            // ################# Se cobra alta
            abonado.setId(COD_ABONADO + 1);
            abonado.setIndFacturacion(1);
            abonado.setAbonadoObs(new AbonadoObsCCDTO());
            abonado.getAbonadoObs().setAbonado(abonado);
            abonado.getAbonadoObs().setMotivo(new MotivosOperGEDTO());
            abonado.getAbonadoObs().getMotivo().setId(1l);
            abonado.getAbonadoObs().setCodSec(null); // se calcula sólo
            abonado.getAbonadoObs().setFecOperacion(fecOperacion);
            abonado.getAbonadoObs().setTxtOperacion(AbonadoObsCCBusiness.OPERACIONES.REHABILITAR.name());
            abonado.getAbonadoObs().setTxtObservacion("TEST Operaciones");

            try {
                abonadosCCBusiness.rehabilitarAbonado(abonado);
            } catch (RuleException re) {
                Assert.assertTrue(re.getMessage(), false);
            }

            // Verificar ...
            abonado = abonadosCCBusiness.findById(abonado);

            Assert.assertTrue(UtilsEnum.instance.equalsObject(abonado.getFecDesde(), fecOperacion));
            Assert.assertNull(abonado.getFecHasta());
            Assert.assertNull(abonado.getFecBaja());

            comprobarAbonado(FECHA_OPERACION, COD_ABONADO + 1, 4);

            // ############ Rehabilitar el mismo día, sin alta
            abonado.setId(COD_ABONADO + 2);
            abonado.setIndFacturacion(0);
            abonado.setAbonadoObs(new AbonadoObsCCDTO());
            abonado.getAbonadoObs().setAbonado(abonado);
            abonado.getAbonadoObs().setMotivo(new MotivosOperGEDTO());
            abonado.getAbonadoObs().getMotivo().setId(1l);
            abonado.getAbonadoObs().setCodSec(null); // se calcula sólo
            abonado.getAbonadoObs().setFecOperacion(fecOperacion);
            abonado.getAbonadoObs().setTxtOperacion(AbonadoObsCCBusiness.OPERACIONES.REHABILITAR.name());
            abonado.getAbonadoObs().setTxtObservacion("TEST Operaciones");

            try {
                abonadosCCBusiness.rehabilitarAbonado(abonado);
            } catch (RuleException re) {
                Assert.assertTrue(re.getMessage(), false);
            }

            // Verificar ...
            abonado = abonadosCCBusiness.findById(abonado);

            Assert.assertTrue(UtilsEnum.instance.equalsObject(abonado.getFecDesde(), fecOperacion));
            Assert.assertNull(abonado.getFecHasta());
            Assert.assertNull(abonado.getFecBaja());

            comprobarAbonado(FECHA_OPERACION, COD_ABONADO + 2, 3);

            // ############ Rehabilitar con fBaja
            abonado.setId(COD_ABONADO + 2);
            abonado.setIndFacturacion(0);
            abonado.setAbonadoObs(new AbonadoObsCCDTO());
            abonado.getAbonadoObs().setAbonado(abonado);
            abonado.getAbonadoObs().setMotivo(new MotivosOperGEDTO());
            abonado.getAbonadoObs().getMotivo().setId(1l);
            abonado.getAbonadoObs().setCodSec(null); // se calcula sólo
            abonado.getAbonadoObs().setFecOperacion(sdf.parse("15/02/2014"));
            abonado.getAbonadoObs().setTxtOperacion(AbonadoObsCCBusiness.OPERACIONES.REHABILITAR.name());
            abonado.getAbonadoObs().setTxtObservacion("TEST Operaciones");

            try {
                abonadosCCBusiness.rehabilitarAbonado(abonado);
                Assert.assertTrue("Error al rehabilitar antes de la baja", false);
            } catch (RuleException re) {
                Assert.assertTrue(true);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            Assert.assertTrue(false);
        }
    }

    @Test
    public void t003RehabilitarConServicios() {
        try {
            String FECHA_OPERACION = "02/03/2014";
            SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_FECHA);
            Date fecOperacion = sdf.parse(FECHA_OPERACION);
            final long COD_ABONADO = 300l;

            // ############## Abonado
            AbonadosCCDTO abonado = new AbonadosCCDTO(COD_ABONADO);
            abonado.setAbonadoObs(new AbonadoObsCCDTO());
            abonado.getAbonadoObs().setAbonado(abonado);
            abonado.getAbonadoObs().setMotivo(new MotivosOperGEDTO());
            abonado.getAbonadoObs().getMotivo().setId(1l);
            abonado.getAbonadoObs().setCodSec(null); // se calcula sólo
            abonado.getAbonadoObs().setFecOperacion(fecOperacion);
            abonado.getAbonadoObs().setTxtOperacion(AbonadoObsCCBusiness.OPERACIONES.REHABILITAR.name());
            abonado.getAbonadoObs().setTxtObservacion("TEST Operaciones");
            abonado.setIndFacturacion(0);
            abonado.setCliente(new ClienteCCDTO(COD_CLIENTE));
            try {
                abonadosCCBusiness.rehabilitarAbonado(abonado);
            } catch (RuleException re) {
                Assert.assertTrue(re.getMessage(), false);
            }

            // Verificar ...
            abonado = abonadosCCBusiness.findById(abonado);

            Assert.assertTrue(UtilsEnum.instance.equalsObject(abonado.getFecDesde(), fecOperacion));
            Assert.assertNull(abonado.getFecHasta());
            Assert.assertNull(abonado.getFecBaja());

            comprobarAbonado(FECHA_OPERACION, COD_ABONADO, 3);

            Connection conn = null;
            PreparedStatement pstmt = null;
            ResultSet rs = null;
            try {
                conn = getDSource().getConnection();
                pstmt = conn
                        .prepareStatement(" SELECT a.COD_SERVICIO, a.COD_SEC, a.FEC_DESDE, a.FEC_HASTA, a.IND_PRORRATEO, s.IND_FACTURACION FROM CC_ABONADO_SERVICIO a, MK_SERVICIOS s  WHERE a.COD_SERVICIO =s.COD_SERVICIO  and COD_ABONADO = "
                                + COD_ABONADO + " ORDER BY COD_SEC ASC ");
                rs = pstmt.executeQuery();
                Date fhasta = null, fdesde = null;
                Long codSec = null;
                Integer indFacturacion = null;
                boolean entra = false;

                while (rs.next()) {
                    // id = rs.getLong("COD_ABONADO");
                    codSec = rs.getLong("COD_SEC");
                    Assert.assertNotNull(codSec);
                    if (codSec.longValue() == 1) {
                        fdesde = rs.getDate("FEC_DESDE");
                        Assert.assertNotNull(fdesde);
                        fhasta = rs.getDate("FEC_HASTA");
                        indFacturacion = rs.getInt("IND_FACTURACION");
                        if (indFacturacion == 1) {
                            Assert.assertNotNull(fhasta);
                        } else {// Caso alta
                            Assert.assertNull(fhasta);
                        }

                    } else {
                        if (codSec.longValue() == 2) {
                            fdesde = rs.getDate("FEC_DESDE");
                            Assert.assertNotNull(fdesde);
                            fhasta = rs.getDate("FEC_HASTA");
                            Assert.assertNull(fhasta);
                            Assert.assertTrue(UtilsEnum.instance.equalsObject(fdesde, sdf.parse(FECHA_OPERACION)));
                            if (rs.getLong("COD_SERVICIO") == 3000) {
                                Assert.assertEquals(rs.getInt("IND_PRORRATEO"), 0);
                            }
                            entra = true;
                        } else {
                            Assert.assertFalse("CodSec mayor de lo esperado", true);
                        }
                    }
                    Assert.assertFalse(codSec.equals(3l));
                }
                rs.close();
                pstmt.close();
                Assert.assertTrue("Se esperaba codsec = 2 ", entra);
                entra = false;

                pstmt = conn
                        .prepareStatement(" SELECT a.COD_SERVICIO, a.COD_SEC, a.FEC_DESDE, a.FEC_HASTA, a.IND_PRORRATEO, s.IND_FACTURACION  FROM BI_ABONADOSERVICIO a, MK_SERVICIOS s  WHERE a.COD_SERVICIO =s.COD_SERVICIO  and a.COD_ABONADO = "
                                + COD_ABONADO + " ORDER BY COD_SEC ASC ");
                rs = pstmt.executeQuery();

                while (rs.next()) {
                    // id = rs.getLong("COD_ABONADO");
                    codSec = rs.getLong("COD_SEC");
                    Assert.assertNotNull(codSec);
                    if (codSec.longValue() == 1) {
                        fdesde = rs.getDate("FEC_DESDE");
                        Assert.assertNotNull(fdesde);
                        fhasta = rs.getDate("FEC_HASTA");
                        indFacturacion = rs.getInt("IND_FACTURACION");
                        if (indFacturacion == 1) {
                            Assert.assertNotNull(fhasta);
                        } else {// Caso alta
                            Assert.assertNull(fhasta);
                        }

                    } else {
                        if (codSec.longValue() == 2) {
                            entra = true;
                            fdesde = rs.getDate("FEC_DESDE");
                            Assert.assertNotNull(fdesde);
                            fhasta = rs.getDate("FEC_HASTA");
                            Assert.assertNull(fhasta);
                            Assert.assertTrue(UtilsEnum.instance.equalsObject(fdesde, sdf.parse(FECHA_OPERACION)));
                            if (rs.getLong("COD_SERVICIO") == 3000) { // ciclico
                                Assert.assertEquals(rs.getInt("IND_PRORRATEO"), 1);
                            }
                        } else {
                            Assert.assertFalse("CodSec mayor de lo esperado", true);
                        }
                    }
                    Assert.assertFalse(codSec.equals(3l));
                }

                Assert.assertTrue("Se esperaba codsec = 2 ", entra);
                entra = false;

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

        } catch (Exception ex) {
            ex.printStackTrace();
            Assert.assertTrue(false);
        }
    }

    /**
     * @param FECHA_OPERACION
     * @param COD_ABONADO
     * @param sdf
     */
    private void comprobarAbonado(String FECHA_OPERACION, long COD_ABONADO, int indActuacion) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_FECHA);
        try {
            conn = getDSource().getConnection();
            pstmt = conn.prepareStatement(" SELECT COD_SEC, FEC_DESDE, FEC_HASTA, IND_ACTUACION FROM BI_ABONADOS b  WHERE COD_ABONADO = "
                    + COD_ABONADO + " ORDER BY COD_SEC ASC ");
            rs = pstmt.executeQuery();
            Date fhasta = null, fdesde = null;
            Long codSec = null;

            while (rs.next()) {
                // id = rs.getLong("COD_ABONADO");
                codSec = rs.getLong("COD_SEC");
                Assert.assertNotNull(codSec);
                if (codSec.longValue() == 1) {
                    fdesde = rs.getDate("FEC_DESDE");
                    Assert.assertNotNull(fdesde);
                    fhasta = rs.getDate("FEC_HASTA");
                    Assert.assertNotNull(fhasta);

                } else {
                    if (codSec.longValue() == 2) {
                        fdesde = rs.getDate("FEC_DESDE");
                        Assert.assertNotNull(fdesde);
                        fhasta = rs.getDate("FEC_HASTA");
                        Assert.assertNull(fhasta);
                        Assert.assertTrue(UtilsEnum.instance.equalsObject(fdesde, sdf.parse(FECHA_OPERACION)));
                        Assert.assertEquals(rs.getInt("IND_ACTUACION"), indActuacion);
                    } else {
                        Assert.assertFalse("CodSec mayor de lo esperado", true);
                    }
                }
                Assert.assertFalse(codSec.equals(3l));
            }
            rs.close();
            pstmt.close();

            pstmt = conn.prepareStatement(" SELECT IND_FACTURADO FROM BI_CLIENTES WHERE COD_CLIENTE = " + COD_ABONADO
                    + " AND COD_CICLO = 1 AND FEC_DESDE <= to_date('" + FECHA_OPERACION + "','DD/MM/YYYY')" + " AND FEC_HASTA >= to_date('"
                    + FECHA_OPERACION + "','DD/MM/YYYY')");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                codSec = rs.getLong("IND_FACTURADO");
                Assert.assertNotNull(codSec);
                Assert.assertEquals(codSec.longValue(), 0l);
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
    }

}
