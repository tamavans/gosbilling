package es.gossan.gosbilling.integration.alea.felix.business;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.provision.pr.business.IFelixPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.FelixPRDTO;

public class FelixConnectionBusiness implements IFelixConnectionBusiness {

    private static final String TOKEN_CACHE_SEPARTAOR = ":";
    private IFelixPRBusiness felixPRBusiness;
    private IParamGSBusiness paramGSBusiness;
    private Map<String, FelixPRDTO> cache = null;
    private FelixPRDTO felixDefaultGSParam = null;

    public FelixConnectionBusiness() {
        cache = new HashMap<String, FelixPRDTO>();
    }

    public void init() {

    }

    private String keyFromCache(DireccionCCDTO direccion) {
        return new StringBuilder(direccion.getCodPostal()).append(TOKEN_CACHE_SEPARTAOR).append(String.valueOf(direccion.getLocalidad().getId()))
                .toString();
    }

    private FelixPRDTO getFromCache(DireccionCCDTO direccion) {
        return cache.get(keyFromCache(direccion));
    }

    private void putInCache(DireccionCCDTO direccion, FelixPRDTO conn) {
        cache.put(keyFromCache(direccion), conn);
    }

    private FelixPRDTO createConnCPLoc(DireccionCCDTO direccion) throws BusinessException, RuleException {
        FelixPRDTO conn = null;

        FelixPRDTO filtro = new FelixPRDTO();
        filtro.setDireccion(direccion);
        List<FelixPRDTO> list = felixPRBusiness.find(filtro);
        if (list != null && !list.isEmpty()) {
            conn = list.get(0);
        }

        if (conn != null && conn.getCompartido() != null && conn.getCompartido().intValue() == Constantes.ACTIVE
                && StringUtils.isBlank(conn.getPerfil())) {
            throw new IllegalArgumentException("FELIX_SHARE NO PROFILE DEF");
        }

        return conn;
    }

    private FelixPRDTO createConnPRDefault() throws BusinessException, RuleException {
        FelixPRDTO conn = null;

        FelixPRDTO filtro = new FelixPRDTO();
        filtro.setIndDefecto(Constantes.ACTIVE);
        List<FelixPRDTO> list = felixPRBusiness.find(filtro);
        if (list != null && !list.isEmpty()) {
            conn = list.get(0);
        }

        if (conn != null && conn.getCompartido() != null && conn.getCompartido().intValue() == Constantes.ACTIVE
                && StringUtils.isBlank(conn.getPerfil())) {
            throw new IllegalArgumentException("FELIX_SHARE NO PROFILE DEF");
        }

        return conn;
    }

    private FelixPRDTO getDefaultConnectionGSParam() throws BusinessException, RuleException {
        ParamGSDTO param = null;
        if (felixDefaultGSParam == null) {
            felixDefaultGSParam = new FelixPRDTO();
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_FELIX_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                felixDefaultGSParam.setUrl(param.getValor());
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_FELIX_TOKEN);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                felixDefaultGSParam.setToken(param.getValor());
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_FELIX_SHARE);
            felixDefaultGSParam.setCompartido(param != null && !StringUtils.isBlank(param.getValor()) ? 1 : 0);

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_FELIX_PERFIL);
            felixDefaultGSParam.setPerfil((param != null && !StringUtils.isBlank(param.getValor())) ? StringUtils.trim(param.getValor()) : "");

            if (felixDefaultGSParam.getCompartido() != null && felixDefaultGSParam.getCompartido().intValue() == Constantes.ACTIVE
                    && StringUtils.isBlank(felixDefaultGSParam.getPerfil())) {
                throw new IllegalArgumentException("FELIX_SHARE NO PROFILE DEF");
            }
        }
        return felixDefaultGSParam;
    }

    public FelixPRDTO getConnection(DireccionCCDTO direccion) throws BusinessException, RuleException {
        FelixPRDTO conn = getFromCache(direccion);
        if (conn == null) {
            conn = createConnCPLoc(direccion);
            if (conn != null) {
                putInCache(direccion, conn);
            } else {
                conn = createConnPRDefault();
                if (conn == null) {
                    conn = getConnection();
                }
            }
        }
        return conn;
    }

    public FelixPRDTO getConnection() throws BusinessException, RuleException {
        FelixPRDTO conn = getDefaultConnectionGSParam();
        if (conn.getCompartido() != null && conn.getCompartido().intValue() == Constantes.ACTIVE && StringUtils.isBlank(conn.getPerfil())) {
            throw new IllegalArgumentException("FELIX_SHARE NO PROFILE DEF");
        }
        return conn;
    }

    public boolean isShareConn(FelixPRDTO conn) {
        return conn.getCompartido() != null && conn.getCompartido().intValue() == Constantes.ACTIVE && !StringUtils.isBlank(conn.getPerfil());
    }

    public IFelixPRBusiness getFelixPRBusiness() {
        return felixPRBusiness;
    }

    public void setFelixPRBusiness(IFelixPRBusiness felixPRBusiness) {
        this.felixPRBusiness = felixPRBusiness;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
