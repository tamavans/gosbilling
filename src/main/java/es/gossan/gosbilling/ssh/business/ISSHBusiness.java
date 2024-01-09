package es.gossan.gosbilling.ssh.business;

import java.io.ByteArrayOutputStream;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;

public interface ISSHBusiness {

    CallBackAction getCba();

    void setCba(CallBackAction cba);

    int createConexionSSH(String comando, ByteArrayOutputStream baos) throws BusinessException;

    int ejecutarComando(FinalParamGSEnum comando, String... args) throws BusinessException, RuleException;

    int ejecutarComando(String comando, String... args) throws BusinessException, RuleException;

    boolean comprobarEstadoProceso();

    void arrancarProcesoFactuacion() throws BusinessException, RuleException;

    void pararProcesoFactuacion() throws BusinessException, RuleException;

    void pararProcesoFactuacionBackground() throws BusinessException, RuleException;
}
