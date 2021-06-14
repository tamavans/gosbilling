package es.gossan.gosbilling.process.business;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.net.UnknownHostException;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.process.dto.DatoSocket;
import es.gossan.gosbilling.process.dto.ProcessDTO;
import es.gossan.gosbilling.process.dto.STRegCargos;

public class ProcessBusiness implements IProcessBusiness {

    public static final int PARAMETROS_ENVIAR_FACTURAS = 36;
    public static final String PARAMETRO_VACIO = "-1";

    private static final Logger logger = Logger.getLogger(ProcessBusiness.class);

    /**
     * Los parametros se vuelcan en el mismo orden que están contenidos en data.
     * 
     * Paramtros q debe contener datos: sCodCliente, sCodCliente_P, sCodPeriodo, sCodCiclo, sFechaDesde, sFechaHasta, sIndAlta, sIndActuacion,
     * sIndFormaPago, sNumFormaPago, sIndFiscal, sNombre, sApellido, sLastApellido, sCalle, sCP, sCodProvincia, sCodLocalidad, sCodPais, sCatImp,
     * sIndImpresion, sIndFacturable, sDiasVenc, sCDescuento, sCodCatCliente, sCodGrpImpresion, sCodTipCliente, sTipoFactura, sNumEjecucion,
     * sFechaEmision, sFechaVencimiento, sNumFactInterno, sIndSimulacion, sNumFactura
     * 
     * @param processDTO
     * @return Devuelve -1 en caso de error.
     * @throws BusinessException
     * 
     */
    public long enviarFacturas(ProcessDTO processDTO) throws BusinessException {
        long value = -1l;

        if (validarEnvioDatosProcessDTO(processDTO)) {
            Socket socket = null;
            DataOutputStream bufferSalida = null;
            DataInputStream bufferEntrada = null;
            try {
                logger.info("Preparando conexion [" + processDTO.getServer() + "," + processDTO.getPort() + "]");

                socket = new Socket(processDTO.getServer(), processDTO.getPort());
                /*
                 * Se hace que el cierre espere a la recogida de todos los datos desde el otro lado
                 */
                socket.setSoLinger(true, 10);
                logger.info("[conectado]");

                bufferSalida = new DataOutputStream(socket.getOutputStream());

                for (String item : processDTO.getDatos()) {
                    logger.info(item != null ? item : "-1");
                    (new DatoSocket(item != null ? item : "-1")).writeObject(bufferSalida);
                }

                String sCadenaRegCargos = "-1";

                sCadenaRegCargos = "-1";
                // logg
                if (processDTO.getCargos() != null && !processDTO.getCargos().isEmpty()) {

                    StringBuilder sbuild = new StringBuilder();

                    sbuild.append("" + processDTO.getCargos().size());

                    for (STRegCargos cargo : processDTO.getCargos()) {
                        sbuild.append(cargo.toString());
                    }

                    sCadenaRegCargos = sbuild.toString();
                }

                logger.info(sCadenaRegCargos);

                new DatoSocket(sCadenaRegCargos).writeObject(bufferSalida);

                // String sCadenaRegAbonados="";
                new DatoSocket(StringUtils.EMPTY).writeObject(bufferSalida);
                bufferSalida.flush();
                logger.info("Volcado de datos finalizado");

                InputStream is = socket.getInputStream();
                if (is != null) {
                    bufferEntrada = new DataInputStream(is);
                    DatoSocket dato = new DatoSocket("");
                    dato.readObject(bufferEntrada);
                    logger.info("Cliente Java: Recibido " + dato.getD());

                    if (dato.getD().compareTo("KOF") == 0) {
                        value = -1;
                    } else {
                        try {
                            value = Long.parseLong(dato.getD().trim());
                        } catch (NumberFormatException nfe) {
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), nfe);
                        }
                    }
                } else {
                    logger.error("PROC cachem - Input nulo!");
                    value = -1;
                }
            } catch (UnknownHostException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } catch (IOException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } finally {
                if (bufferEntrada != null) {
                    try {
                        bufferEntrada.close();
                    } catch (IOException e) {
                        logger.fatal(e.getMessage(), e);
                    }
                }
                if (bufferSalida != null) {
                    try {
                        bufferSalida.close();
                    } catch (IOException e) {
                        logger.fatal(e.getMessage(), e);
                    }
                }
                if (socket != null) {
                    try {
                        socket.close();
                    } catch (IOException e) {
                        logger.fatal(e.getMessage(), e);
                    }
                }
            }

        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error de validación de parametros de entrada en el sistema");
        }

        if (value <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error en la ejecución del proceso");
        }
        return value;
    }

    /**
     * Valido que los paramtros obligatorios estenn informados.
     * 
     * @param processDTO
     * @return
     */
    private boolean validarEnvioDatosProcessDTO(ProcessDTO processDTO) {

        /*
         * Validación alternativa que comprueba los null en el listado de datos boolean valido = true; if (processDTO != null &&
         * !StringUtils.isBlank(processDTO.getPasswd()) && !StringUtils.isBlank(processDTO.getServer()) && !StringUtils.isBlank(processDTO.getUser())
         * && processDTO.getPort() > 0 && processDTO.getPort() <= 65535 && processDTO.getDatos() != null && processDTO.getDatos().size() ==
         * PARAMETROS_ENVIAR_FACTURAS) { valido = true; for (int i = 0, max = processDTO.getDatos().size(); i < max && valido; i++) { valido =
         * !(StringUtils.isBlank(processDTO.getDatos().get(i))); } } else { valido = false; }
         */
        return (processDTO != null && !StringUtils.isBlank(processDTO.getPasswd()) && !StringUtils.isBlank(processDTO.getServer())
                && !StringUtils.isBlank(processDTO.getUser()) && processDTO.getPort() > 0 && processDTO.getPort() <= 65535
                && processDTO.getDatos() != null && processDTO.getDatos().size() == PARAMETROS_ENVIAR_FACTURAS);
    }
}
