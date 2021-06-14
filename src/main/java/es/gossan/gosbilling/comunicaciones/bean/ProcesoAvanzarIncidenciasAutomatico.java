package es.gossan.gosbilling.comunicaciones.bean;

import java.io.Serializable;
import java.util.Collection;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.mapper.SessionProfileEnum;
import es.gossan.gosbilling.comunicaciones.business.IComunicacionesBusiness;
import es.gossan.gosbilling.comunicaciones.dto.ComunicacionesDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class ProcesoAvanzarIncidenciasAutomatico implements Serializable {

    // private static final String COMUNICACIONES_BUSINESS = "SHDcomunicacionesBusiness";
    // private static final String GS_PARAM_BUSINESS = "SHDparamGSBusiness";

    /**
     * serial uid
     */
    private static final long serialVersionUID = 5455611878893672344L;

    private static Logger logger = Logger.getLogger(ProcesoAvanzarIncidenciasAutomatico.class);

    private SessionProfileEnum sessionWorking;

    public ProcesoAvanzarIncidenciasAutomatico() {
    }

    public void doTaskNow() {
        IComunicacionesBusiness comunicacionesBusiness = null;
        IParamGSBusiness paramGSBusiness = null;

        for (SessionProfileEnum item : SessionProfileEnum.values()) {
            if (item.isActive()) {
                comunicacionesBusiness = (IComunicacionesBusiness) obtenerObjeto(item, Constantes.ContextSHDObjectName.SHD_COMUNICACIONES_BUSINESS);
                paramGSBusiness = (IParamGSBusiness) obtenerObjeto(item, Constantes.ContextSHDObjectName.SHD_GS_PARAM_BUSINESS);

                ParamGSDTO param = null;
                ComunicacionesDTO dto = new ComunicacionesDTO();
                try {
                    for (int i = 0; i < 100; i++) {
                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIEBA_TRABAJO_ACTUAL.getKey() + String.valueOf(i));
                        if (param != null && !StringUtils.isBlank(param.getValor())) {
                            dto.setCodTrabajoActual(Long.parseLong(StringUtils.trim(param.getValor())));
                        } else {
                            logger.warn("### >> No config AIEBA_TARBAJO_ACTUAL " + String.valueOf(i) + " en " + item.name());
                            break;
                        }

                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIEBA_TRABAJO_SIGUIENTE.getKey() + String.valueOf(i));
                        if (param != null && !StringUtils.isBlank(param.getValor())) {
                            dto.setCodTrabajoSiguiente(Long.parseLong(StringUtils.trim(param.getValor())));
                        } else {
                            logger.error("### FALTA AIEBA_TARBAJO_SIGUIENTE " + String.valueOf(i) + " en " + item.name());
                            break;
                        }

                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIEBA_NDIAS.getKey() + String.valueOf(i));
                        if (param != null && !StringUtils.isBlank(param.getValor())) {
                            dto.setNumdias(Long.parseLong(StringUtils.trim(param.getValor())));
                        } else {
                            logger.error("### FALTA AIEBA_NDIAS " + String.valueOf(i) + " en " + item.name());
                            break;
                        }

                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIEBA_BLOQUEO.getKey() + String.valueOf(i));
                        if (param != null && !StringUtils.isBlank(param.getValor())) {
                            dto.setBloquear("1".equals(StringUtils.trim(param.getValor())) || "true".equals(StringUtils.trim(param.getValor())));
                        } else {
                            logger.error("### FALTA AIEBA_BLOQUEO " + String.valueOf(i) + " en " + item.name());
                            break;
                        }

                        try {
                            comunicacionesBusiness.avanzarIncidenciasEnBloque(dto);
                        } catch (BusinessException e) {
                            logger.error("Error en la Iteracion : " + String.valueOf(i) + " ......");
                            logger.error(e.getMessage(), e);
                        }
                    }
                } catch (BusinessException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
    }

    private void falseLogin(SessionProfileEnum session) {
        SecurityContextHolder.getContext().setAuthentication(createFakeAutentication(session));
    }

    private Object obtenerObjeto(SessionProfileEnum session, String name) {
        // establecer la session de trabajo.
        falseLogin(session);
        // recuperar el dao
        return ContextLoader.getCurrentWebApplicationContext().getBean(name);
    }

    private Authentication createFakeAutentication(SessionProfileEnum session) {
        sessionWorking = session;
        return new Authentication() {

            /**
             * serialuid
             */
            private static final long serialVersionUID = -2589278339584450775L;

            private Object o = new GosUser("system", "", true, false, true, false,
                    ProcesoAvanzarIncidenciasAutomatico.this.sessionWorking.name().toLowerCase(), "system", AuthorityUtils.NO_AUTHORITIES);;

            @Override
            public String getName() {
                return "system";
            }

            @Override
            public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException {
            }

            @Override
            public boolean isAuthenticated() {
                return true;
            }

            @Override
            public Object getPrincipal() {
                return o;
            }

            @Override
            public Object getDetails() {
                return null;
            }

            @Override
            public Object getCredentials() {
                return AuthorityUtils.NO_AUTHORITIES;
            }

            @Override
            public Collection<? extends GrantedAuthority> getAuthorities() {
                return null;
            }
        };
    }

}
