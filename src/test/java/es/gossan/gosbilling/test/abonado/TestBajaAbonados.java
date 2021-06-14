package es.gossan.gosbilling.test.abonado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.abonado.cc.business.AbonadoObsCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoServicioCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoObsCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoServicioCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.core.test.BasicTest;
import es.gossan.gosbilling.facturas.bi.business.IAbonadosBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IAbonadosServicioBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IndicadorActuacion;
import es.gossan.gosbilling.facturas.bi.dto.AbonadosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.AbonadosServicioBIDTO;
import es.gossan.gosbilling.ge.dto.MotivosOperGEDTO;

public class TestBajaAbonados extends BasicTest {

    private static final String FORMATO_FECHA = "dd/MM/yyyy";
    private static final String FEC_BAJA = "19/03/2014";
    private static final String COD_PAQUETE = "1";
    private static final String COD_PLANTARIF = "null";
    private static final String FEC_INSTALL = "05/12/2013";
    private static final String FEC_HASTA = "01/03/2014";
    private static final String FEC_HASTA_SUPERIOR = "10/07/2014";

    @Autowired(required = true)
    private IAbonadosCCBusiness abonadosCCBusiness;

    @Autowired(required = true)
    private IAbonadosBIBusiness abonadosBIBusiness;

    @Autowired(required = true)
    private IAbonadosServicioBIBusiness abonadosServicioBIBusiness;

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
            prepareDataSetTest005(con);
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
    private void prepareDataSetTest001(Connection con) throws SQLException {
        PreparedStatement preparedStatement = null;
        String insertTableSQL = "";

        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (100,1,2,'INT4MB'," + COD_DIRECCION + ",to_date('02/12/2013','DD/MM/YYYY'),null,to_date('" + FEC_INSTALL
                + "','DD/MM/YYYY'),to_date('" + FEC_INSTALL + "','DD/MM/YYYY'),null," + COD_PAQUETE + ",null," + COD_PLANTARIF
                + ",null,null,null,0,0,null,1,1,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO cc_abonado_servicio "
                + " (COD_SEC,COD_ABONADO,COD_SERVICIO,FEC_DESDE,FEC_HASTA,IMP_PRECIO,NUM_CICLOS_FACT,NUM_CICLOS_APLICAR,IND_FACTURABLE,COD_EMPRESA,IND_PRORRATEO,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_ARTICULOS,NUM_CICLOS_APLICAR_SERVICIO,TXT_CONCEPTO,FEC_BAJA) VALUES"
                + " (1,100,2,to_date('" + FEC_INSTALL + "','DD/MM/YYYY'),null,5,1,null,1,null,1,null,null,null,null,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO cc_abonado_servicio "
                + " (COD_SEC,COD_ABONADO,COD_SERVICIO,FEC_DESDE,FEC_HASTA,IMP_PRECIO,NUM_CICLOS_FACT,NUM_CICLOS_APLICAR,IND_FACTURABLE,COD_EMPRESA,IND_PRORRATEO,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_ARTICULOS,NUM_CICLOS_APLICAR_SERVICIO,TXT_CONCEPTO,FEC_BAJA) VALUES"
                + " (1,100,3,to_date('" + FEC_INSTALL + "','DD/MM/YYYY'),null,15,1,null,1,null,1,null,null,null,null,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,FEC_DESDE,FEC_HASTA,TXT_TERMINAL,COD_PATRONTASABLE,COD_PAQUETESERVICIO,COD_AGRUPACIONDESCUENTOS,NUM_FACTINTERNO,COD_EMPRESA,IND_ACTUACION,COD_PATRONTASABLE_DESCUENTO,COD_CICLO,COD_PERIODO_FACTURADO,COD_PREPAGO,NUM_MINUTOSLIBRES,COD_CTAFACTURABLE) VALUES"
                + " (100,1,2,to_date('02/12/2013','DD/MM/YYYY'),null,'INT4MB'," + COD_PLANTARIF + "," + COD_PAQUETE
                + ",null,null,null,0,null,1,null,0,null,1)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOSERVICIO "
                + " (COD_ABONADO,COD_SEC,COD_SERVICIO,FEC_DESDE,FEC_HASTA,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_EMPRESA,IMP_SERVICIO,NUM_CICLOS_APLICAR_SERVICIO,IND_PRORRATEO) VALUES"
                + " (100,1,2,to_date('" + FEC_INSTALL + "','DD/MM/YYYY'),null,1,1,null,5,null,0)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOSERVICIO "
                + " (COD_ABONADO,COD_SEC,COD_SERVICIO,FEC_DESDE,FEC_HASTA,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_EMPRESA,IMP_SERVICIO,NUM_CICLOS_APLICAR_SERVICIO,IND_PRORRATEO) VALUES"
                + " (100,1,3,to_date('" + FEC_INSTALL + "','DD/MM/YYYY'),null,1,1,null,15,null,0)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();
    }

    /**
     * @param con
     * @throws SQLException
     */
    private void prepareDataSetTest002(Connection con) throws SQLException {
        PreparedStatement preparedStatement = null;
        String insertTableSQL = "";

        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (200,1,2,'INT4MB'," + COD_DIRECCION + ",to_date('02/12/2013','DD/MM/YYYY'),null,to_date('" + FEC_INSTALL
                + "','DD/MM/YYYY'),to_date('" + FEC_INSTALL + "','DD/MM/YYYY'),null," + COD_PAQUETE + ",null," + COD_PLANTARIF
                + ",null,null,null,0,0,null,1,1,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO cc_abonado_servicio "
                + " (COD_SEC,COD_ABONADO,COD_SERVICIO,FEC_DESDE,FEC_HASTA,IMP_PRECIO,NUM_CICLOS_FACT,NUM_CICLOS_APLICAR,IND_FACTURABLE,COD_EMPRESA,IND_PRORRATEO,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_ARTICULOS,NUM_CICLOS_APLICAR_SERVICIO,TXT_CONCEPTO,FEC_BAJA) VALUES"
                + " (1,200,2,to_date('" + FEC_INSTALL + "','DD/MM/YYYY'),to_date('" + FEC_HASTA
                + "','DD/MM/YYYY'),5,1,null,1,null,1,null,null,null,null,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,FEC_DESDE,FEC_HASTA,TXT_TERMINAL,COD_PATRONTASABLE,COD_PAQUETESERVICIO,COD_AGRUPACIONDESCUENTOS,NUM_FACTINTERNO,COD_EMPRESA,IND_ACTUACION,COD_PATRONTASABLE_DESCUENTO,COD_CICLO,COD_PERIODO_FACTURADO,COD_PREPAGO,NUM_MINUTOSLIBRES,COD_CTAFACTURABLE) VALUES"
                + " (200,1,2,to_date('02/12/2013','DD/MM/YYYY'),null,'INT4MB'," + COD_PLANTARIF + "," + COD_PAQUETE
                + ",null,null,null,0,null,1,null,0,null,1)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOSERVICIO "
                + " (COD_ABONADO,COD_SEC,COD_SERVICIO,FEC_DESDE,FEC_HASTA,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_EMPRESA,IMP_SERVICIO,NUM_CICLOS_APLICAR_SERVICIO,IND_PRORRATEO) VALUES"
                + " (200,1,2,to_date('" + FEC_INSTALL + "','DD/MM/YYYY'),to_date('" + FEC_HASTA + "','DD/MM/YYYY'),1,1,null,5,null,0)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();
    }

    /**
     * @param con
     * @throws SQLException
     */
    private void prepareDataSetTest003(Connection con) throws SQLException {
        PreparedStatement preparedStatement = null;
        String insertTableSQL = "";

        String FEC_ALTA = "to_date('01/01/2010','DD/MM/YYYY')";

        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (300,1,2,'INT4MB'," + COD_DIRECCION + ",to_date('02/12/2013','DD/MM/YYYY'),null,null,to_date('" + FEC_INSTALL
                + "','DD/MM/YYYY'),null," + COD_PAQUETE + ",null," + COD_PLANTARIF + ",null,null,null,0,0,null,1,1,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO cc_abonado_servicio "
                + " (COD_SEC,COD_ABONADO,COD_SERVICIO,FEC_DESDE,FEC_HASTA,IMP_PRECIO,NUM_CICLOS_FACT,NUM_CICLOS_APLICAR,IND_FACTURABLE,COD_EMPRESA,IND_PRORRATEO,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_ARTICULOS,NUM_CICLOS_APLICAR_SERVICIO,TXT_CONCEPTO,FEC_BAJA) VALUES"
                + " (1,300,1,to_date('" + FEC_INSTALL + "','DD/MM/YYYY'),to_date('" + FEC_HASTA_SUPERIOR
                + "','DD/MM/YYYY'),5,1,null,1,null,1,null,null,null,null,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO cc_abonado_servicio "
                + " (COD_SEC,COD_ABONADO,COD_SERVICIO,FEC_DESDE,FEC_HASTA,IMP_PRECIO,NUM_CICLOS_FACT,NUM_CICLOS_APLICAR,IND_FACTURABLE,COD_EMPRESA,IND_PRORRATEO,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_ARTICULOS,NUM_CICLOS_APLICAR_SERVICIO,TXT_CONCEPTO,FEC_BAJA) VALUES"
                + " (1,300,2,to_date('" + FEC_INSTALL + "','DD/MM/YYYY'),to_date('" + FEC_HASTA
                + "','DD/MM/YYYY'),5,1,null,1,null,1,null,null,null,null,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO cc_abonado_servicio "
                + " (COD_SEC,COD_ABONADO,COD_SERVICIO,FEC_DESDE,FEC_HASTA,IMP_PRECIO,NUM_CICLOS_FACT,NUM_CICLOS_APLICAR,IND_FACTURABLE,COD_EMPRESA,IND_PRORRATEO,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_ARTICULOS,NUM_CICLOS_APLICAR_SERVICIO,TXT_CONCEPTO,FEC_BAJA) VALUES"
                + " (1,300,3,to_date('" + FEC_INSTALL + "','DD/MM/YYYY'),null,5,1,null,1,null,1,null,null,null,null,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO MK_SERVICIOS "
                + " (COD_SERVICIO, COD_PRODUCTO, FEC_DESDE, FEC_HASTA,IND_ACTIVO, IND_FACTURACION, IND_PROVISONABLE, TXT_CLASE_PROVISION, TXT_SERVICIO,COD_CONCEPTO_CARGO, COD_CONCEPTO_DESCUENTO, COD_CONCEPTO_DEV_DESCUENTO, COD_CONCEPTO_DEVOLUCION, COD_EMPRESA) "
                + " VALUES ( 1,1," + FEC_ALTA + ",null,1,0,1,'Clase','Servicio Ciclo',1,1,1,1,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO MK_SERVICIOS "
                + " (COD_SERVICIO, COD_PRODUCTO, FEC_DESDE, FEC_HASTA,IND_ACTIVO, IND_FACTURACION, IND_PROVISONABLE, TXT_CLASE_PROVISION, TXT_SERVICIO,COD_CONCEPTO_CARGO, COD_CONCEPTO_DESCUENTO, COD_CONCEPTO_DEV_DESCUENTO, COD_CONCEPTO_DEVOLUCION, COD_EMPRESA) "
                + " VALUES ( 2,1," + FEC_ALTA + ",null,1,0,1,'Clase','Servicio Ciclo',1,1,1,1,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO MK_SERVICIOS "
                + " (COD_SERVICIO, COD_PRODUCTO, FEC_DESDE, FEC_HASTA,IND_ACTIVO, IND_FACTURACION, IND_PROVISONABLE, TXT_CLASE_PROVISION, TXT_SERVICIO,COD_CONCEPTO_CARGO, COD_CONCEPTO_DESCUENTO, COD_CONCEPTO_DEV_DESCUENTO, COD_CONCEPTO_DEVOLUCION, COD_EMPRESA) "
                + " VALUES ( 3,1," + FEC_ALTA + ",null,1,0,1,'Clase','Servicio Ciclo',1,1,1,1,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();
    }

    /**
     * @param con
     * @throws SQLException
     */
    private void prepareDataSetTest004(Connection con) throws SQLException {
        PreparedStatement preparedStatement = null;
        String insertTableSQL = "";

        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (400,1,2,'INT4MB'," + COD_DIRECCION + ",to_date('02/12/2013','DD/MM/YYYY'),null,to_date('" + FEC_INSTALL
                + "','DD/MM/YYYY'),to_date('" + FEC_INSTALL + "','DD/MM/YYYY'),to_date('01/01/2014','DD/MM/YYYY')," + COD_PAQUETE + ",null,"
                + COD_PLANTARIF + ",null,null,null,0,0,null,1,1,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (400,2,2,'INT4MB'," + COD_DIRECCION + ",to_date('02/12/2013','DD/MM/YYYY'),null,to_date('" + FEC_INSTALL
                + "','DD/MM/YYYY'),to_date('01/01/2014','DD/MM/YYYY'),to_date('19/03/2014','DD/MM/YYYY')," + COD_PAQUETE + ",null," + COD_PLANTARIF
                + ",null,null,null,0,0,null,1,1,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (400,3,2,'INT4MB'," + COD_DIRECCION + ",to_date('02/12/2013','DD/MM/YYYY'),null,to_date('" + FEC_INSTALL
                + "','DD/MM/YYYY'),to_date('19/03/2014','DD/MM/YYYY'),null," + COD_PAQUETE + ",null," + COD_PLANTARIF
                + ",null,null,null,0,0,null,1,1,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,FEC_DESDE,FEC_HASTA,TXT_TERMINAL,COD_PATRONTASABLE,COD_PAQUETESERVICIO,COD_AGRUPACIONDESCUENTOS,NUM_FACTINTERNO,COD_EMPRESA,IND_ACTUACION,COD_PATRONTASABLE_DESCUENTO,COD_CICLO,COD_PERIODO_FACTURADO,COD_PREPAGO,NUM_MINUTOSLIBRES,COD_CTAFACTURABLE) VALUES"
                + " (400,1,2,to_date('02/12/2013','DD/MM/YYYY'),to_date('01/01/2014','DD/MM/YYYY'),'INT4MB'," + COD_PLANTARIF + "," + COD_PAQUETE
                + ",null,null,null,0,null,1,null,0,null,1)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,FEC_DESDE,FEC_HASTA,TXT_TERMINAL,COD_PATRONTASABLE,COD_PAQUETESERVICIO,COD_AGRUPACIONDESCUENTOS,NUM_FACTINTERNO,COD_EMPRESA,IND_ACTUACION,COD_PATRONTASABLE_DESCUENTO,COD_CICLO,COD_PERIODO_FACTURADO,COD_PREPAGO,NUM_MINUTOSLIBRES,COD_CTAFACTURABLE) VALUES"
                + " (400,2,2,to_date('01/01/2014','DD/MM/YYYY'),to_date('19/03/2014','DD/MM/YYYY'),'INT4MB'," + COD_PLANTARIF + "," + COD_PAQUETE
                + ",null,null,null,0,null,1,null,0,null,1)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,FEC_DESDE,FEC_HASTA,TXT_TERMINAL,COD_PATRONTASABLE,COD_PAQUETESERVICIO,COD_AGRUPACIONDESCUENTOS,NUM_FACTINTERNO,COD_EMPRESA,IND_ACTUACION,COD_PATRONTASABLE_DESCUENTO,COD_CICLO,COD_PERIODO_FACTURADO,COD_PREPAGO,NUM_MINUTOSLIBRES,COD_CTAFACTURABLE) VALUES"
                + " (400,3,2,to_date('19/03/2014','DD/MM/YYYY'),null,'INT4MB'," + COD_PLANTARIF + "," + COD_PAQUETE
                + ",null,null,null,0,null,1,null,0,null,1)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();
    }

    /**
     * @param con
     * @throws SQLException
     */
    private void prepareDataSetTest005(Connection con) throws SQLException {
        PreparedStatement preparedStatement = null;
        String insertTableSQL = "";

        insertTableSQL = " INSERT INTO CC_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,TXT_TERMINAL,COD_DIRECCION,FEC_ALTA,FEC_BAJA,FEC_INSTALACION,FEC_DESDE,FEC_HASTA,COD_PAQUETE,COD_AGRUPACIONDESCUENTO,COD_PLANTARIFARIO,COD_DESCUENTOTARIFARIO,TXT_OBSERVACIONES,COD_EMPRESA,COD_PREPAGO,IND_SNMP,TXT_ALIAS,COD_CICLO,COD_CTAFACTURABLE,NUM_MINUTOSLIBRES,COD_TECNOLOGIA) VALUES"
                + " (500,1,2,'INT4MB'," + COD_DIRECCION + ",to_date('02/12/2013','DD/MM/YYYY'),null,to_date('" + FEC_INSTALL
                + "','DD/MM/YYYY'),to_date('" + FEC_INSTALL + "','DD/MM/YYYY'),null," + COD_PAQUETE + ",null," + COD_PLANTARIF
                + ",null,null,null,0,0,null,1,1,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO cc_abonado_servicio "
                + " (COD_SEC,COD_ABONADO,COD_SERVICIO,FEC_DESDE,FEC_HASTA,IMP_PRECIO,NUM_CICLOS_FACT,NUM_CICLOS_APLICAR,IND_FACTURABLE,COD_EMPRESA,IND_PRORRATEO,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_ARTICULOS,NUM_CICLOS_APLICAR_SERVICIO,TXT_CONCEPTO,FEC_BAJA) VALUES"
                + " (1,500,2,to_date('" + FEC_INSTALL + "','DD/MM/YYYY'),to_date('" + FEC_HASTA
                + "','DD/MM/YYYY'),5,1,null,1,null,1,null,null,null,null,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        // serv 1
        insertTableSQL = " INSERT INTO cc_abonado_servicio "
                + " (COD_SEC,COD_ABONADO,COD_SERVICIO,FEC_DESDE,FEC_HASTA,IMP_PRECIO,NUM_CICLOS_FACT,NUM_CICLOS_APLICAR,IND_FACTURABLE,COD_EMPRESA,IND_PRORRATEO,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_ARTICULOS,NUM_CICLOS_APLICAR_SERVICIO,TXT_CONCEPTO,FEC_BAJA) VALUES"
                + " (2,500,2,to_date('" + FEC_HASTA
                + "','DD/MM/YYYY'),to_date('20/03/2014','DD/MM/YYYY'),5,1,null,1,null,1,null,null,null,null,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO cc_abonado_servicio "
                + " (COD_SEC,COD_ABONADO,COD_SERVICIO,FEC_DESDE,FEC_HASTA,IMP_PRECIO,NUM_CICLOS_FACT,NUM_CICLOS_APLICAR,IND_FACTURABLE,COD_EMPRESA,IND_PRORRATEO,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_ARTICULOS,NUM_CICLOS_APLICAR_SERVICIO,TXT_CONCEPTO,FEC_BAJA) VALUES"
                + " (3,500,2,to_date('20/03/2014','DD/MM/YYYY'),null,5,1,null,1,null,1,null,null,null,null,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO cc_abonado_servicio "
                + " (COD_SEC,COD_ABONADO,COD_SERVICIO,FEC_DESDE,FEC_HASTA,IMP_PRECIO,NUM_CICLOS_FACT,NUM_CICLOS_APLICAR,IND_FACTURABLE,COD_EMPRESA,IND_PRORRATEO,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_ARTICULOS,NUM_CICLOS_APLICAR_SERVICIO,TXT_CONCEPTO,FEC_BAJA) VALUES"
                + " (1,500,3,to_date('" + FEC_HASTA
                + "','DD/MM/YYYY'),to_date('19/03/2014','DD/MM/YYYY'),5,1,null,1,null,1,null,null,null,null,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        // serv 2 Corta y empieza el mismo día de la baja
        insertTableSQL = " INSERT INTO cc_abonado_servicio "
                + " (COD_SEC,COD_ABONADO,COD_SERVICIO,FEC_DESDE,FEC_HASTA,IMP_PRECIO,NUM_CICLOS_FACT,NUM_CICLOS_APLICAR,IND_FACTURABLE,COD_EMPRESA,IND_PRORRATEO,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_ARTICULOS,NUM_CICLOS_APLICAR_SERVICIO,TXT_CONCEPTO,FEC_BAJA) VALUES"
                + " (2,500,3,to_date('19/03/2014','DD/MM/YYYY'),null,5,1,null,1,null,1,null,null,null,null,null,null)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOS "
                + " (COD_ABONADO,COD_SEC,COD_CLIENTE,FEC_DESDE,FEC_HASTA,TXT_TERMINAL,COD_PATRONTASABLE,COD_PAQUETESERVICIO,COD_AGRUPACIONDESCUENTOS,NUM_FACTINTERNO,COD_EMPRESA,IND_ACTUACION,COD_PATRONTASABLE_DESCUENTO,COD_CICLO,COD_PERIODO_FACTURADO,COD_PREPAGO,NUM_MINUTOSLIBRES,COD_CTAFACTURABLE) VALUES"
                + " (500,1,2,to_date('02/12/2013','DD/MM/YYYY'),null,'INT4MB'," + COD_PLANTARIF + "," + COD_PAQUETE
                + ",null,null,null,0,null,1,null,0,null,1)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        // serv 1
        insertTableSQL = " INSERT INTO BI_ABONADOSERVICIO "
                + " (COD_ABONADO,COD_SEC,COD_SERVICIO,FEC_DESDE,FEC_HASTA,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_EMPRESA,IMP_SERVICIO,NUM_CICLOS_APLICAR_SERVICIO,IND_PRORRATEO) VALUES"
                + " (500,1,2,to_date('" + FEC_INSTALL + "','DD/MM/YYYY'),to_date('" + FEC_HASTA + "','DD/MM/YYYY'),1,1,null,5,null,0)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOSERVICIO "
                + " (COD_ABONADO,COD_SEC,COD_SERVICIO,FEC_DESDE,FEC_HASTA,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_EMPRESA,IMP_SERVICIO,NUM_CICLOS_APLICAR_SERVICIO,IND_PRORRATEO) VALUES"
                + " (500,2,2,to_date('" + FEC_HASTA + "','DD/MM/YYYY'),to_date('20/03/2014','DD/MM/YYYY'),1,1,null,5,null,0)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOSERVICIO "
                + " (COD_ABONADO,COD_SEC,COD_SERVICIO,FEC_DESDE,FEC_HASTA,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_EMPRESA,IMP_SERVICIO,NUM_CICLOS_APLICAR_SERVICIO,IND_PRORRATEO) VALUES"
                + " (500,3,2,to_date('20/03/2014','DD/MM/YYYY'),null,1,1,null,5,null,0)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        // serv 2 Corta y empieza el mismo día de la baja
        insertTableSQL = " INSERT INTO BI_ABONADOSERVICIO "
                + " (COD_ABONADO,COD_SEC,COD_SERVICIO,FEC_DESDE,FEC_HASTA,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_EMPRESA,IMP_SERVICIO,NUM_CICLOS_APLICAR_SERVICIO,IND_PRORRATEO) VALUES"
                + " (500,1,2,to_date('" + FEC_HASTA + "','DD/MM/YYYY'),to_date('19/03/2014','DD/MM/YYYY'),1,1,null,5,null,0)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();

        insertTableSQL = " INSERT INTO BI_ABONADOSERVICIO "
                + " (COD_ABONADO,COD_SEC,COD_SERVICIO,FEC_DESDE,FEC_HASTA,NUM_CONTADOR_DESC,NUM_CONTADOR_ORIG,COD_EMPRESA,IMP_SERVICIO,NUM_CICLOS_APLICAR_SERVICIO,IND_PRORRATEO) VALUES"
                + " (500,2,2,to_date('19/03/2014','DD/MM/YYYY'),null,1,1,null,5,null,0)";
        preparedStatement = con.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();
    }

    /**
     * 
     private void verRegistros(String codAbonado, String tabla) { Connection conn = null; PreparedStatement pstmt = null; ResultSet rs = null; try {
     * conn = getDSource().getConnection(); pstmt = conn.prepareStatement("select * from " + tabla + " where cod_abonado = " + codAbonado); rs =
     * pstmt.executeQuery(); Date fhasta = null, fdesde = null; Long id, codSec = null;
     * 
     * while (rs.next()) { id = rs.getLong("COD_ABONADO"); codSec = rs.getLong("COD_SEC"); fdesde = rs.getDate("FEC_DESDE"); fhasta =
     * rs.getDate("FEC_HASTA"); System.out.println("VALUE: " + String.valueOf(id) + ", sec:" + String.valueOf(codSec) + ", fdesde:" +
     * String.valueOf(fdesde) + ", fhasta:" + String.valueOf(fhasta)); } rs.close(); } catch (Exception ex) { ex.printStackTrace(); } finally { if (rs
     * != null) { try { rs.close(); } catch (SQLException e) { // TODO Auto-generated catch block e.printStackTrace(); } } if (pstmt != null) { try {
     * pstmt.close(); } catch (SQLException e) { // TODO Auto-generated catch block e.printStackTrace(); } } if (conn != null) { try { conn.close(); }
     * catch (SQLException e) { // TODO Auto-generated catch block e.printStackTrace(); } } } }
     */

    @Test
    public void t001Baja() {
        try {
            long COD_ABONADO = 100l;
            AbonadosCCDTO abonado = new AbonadosCCDTO(COD_ABONADO);
            abonado = abonadosCCBusiness.findById(abonado);
            abonado.setAbonadoObs(new AbonadoObsCCDTO());
            abonado.getAbonadoObs().setAbonado(abonado);
            abonado.setAbonadoObs(new AbonadoObsCCDTO());
            abonado.getAbonadoObs().setAbonado(abonado);
            abonado.getAbonadoObs().setMotivo(new MotivosOperGEDTO());
            abonado.getAbonadoObs().getMotivo().setId(1l);
            abonado.getAbonadoObs().setCodSec(null); // se calcula sólo
            abonado.getAbonadoObs().setFecOperacion(null);
            abonado.getAbonadoObs().setTxtOperacion(AbonadoObsCCBusiness.OPERACIONES.BAJA.name());
            abonado.getAbonadoObs().setTxtObservacion("Observaciones");
            abonado.setFecBaja(new SimpleDateFormat(FORMATO_FECHA).parse(FEC_BAJA));

            abonadosCCBusiness.bajaAbonado(abonado);

            // verificamos que los registros están de baja
            Date fbaja = new SimpleDateFormat(FORMATO_FECHA).parse(FEC_BAJA);
            AbonadosBIDTO abbi = new AbonadosBIDTO();
            abbi.setId(COD_ABONADO);
            abbi = abonadosBIBusiness.findById(abbi);
            Assert.assertNotNull(abbi.getIndActuacion());
            Assert.assertEquals(abbi.getIndActuacion().intValue(), IndicadorActuacion.BAJA_ABONADO.getValue());
            Assert.assertNotNull(abbi.getFecHasta());
            Assert.assertTrue(UtilsEnum.instance.compararFechas(fbaja, abbi.getFecHasta()) >= 0);
            abbi = null;

            AbonadosServicioBIDTO abserv = new AbonadosServicioBIDTO();
            abserv.setCodAbonado(COD_ABONADO);
            List<AbonadosServicioBIDTO> labs = abonadosServicioBIBusiness.find(abserv);
            abserv = null;
            if (labs != null) {
                for (AbonadosServicioBIDTO s : labs) {
                    Assert.assertNotNull(s.getFecHasta());
                    Assert.assertTrue(UtilsEnum.instance.compararFechas(fbaja, s.getFecHasta()) >= 0);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            Assert.assertTrue(false);
        }
    }

    @Test
    public void t002Baja() {
        try {
            long COD_ABONADO = 200l;
            AbonadosCCDTO abonado = new AbonadosCCDTO(COD_ABONADO);
            abonado = abonadosCCBusiness.findById(abonado);
            abonado.setAbonadoObs(new AbonadoObsCCDTO());
            abonado.getAbonadoObs().setAbonado(abonado);
            abonado.setAbonadoObs(new AbonadoObsCCDTO());
            abonado.getAbonadoObs().setAbonado(abonado);
            abonado.getAbonadoObs().setMotivo(new MotivosOperGEDTO());
            abonado.getAbonadoObs().getMotivo().setId(1l);
            abonado.getAbonadoObs().setCodSec(null); // se calcula sólo
            abonado.getAbonadoObs().setFecOperacion(null);
            abonado.getAbonadoObs().setTxtOperacion(AbonadoObsCCBusiness.OPERACIONES.BAJA.name());
            abonado.getAbonadoObs().setTxtObservacion("Observaciones");
            abonado.setFecBaja(new SimpleDateFormat(FORMATO_FECHA).parse(FEC_BAJA));

            abonadosCCBusiness.bajaAbonado(abonado);

            // verificamos que los registros están de baja
            Date fbaja = (new SimpleDateFormat(FORMATO_FECHA)).parse(FEC_BAJA);
            AbonadosBIDTO abbi = new AbonadosBIDTO();
            abbi.setId(COD_ABONADO);
            abbi = abonadosBIBusiness.findById(abbi);
            Assert.assertNotNull(abbi.getIndActuacion());
            Assert.assertEquals(abbi.getIndActuacion().intValue(), IndicadorActuacion.BAJA_ABONADO.getValue());
            Assert.assertNotNull(abbi.getFecHasta());
            Assert.assertTrue(UtilsEnum.instance.compararFechas(fbaja, abbi.getFecHasta()) >= 0);
            abbi = null;

            AbonadosServicioBIDTO abserv = new AbonadosServicioBIDTO();
            abserv.setCodAbonado(COD_ABONADO);
            List<AbonadosServicioBIDTO> labs = abonadosServicioBIBusiness.find(abserv);
            abserv = null;
            if (labs != null) {
                for (AbonadosServicioBIDTO s : labs) {
                    Assert.assertNotNull(s.getFecHasta());
                    Assert.assertFalse(UtilsEnum.instance.compararFechas(fbaja, s.getFecHasta()) == 0);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            Assert.assertTrue(false);
        }
    }

    // Abonado q no esta bi
    @Test
    public void t003Baja() {
        try {
            long COD_ABONADO = 300l;
            AbonadosCCDTO abonado = new AbonadosCCDTO(COD_ABONADO);
            abonado = abonadosCCBusiness.findById(abonado);
            abonado.setAbonadoObs(new AbonadoObsCCDTO());
            abonado.getAbonadoObs().setAbonado(abonado);
            abonado.setAbonadoObs(new AbonadoObsCCDTO());
            abonado.getAbonadoObs().setAbonado(abonado);
            abonado.getAbonadoObs().setMotivo(new MotivosOperGEDTO());
            abonado.getAbonadoObs().getMotivo().setId(1l);
            abonado.getAbonadoObs().setCodSec(null); // se calcula sólo
            abonado.getAbonadoObs().setFecOperacion(null);
            abonado.getAbonadoObs().setTxtOperacion(AbonadoObsCCBusiness.OPERACIONES.BAJA.name());
            abonado.getAbonadoObs().setTxtObservacion("Observaciones");
            abonado.setFecBaja(new SimpleDateFormat(FORMATO_FECHA).parse(FEC_BAJA));

            abonadosCCBusiness.bajaAbonado(abonado);

            abonado = abonadosCCBusiness.findById(abonado);
            Assert.assertNotNull(abonado);
            Assert.assertNotNull(abonado.getFecHasta());
            Assert.assertNotNull(abonado.getFecBaja());
            Assert.assertEquals(abonado.getFecHasta(), (new SimpleDateFormat(FORMATO_FECHA)).parse(FEC_BAJA));
            Assert.assertNull(abonado.getFecInstalacion());
            AbonadoServicioCCDTO fabs = new AbonadoServicioCCDTO();
            fabs.setAbonado(abonado);
            List<AbonadoServicioCCDTO> serv = abonadoServicioCCBusiness.find(fabs);
            Assert.assertNotNull(serv);
            Assert.assertTrue(!serv.isEmpty());
            for (AbonadoServicioCCDTO item : serv) {
                Assert.assertNotNull(item.getFecHasta());
                Assert.assertTrue(UtilsEnum.instance.compararFechas(item.getFecHasta(), new SimpleDateFormat(FORMATO_FECHA).parse(FEC_BAJA)) <= 0);
                if (UtilsEnum.instance.compararFechas(item.getFecHasta(), new SimpleDateFormat(FORMATO_FECHA).parse(FEC_BAJA)) < 0) {
                    Assert.assertNull(item.getFecBaja()); // no se toca el registro
                } else {
                    Assert.assertNotNull(item.getFecBaja());
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            Assert.assertTrue(false);
        }
    }

    // historico de abonado sin servicios
    // Abonado en bi sin opcionales con multiples históricos
    @Test
    public void t004Baja() {
        try {
            long COD_ABONADO = 400l;

            // System.out.println("DATOS PREVIOS \n....");
            // verRegistros("400", "BI_ABONADOS");
            AbonadosCCDTO abonado = new AbonadosCCDTO(COD_ABONADO);
            abonado = abonadosCCBusiness.findById(abonado);
            abonado.setAbonadoObs(new AbonadoObsCCDTO());
            abonado.getAbonadoObs().setAbonado(abonado);
            abonado.setAbonadoObs(new AbonadoObsCCDTO());
            abonado.getAbonadoObs().setAbonado(abonado);
            abonado.getAbonadoObs().setMotivo(new MotivosOperGEDTO());
            abonado.getAbonadoObs().getMotivo().setId(1l);
            abonado.getAbonadoObs().setCodSec(null); // se calcula sólo
            abonado.getAbonadoObs().setFecOperacion(null);
            abonado.getAbonadoObs().setTxtOperacion(AbonadoObsCCBusiness.OPERACIONES.BAJA.name());
            abonado.getAbonadoObs().setTxtObservacion("Observaciones");
            abonado.setFecBaja(new SimpleDateFormat(FORMATO_FECHA).parse(FEC_BAJA));

            abonadosCCBusiness.bajaAbonado(abonado);

            // validamos que todo esté correcto en cc.
            Connection conn = null;
            PreparedStatement pstmt = null;
            ResultSet rs = null;
            try {
                conn = getDSource().getConnection();
                pstmt = conn.prepareStatement("select * from CC_ABONADOS where cod_abonado = 400");
                rs = pstmt.executeQuery();
                Date fhasta = null, fdesde = null;
                Long codSec = null;

                while (rs.next()) {
                    // id = rs.getLong("COD_ABONADO");
                    codSec = rs.getLong("COD_SEC");
                    Assert.assertFalse(codSec.equals(3l));

                    fdesde = rs.getDate("FEC_DESDE");
                    Assert.assertNotNull(fdesde);
                    fhasta = rs.getDate("FEC_HASTA");
                    Assert.assertNotNull(fhasta);
                    Assert.assertTrue(UtilsEnum.instance.compararFechas(fhasta, new SimpleDateFormat(FORMATO_FECHA).parse(FEC_BAJA)) <= 0);
                    // System.out.println("VALUE: " + String.valueOf(id) + ", sec:" + String.valueOf(codSec) + ", fdesde:" + String.valueOf(fdesde) +
                    // ", fhasta:" + String.valueOf(fhasta));
                }
                rs.close();
                rs = null;

                // System.out.println("BI_MODIFICADOS...");
                // verRegistros("400", "BI_ABONADOS");
                pstmt = conn.prepareStatement("select * from BI_ABONADOS where cod_abonado = 400 order by cod_sec DESC");
                rs = pstmt.executeQuery();

                boolean check = false;
                while (rs.next()) {
                    if (!check) {
                        Assert.assertTrue(rs.getInt("IND_ACTUACION") == 2);
                        check = true;
                    }
                    codSec = rs.getLong("COD_SEC");
                    Assert.assertFalse(codSec.equals(3));

                    fdesde = rs.getDate("FEC_DESDE");
                    Assert.assertNotNull(fdesde);
                    fhasta = rs.getDate("FEC_HASTA");
                    Assert.assertNotNull(fhasta);
                    Assert.assertTrue(UtilsEnum.instance.compararFechas(fhasta, new SimpleDateFormat(FORMATO_FECHA).parse(FEC_BAJA)) <= 0);
                }
                rs.close();
                rs = null;
            } catch (Exception ex) {
                ex.printStackTrace();
            } finally {
                if (rs != null)
                    rs.close();
                if (pstmt != null)
                    pstmt.close();
                conn.close();
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            Assert.assertTrue(false);
        }
    }

    // historico de abonado sin servicios
    // Abonado en bi sin opcionales con multiples históricos
    @Test
    public void t005Baja() {
        try {
            long COD_ABONADO = 500l;

            // System.out.println("__TEST 5 : DATOS PREVIOS \n....");
            // verRegistros("500", "BI_ABONADOS");
            AbonadosCCDTO abonado = new AbonadosCCDTO(COD_ABONADO);
            abonado = abonadosCCBusiness.findById(abonado);
            abonado.setAbonadoObs(new AbonadoObsCCDTO());
            abonado.getAbonadoObs().setAbonado(abonado);
            abonado.setAbonadoObs(new AbonadoObsCCDTO());
            abonado.getAbonadoObs().setAbonado(abonado);
            abonado.getAbonadoObs().setMotivo(new MotivosOperGEDTO());
            abonado.getAbonadoObs().getMotivo().setId(1l);
            abonado.getAbonadoObs().setCodSec(null); // se calcula sólo
            abonado.getAbonadoObs().setFecOperacion(null);
            abonado.getAbonadoObs().setTxtOperacion(AbonadoObsCCBusiness.OPERACIONES.BAJA.name());
            abonado.getAbonadoObs().setTxtObservacion("Observaciones");
            abonado.setFecBaja(new SimpleDateFormat(FORMATO_FECHA).parse(FEC_BAJA));

            abonadosCCBusiness.bajaAbonado(abonado);

            // validamos que todo esté correcto en cc.
            Connection conn = null;
            PreparedStatement pstmt = null;
            ResultSet rs = null;
            try {
                conn = getDSource().getConnection();
                // Verificar abonados cc
                pstmt = conn.prepareStatement("select * from CC_ABONADOS where cod_abonado = " + String.valueOf(COD_ABONADO));
                rs = pstmt.executeQuery();
                Date fhasta = null, fdesde = null;
                Long id, codSec = null;

                while (rs.next()) {
                    id = rs.getLong("COD_ABONADO");
                    codSec = rs.getLong("COD_SEC");
                    Assert.assertFalse(codSec.equals(3l));

                    fdesde = rs.getDate("FEC_DESDE");
                    Assert.assertNotNull(fdesde);
                    fhasta = rs.getDate("FEC_HASTA");
                    Assert.assertNotNull(fhasta);
                    Assert.assertTrue(UtilsEnum.instance.compararFechas(fhasta, new SimpleDateFormat(FORMATO_FECHA).parse(FEC_BAJA)) <= 0);
                    // System.out.println("ABONADO_VALUE: " + String.valueOf(id) + ", sec:" + String.valueOf(codSec) + ", fdesde:" +
                    // String.valueOf(fdesde) + ", fhasta:" + String.valueOf(fhasta));
                }
                rs.close();
                pstmt.close();
                rs = null;
                pstmt = null;

                // verificar servicios cc
                pstmt = conn.prepareStatement("select * from CC_ABONADO_SERVICIO where cod_abonado = " + String.valueOf(COD_ABONADO));
                rs = pstmt.executeQuery();

                while (rs.next()) {
                    id = rs.getLong("COD_SERVICIO");
                    Assert.assertNotNull(id);
                    if (id.longValue() == 3) {
                        codSec = rs.getLong("COD_SEC");
                        Assert.assertFalse(codSec.equals(2l));
                    } else {
                        codSec = rs.getLong("COD_SEC");
                        Assert.assertFalse(codSec.equals(3l));
                    }

                    fdesde = rs.getDate("FEC_DESDE");
                    Assert.assertNotNull(fdesde);
                    fhasta = rs.getDate("FEC_HASTA");
                    Assert.assertNotNull(fhasta);
                    Assert.assertTrue(UtilsEnum.instance.compararFechas(fhasta, new SimpleDateFormat(FORMATO_FECHA).parse(FEC_BAJA)) <= 0);
                    // System.out.println("SERVICIO_VALUE: " + String.valueOf(id) + ", sec:" + String.valueOf(codSec) + ", fdesde:" +
                    // String.valueOf(fdesde) + ", fhasta:" + String.valueOf(fhasta));
                }
                rs.close();
                pstmt.close();
                rs = null;
                pstmt = null;

                // System.out.println("MODIFIC EN BI....");
                // verRegistros(String.valueOf(COD_ABONADO), "BI_ABONADOS");
                pstmt = conn.prepareStatement("select * from BI_ABONADOS where cod_abonado = " + String.valueOf(COD_ABONADO)
                        + " order by cod_sec DESC");
                rs = pstmt.executeQuery();

                boolean check = false;
                while (rs.next()) {
                    if (!check) {
                        Assert.assertTrue(rs.getInt("IND_ACTUACION") == 2);
                        check = true;
                    }
                    codSec = rs.getLong("COD_SEC");
                    Assert.assertFalse(codSec.equals(3));

                    fdesde = rs.getDate("FEC_DESDE");
                    Assert.assertNotNull(fdesde);
                    fhasta = rs.getDate("FEC_HASTA");
                    Assert.assertNotNull(fhasta);
                    Assert.assertTrue(UtilsEnum.instance.compararFechas(fhasta, new SimpleDateFormat(FORMATO_FECHA).parse(FEC_BAJA)) <= 0);
                }
                rs.close();
                pstmt.close();
                rs = null;
                pstmt = null;

                // verificar servicios cc
                pstmt = conn.prepareStatement("select * from CC_ABONADO_SERVICIO where cod_abonado = " + String.valueOf(COD_ABONADO));
                rs = pstmt.executeQuery();

                while (rs.next()) {
                    id = rs.getLong("COD_SERVICIO");
                    Assert.assertNotNull(id);
                    if (id.longValue() == 3) {
                        codSec = rs.getLong("COD_SEC");
                        Assert.assertFalse(codSec.equals(2l));
                    } else {
                        codSec = rs.getLong("COD_SEC");
                        Assert.assertFalse(codSec.equals(3l));
                    }

                    fdesde = rs.getDate("FEC_DESDE");
                    Assert.assertNotNull(fdesde);
                    fhasta = rs.getDate("FEC_HASTA");
                    Assert.assertNotNull(fhasta);
                    Assert.assertTrue(UtilsEnum.instance.compararFechas(fhasta, new SimpleDateFormat(FORMATO_FECHA).parse(FEC_BAJA)) <= 0);
                    // System.out.println("SERVICIO_VALUE: " + String.valueOf(id) + ", sec:" + String.valueOf(codSec) + ", fdesde:" +
                    // String.valueOf(fdesde) + ", fhasta:" + String.valueOf(fhasta));
                }
                rs.close();
                pstmt.close();
                rs = null;
                pstmt = null;
            } catch (Exception ex) {
                ex.printStackTrace();
            } finally {
                if (rs != null && !rs.isClosed())
                    rs.close();
                if (pstmt != null && !pstmt.isClosed())
                    pstmt.close();
                conn.close();
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            Assert.assertTrue(false);
        }
    }
    // Test multiples versiones abonado servicio.

}
