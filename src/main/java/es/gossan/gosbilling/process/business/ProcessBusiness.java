package es.gossan.gosbilling.process.business;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.net.Socket;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.process.dto.DatoSocket;
import es.gossan.gosbilling.process.dto.ProcessDTO;
import es.gossan.gosbilling.process.dto.STRegCargos;

public class ProcessBusiness implements IProcessBusiness {

    public static final int PARAMETROS_ENVIAR_FACTURAS = 36;
    public static final String PARAMETRO_VACIO = "-1";

    private IParamGSBusiness paramGSBusiness;

    private static final Logger logger = Logger.getLogger(ProcessBusiness.class);

    private String server = "";
    private int puerto = -1;

    public void init() {
        ParamGSDTO param = null;

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PROCESS_SOCKET_FACT_PORT);

            if (param != null && !StringUtils.isBlank(param.getValor())) {
                puerto = Integer.parseInt(param.getValor());
            } else {
                puerto = 9095;
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PROCESS_SOCKET_FACT_SERVER);

            if (param != null && !StringUtils.isBlank(param.getValor())) {
                server = param.getValor();
            } else {
                server = "127.0.0.1";
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public long enviarFacturas(ProcessDTO processDTO) throws BusinessException, RuleException {
        long value = -1l;

        if (!validarEnvioDatosProcessDTO(processDTO))
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "Error de validación de parametros de entrada en el sistema");

        logger.info("Preparando conexion [" + server + "," + puerto + "]");

        try (Socket socket = new Socket(server, puerto)) {
            /*
             * Se hace que el cierre espere a la recogida de todos los datos desde el otro lado
             */
            socket.setSoLinger(true, 10);
            logger.info("[conectado]");

            try (DataOutputStream bufferSalida = new DataOutputStream(socket.getOutputStream())) {

                for (String item : processDTO.getDatos()) {
                    logger.info(item != null ? item : PARAMETRO_VACIO);
                    (new DatoSocket(item != null ? item : PARAMETRO_VACIO)).writeObject(bufferSalida);
                }

                String sCadenaRegCargos = PARAMETRO_VACIO;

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

                new DatoSocket(StringUtils.EMPTY).writeObject(bufferSalida);

                bufferSalida.flush();

                logger.info("Volcado de datos finalizado");

                InputStream is = socket.getInputStream();
                if (is != null) {
                    try (DataInputStream bufferEntrada = new DataInputStream(is)) {
                        DatoSocket dato = new DatoSocket("");
                        dato.readObject(bufferEntrada);
                        logger.info("Cliente Java: Recibido " + dato.getD());

                        if (dato.getD().compareTo("KOF") == 0) {
                            value = -1;
                        } else {
                            value = Long.parseLong(dato.getD().trim());
                        }
                    }
                } else {
                    logger.error("PROC cachem - Input nulo!");
                    value = -1;
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.PROCESOS_SISTEMA_FACTURACION_ERROR_EJECUCION));
        }

        if (value <= 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.PROCESOS_SISTEMA_FACTURACION_ERROR_EJECUCION));
        }

        return value;
    }

    /**
     * Valido que los paramtros obligatorios estén informados.
     */
    private boolean validarEnvioDatosProcessDTO(ProcessDTO processDTO) {
        return (processDTO != null //
                && !StringUtils.isBlank(server) //
                && puerto > 0 //
                && puerto <= 65535 //
                && processDTO.getDatos() != null //
                && processDTO.getDatos().size() == PARAMETROS_ENVIAR_FACTURAS);
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }
}
