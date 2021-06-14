package es.gossan.gosbilling.facturas.bi.test;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Arrays;

import junit.framework.Assert;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.core.utils.GosSystemEnum;
import es.gossan.gosbilling.process.business.IProcessBusiness;
import es.gossan.gosbilling.process.business.ProcessBusiness;
import es.gossan.gosbilling.process.dto.ProcessDTO;
import es.gossan.gosbilling.process.dto.STRegCargos;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestProcess {

    private static final int SOCKET_RECIVE = 10;
    private static final Logger logger = Logger.getLogger(TestProcess.class);
    @Autowired(required = true)
    private IProcessBusiness processBusiness;

    @Before
    public void init() {
        Thread th = new Thread() {
            public void run() {
                try {

                    ServerSocket skServidor = new ServerSocket(Integer.parseInt(GosSystemEnum.instance.value(GosSystemEnum.PROCESS_PORT)));
                    logger.info("Escucho el puerto " + Integer.parseInt(GosSystemEnum.instance.value(GosSystemEnum.PROCESS_PORT)));

                    for (;;) {
                        Socket skCliente = skServidor.accept();

                        DataInputStream data = new DataInputStream(skCliente.getInputStream());
                        StringBuilder sbuild = new StringBuilder();
                        try {
                            String lectura = null;
                            for (int contador = 0; contador < ProcessBusiness.PARAMETROS_ENVIAR_FACTURAS + 2;) {// despes de los param hace
                                lectura = data.readUTF();
                                sbuild.append(lectura);
                                if (!StringUtils.isBlank(lectura)) {
                                    contador++;
                                } else {
                                    if (contador >= ProcessBusiness.PARAMETROS_ENVIAR_FACTURAS) {
                                        contador++;
                                    }
                                }
                            }
                        } catch (EOFException eof) {
                            logger.info(sbuild.toString());
                        }
                        logger.info("############################################ VALORES RECIBIDOS ############################################");
                        logger.info(sbuild.toString());
                        logger.info("############################################ ----------------- ############################################");

                        DataOutputStream flujo = new DataOutputStream(skCliente.getOutputStream());
                        flujo.writeInt(3);
                        flujo.write((String.valueOf(SOCKET_RECIVE) + "\0").getBytes());
                        flujo.write("\0".getBytes());
                        flujo.flush();
                        logger.info("######> Fin escritura------------");
                        flujo.close();
                        skCliente.close();
                        break;
                    }
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                }
            }
        };

        th.start();
    }

    @Test
    public void t01EnviarFacturas() {
        long id = -1;
        try {
            ProcessDTO pdto = new ProcessDTO();

            pdto.setUser(GosSystemEnum.instance.value(GosSystemEnum.PROCESS_USER));
            pdto.setPasswd(GosSystemEnum.instance.value(GosSystemEnum.PROCESS_PASSWD));
            pdto.setPort(Integer.parseInt(GosSystemEnum.instance.value(GosSystemEnum.PROCESS_PORT)));
            pdto.setServer(GosSystemEnum.instance.value(GosSystemEnum.PROCESS_SERVER));
            pdto.setDatos(Arrays.asList("sCodCliente", "sCodCliente_P", "sCodPeriodo", "sCodCiclo", "sFechaDesde", "sFechaHasta", "sIndAlta",
                    "sIndActuacion", "sIndFormaPago", "sNumFormaPago", "sIndFiscal", "sNombre", "sApellido", "sLastApellido", "sCalle", "sCP",
                    "sCodProvincia", "sCodLocalidad", "sCodPais", "sCatImp", "sIndImpresion", "sIndFacturable", "sDiasVenc", "sCDescuento",
                    "sCodCatCliente", "sCodGrpImpresion", "sCodTipCliente", "sTipoFactura", "sNumEjecucion", "sFechaEmision", "sFechaVencimiento",
                    "sNumFactInterno", "sIndSimulacion", "sNumFactura"));
            pdto.setCargos(Arrays.asList(new STRegCargos("1111", "1", "4.3", " 1", "34", "tipDescuento", "txtConcepto", "01/01/02 00:30:21")));
            id = processBusiness.enviarFacturas(pdto);
        } catch (Exception e) {
            Assert.assertFalse(false);
            e.printStackTrace();
        }

        Assert.assertTrue(id == SOCKET_RECIVE);
    }

    /*
     * @Before public void init() { Thread th = new Thread() { public void run() { try {
     * 
     * ServerSocket skServidor = new ServerSocket(Integer.parseInt(GosSystemEnum.instance.value(GosSystemEnum.PROCESS_PORT)));
     * System.out.println("Escucho el puerto " + Integer.parseInt(GosSystemEnum.instance.value(GosSystemEnum.PROCESS_PORT)));
     * 
     * for (int numCli = 0; numCli < 1; numCli++) { Socket skCliente = skServidor.accept(); // Crea objeto sleep(5000); Assert.assertNotNull(new
     * DataInputStream(skCliente.getInputStream()).readUTF());
     * 
     * DataOutputStream flujo = new DataOutputStream(skCliente.getOutputStream()); flujo.write(3); flujo.writeChars("10"); flujo.writeChars("\0");
     * flujo.flush(); flujo.close(); skCliente.close();
     * 
     * } } catch (Exception e) { System.out.println(e.getMessage()); } } };
     * 
     * th.start(); }
     */

    /**
     * @return the processBusiness
     */
    public IProcessBusiness getProcessBusiness() {
        return processBusiness;
    }

    /**
     * @param processBusiness
     *            the processBusiness to set
     */
    public void setProcessBusiness(IProcessBusiness processBusiness) {
        this.processBusiness = processBusiness;
    }

}
