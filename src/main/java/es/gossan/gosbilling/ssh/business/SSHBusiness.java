package es.gossan.gosbilling.ssh.business;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Serializable;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.SSHUtils;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.process.bean.ProcesosSistemaBean;

public class SSHBusiness implements ISSHBusiness, Serializable {

    private static final long serialVersionUID = 4017723941059976345L;

    private static Logger logger = Logger.getLogger(SSHBusiness.class);

    // NEGOCIO
    private IParamGSBusiness paramGSBusiness;
    private ILogCCBusiness logCCBusiness;

    private transient CallBackAction cba;
    // constantes
    private String user;
    private String passwd;
    private String server;
    private int port;
    private String comandoGetOnline;
    private String comandoStopServer;

    public void init() {
        try {
            ParamGSDTO param = null; // uso generico para extraer los valores.

            // Recuperamos los parametros de conexión
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.REM_USUARIO);
            if (param != null) {
                user = param.getValor();
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.REM_PASSWD);
            if (param != null) {
                passwd = param.getValor();
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.REM_MACHINE);
            if (param != null) {
                server = param.getValor();
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.REM_PORT);
            if (param != null) {
                String sport = param.getValor();
                if (StringUtils.isBlank(sport)) {
                    port = 22;
                } else {
                    port = UtilsEnum.instance.parseIntDefault(sport, 22);
                }
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.REM_GETONLINE);
            if (param != null) {
                comandoGetOnline = param.getValor();
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BI_STOPSERVER);
            if (param != null) {
                comandoStopServer = param.getValor();
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    public int createConexionSSH(String comando, ByteArrayOutputStream baos) throws BusinessException {
        int x = SSHUtils.instance.createConexionSSH(comando, user, passwd, server, port, baos);
        log(comando);
        return x;
    }

    @Override
    public int ejecutarComando(FinalParamGSEnum comando, String... args) throws BusinessException, RuleException {
        return ejecutarComando(comando.getKey(), args);
    }

    @Override
    public int ejecutarComando(String comando, String... args) throws BusinessException, RuleException {
        int error = -1;

        ParamGSDTO param = paramGSBusiness.obtenerParametro(comando);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            StringBuilder comandoSb = new StringBuilder(param.getValor());

            if (args != null) {
                for (String a : args) {
                    comandoSb.append(" ").append(a);
                }
            }

            error = ejecutarComandoInterno(comandoSb.toString());

            log(comandoSb.toString());
        }

        if (error == 0) {
            if (cba != null) {
                cba.action();
            }
        } else {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FAIL));
        }

        return error;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public boolean comprobarEstadoProceso() {
        boolean estado = false;

        try {
            estado = StringUtils.isNotBlank(getProcesoId(comandoGetOnline));
            log(comandoGetOnline);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), new BusinessException("Error al comprobar el estado del proceso: " + ex.getMessage(), ex));
        }

        return estado;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void arrancarProcesoFactuacion() throws BusinessException, RuleException {
        ejecutarComando(FinalParamGSEnum.BI_STARTSERVER);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void pararProcesoFactuacion() throws BusinessException, RuleException {
        try {
            String procesoId = getProcesoId(comandoGetOnline);
            if (StringUtils.isNoneBlank(procesoId)) {
                ejecutarComando(FinalParamGSEnum.BI_STOPSERVER, procesoId);
            }
        } catch (IOException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void pararProcesoFactuacionBackground() throws BusinessException, RuleException {

        if (StringUtils.isNotBlank(comandoGetOnline) && StringUtils.isNotBlank(comandoStopServer)) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        String procesoId = getProcesoId(comandoGetOnline);
                        if (StringUtils.isNoneBlank(procesoId)) {
                            ejecutarComandoInterno(comandoStopServer + " " + procesoId);
                        }
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }
                }
            }).start();
        }
    }

    private void log(String comando) throws BusinessException {
        try {
            LogCCDTO log = new LogCCDTO();
            log.setCodAbonado(null);
            log.setCodCliente(null);
            log.setDescription("COMANDO: [" + comando + "] ");
            log.setTxtOperacion(LogCCBusiness.OPERACION.PROCESO_SISTEMA.name());
            log.setClase(SSHBusiness.class);
            logCCBusiness.create(log);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private String getProcesoId(String comando) throws IOException {
        String pid = StringUtils.EMPTY;

        if (!StringUtils.isBlank(comando)) {

            try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

                if (SSHUtils.instance.createConexionSSH(comando, user, passwd, server, port, baos) == 0) {

                    String salida = null;

                    try (BufferedReader breader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(baos.toByteArray())))) {

                        while ((salida = breader.readLine()) != null) {

                            if (salida.indexOf(ProcesosSistemaBean.PROCESO_BILLING) != -1) {
                                pid = salida.substring(8, 14);
                            }
                        }
                    }
                }
            }
        }

        return pid;
    }

    private int ejecutarComandoInterno(String comando) {
        int error = -1;

        if (!StringUtils.isBlank(comando) //
                && !StringUtils.isBlank(user) //
                && !StringUtils.isBlank(passwd)//
                && !StringUtils.isBlank(server)) {

            error = SSHUtils.instance.createConexionSSH(comando, user, passwd, server, port, null);
        }

        return error;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    @Override
    public CallBackAction getCba() {
        return cba;
    }

    @Override
    public void setCba(CallBackAction cba) {
        this.cba = cba;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

}
