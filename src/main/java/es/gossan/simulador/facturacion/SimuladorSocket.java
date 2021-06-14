package es.gossan.simulador.facturacion;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.net.ServerSocket;
import java.net.Socket;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.gosbilling.process.business.ProcessBusiness;

public class SimuladorSocket {

    private static final Logger logger = Logger.getLogger(SimuladorSocket.class);

    /**
     * @param args
     */
    public static void main(String[] args) {
        Thread th = new Thread() {
            public void run() {
                try {

                    int port = 3333;
                    // port = Integer.parseInt(GosSystemEnum.instance.value(GosSystemEnum.PROCESS_PORT));
                    // ServerSocket skServidor = new ServerSocket(Integer.parseInt(GosSystemEnum.instance.value(GosSystemEnum.PROCESS_PORT)));
                    ServerSocket skServidor = new ServerSocket(port);
                    logger.info("Escucho el puerto " + port);

                    for (;;) {
                        Socket skCliente = skServidor.accept();

                        DataInputStream data = new DataInputStream(skCliente.getInputStream());
                        StringBuilder sbuild = new StringBuilder();
                        try {
                            String lectura = null;
                            for (int contador = 0; contador < ProcessBusiness.PARAMETROS_ENVIAR_FACTURAS + 2;) {
                                try {
                                    lectura = data.readUTF();

                                    sbuild.append(lectura);
                                    if (!StringUtils.isBlank(lectura)) {
                                        contador++;
                                    } else {
                                        if (contador >= ProcessBusiness.PARAMETROS_ENVIAR_FACTURAS) {
                                            contador++;
                                        }
                                    }
                                } catch (EOFException eof) {
                                    throw eof;
                                } catch (Throwable th) {
                                    th.printStackTrace();
                                    contador++;

                                }
                            }
                        } catch (EOFException eof) {
                            logger.info(sbuild.toString());
                        }
                        logger.info("############################################ VALORES RECIBIDOS ############################################");
                        logger.info(sbuild.toString());
                        logger.info("############################################ ----------------- ############################################");

                        logger.info("Esperar 10s para que el cliente termine de escribir todos los datos en el buffer.");
                        sleep(10000);
                        DataOutputStream flujo = new DataOutputStream(skCliente.getOutputStream());
                        flujo.writeInt(3);
                        flujo.write("10\0".getBytes());
                        flujo.write("\0".getBytes());
                        flujo.flush();
                        logger.info("######> Fin escritura------------");

                        flujo.close();
                        data.close();
                        skCliente.close();
                        logger.info("######> Fin Comunicación con el cliente------------");

                    }
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                }
            }
        };

        th.start();
    }
}
