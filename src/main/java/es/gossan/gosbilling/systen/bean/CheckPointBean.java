package es.gossan.gosbilling.systen.bean;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.table.ColumnModel;
import es.gossan.core.mail.business.IClienteMailBusiness;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.mail.dto.MailDTO;
import es.gossan.core.mapper.SessionProfileEnum;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.re.business.IInformesREBusiness;
import es.gossan.gosbilling.param.re.dto.InformesREDTO;
import es.gossan.gosbilling.param.re.dto.TipoInformeREDTO;
import es.gossan.gosbilling.param.re.reporting.business.IReportingBusiness;
import es.gossan.gosbilling.param.re.reporting.dto.FieldItemDTO;
import es.gossan.gosbilling.param.re.reporting.dto.ReportingDTO;
import es.gossan.gosbilling.param.re.reporting.parser.ReportingParserFacade;
import es.gossan.gosbilling.param.re.reporting.parser.TipoReportingEnum;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.query.ge.bean.ResultadosQuery;
import es.gossan.gosbilling.systen.dto.DiskDTO;

public class CheckPointBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -3843985978252516603L;

    private static Logger logger = Logger.getLogger(CheckPointBean.class);

    private SessionProfileEnum sessionWorking;

    public CheckPointBean() {
    }

    @Override
    public void init() {
    }

    public void doTaskNow() {
        StringBuilder sbuild = new StringBuilder();
        List<AttachementDTO> adjuntos = null;

        for (SessionProfileEnum item : SessionProfileEnum.values()) {

            sbuild = new StringBuilder();
            adjuntos = new ArrayList<>();
            if (item.isActive()) {
                sbuild.append("<h2>PERFIL: ").append(item.name()).append("</h2>");
                SystemBean sysbean = (SystemBean) obtenerObjeto(item, Constantes.ContextSHDObjectName.SHD_SYSTEM_BEAN);
                IClienteMailBusiness clienteMailBusiness = (IClienteMailBusiness) obtenerObjeto(item,
                        Constantes.ContextSHDObjectName.SHD_CLIENTEMAIL_BUSINESS);
                IParamGSBusiness paramGSBusiness = (IParamGSBusiness) obtenerObjeto(item, Constantes.ContextSHDObjectName.SHD_PARAMGS_BUSINESS);

                String checkPointMail = null;
                try {
                    ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CHECK_POINT_MAIL);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        checkPointMail = param.getValor();
                    }
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }

                if (!StringUtils.isBlank(checkPointMail)) {

                    if (item.equals(SessionProfileEnum.DEFAULT)) {
                        sysbean.lazyLoad();
                        imprimeDisk(sbuild, sysbean.getDiscos(), "Discos");
                        imprimeDisk(sbuild, sysbean.getTablespaces(), "TableSpace");
                    } else {
                        sysbean.querysInfoSystem();
                    }

                    if (sysbean.getResultadosQuery() != null && !sysbean.getResultadosQuery().isEmpty()) {
                        imprimeConsultas(sbuild, sysbean.getResultadosQuery());
                    }
                    sysbean = null;

                    IInformesREBusiness informesREBusiness = (IInformesREBusiness) obtenerObjeto(item,
                            Constantes.ContextSHDObjectName.SHD_INFORMES_BEAN);
                    IReportingBusiness reportingBusiness = (IReportingBusiness) obtenerObjeto(item,
                            Constantes.ContextSHDObjectName.SHD_REPORTING_BUSINESS);
                    IPeriodosBIBusiness periodosBIBusiness = (IPeriodosBIBusiness) obtenerObjeto(item,
                            Constantes.ContextSHDObjectName.SHD_PERIODOS_BUSINESS);

                    try {
                        InformesREDTO filtro = new InformesREDTO();
                        filtro.setTipo(new TipoInformeREDTO(1l, null));
                        filtro.setIndDescatalogado(0);// no cogeremos los descatalogados.
                        List<InformesREDTO> list = informesREBusiness.find(filtro);
                        filtro = null;
                        List<PeriodosBIDTO> periodos = periodosBIBusiness.obtenerPeriodoActual(null);

                        if (list != null && !list.isEmpty()) {
                            for (InformesREDTO inf : list) {
                                ReportingDTO repoDto = new ReportingDTO();
                                InputStream is = null;
                                AttachementDTO attach = null;

                                repoDto.setTipo(TipoReportingEnum.PDF);
                                repoDto.setIstream(new ByteArrayInputStream(inf.getInforme().getBytes(Charset.forName("UTF-8"))));
                                repoDto.setFieldItem(ReportingParserFacade.instance
                                        .getParser(new ByteArrayInputStream(inf.getInforme().getBytes(Charset.forName("UTF-8")))).parserData());

                                if (repoDto.getFieldItem() != null && !repoDto.getFieldItem().isEmpty()) {
                                    InformesREDTO infoFiltro = new InformesREDTO();
                                    InformesREDTO infovalue = null;
                                    for (FieldItemDTO i : repoDto.getFieldItem()) {
                                        if (i.isSubreport()) {
                                            logger.info("###> CARGANDO SUBINFORME " + String.valueOf(i.getValue()));
                                            infoFiltro.setFichero(i.getValue());
                                            infovalue = informesREBusiness.findById(infoFiltro);
                                            if (infovalue == null || infovalue.getInforme() == null) {
                                                logger.info("###> NO EXISTE");
                                            }
                                            i.setIs(new ByteArrayInputStream(infovalue.getInforme().getBytes(Charset.forName("UTF-8"))));
                                        }
                                    }
                                }
                                repoDto.setName(inf.getFichero());

                                for (PeriodosBIDTO p : periodos) {
                                    if (repoDto.getFieldItem() != null && !repoDto.getFieldItem().isEmpty()) {
                                        for (FieldItemDTO i : repoDto.getFieldItem()) {
                                            if (StringUtils.equalsIgnoreCase(i.getName(), "COD_PERIODO")) {
                                                i.setValue(String.valueOf(p.getId()));
                                            }
                                        }
                                    }

                                    is = reportingBusiness.generarInforme(repoDto);
                                    attach = new AttachementDTO();
                                    attach.setName(item.name() + "_P" + String.valueOf(p.getId()) + "_" + StringUtils.split(inf.getFichero(), ".")[0]
                                            + ".PDF");
                                    attach.setStream(is);
                                    if (is != null)
                                        adjuntos.add(attach);
                                    if (repoDto.getFieldItem() == null || repoDto.getFieldItem().isEmpty()) {
                                        break;
                                    }
                                }
                            }
                        }

                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }

                    MailDTO mdto = new MailDTO();

                    Map<String, String> map = new HashMap<String, String>();

                    map.put("datos", sbuild.toString());
                    map.put("fecha", new SimpleDateFormat("dd/MM/YYYY").format(new Date()));
                    mdto.setTemplate("checkpoint.vm");
                    mdto.setSubject("CheckPoint");
                    mdto.setMails(Arrays.asList(StringUtils.split(checkPointMail, ";")));
                    try {
                        clienteMailBusiness.sendMail(mdto, map, adjuntos.toArray(new AttachementDTO[] {}));
                    } catch (MailBusinessException e) {
                        logger.error(e.getMessage(), e);
                    }
                }
            }
        }
    }

    public void imprimeDisk(StringBuilder sbuild, List<DiskDTO> datos, String name) {
        sbuild.append("<h2>").append(name).append("</h2>");
        if (datos != null && !datos.isEmpty()) {
            sbuild.append("<table>");
            sbuild.append("<thead>");
            sbuild.append("<th>").append(name).append("</th>");
            sbuild.append("<th>").append("Libre").append("</th>");
            sbuild.append("<th>").append("Ocupado").append("</th>");
            sbuild.append("<th>").append("Total").append("</th>");
            sbuild.append("</thead>");
            for (DiskDTO d : datos) {
                sbuild.append("<tr>");
                sbuild.append("<td>").append(d.getName()).append("</td>");
                sbuild.append("<td>").append(d.getLibre()).append("</td>");
                sbuild.append("<td>").append(d.getOcupado()).append("</td>");
                sbuild.append("<td>").append(d.getTotal()).append("</td>");
                sbuild.append("</tr>");
            }
            sbuild.append("</table>");
        } else {
            sbuild.append("<p>").append("Información no diposible, informe a soporte Gossan.").append("</p>");
        }
    }

    public void imprimeConsultas(StringBuilder sbuild, List<ResultadosQuery> datos) {
        for (ResultadosQuery rq : datos) {
            sbuild.append("<h2>").append(rq.getTitulo()).append("</h2>");

            if (rq.getDescription() != null) {
                sbuild.append("<p>").append(rq.getDescription()).append("</p>");
            }

            sbuild.append("<table>");
            sbuild.append("<thead>");
            for (ColumnModel c : rq.getColumn()) {
                sbuild.append("<th>").append(c.getProperty()).append("</th>");
            }
            sbuild.append("</thead>");

            for (Map<String, Object> m : rq.getValue()) {
                sbuild.append("<tr>");
                for (ColumnModel c : rq.getColumn()) {
                    sbuild.append("<td>").append(m.get(c.getProperty()) == null ? "" : m.get(c.getProperty())).append("</td>");
                }
                sbuild.append("</tr>");
            }
            sbuild.append("</table>");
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
        StringBuilder sbuild = new StringBuilder();
        for (GosPermisosEnum p : GosPermisosEnum.values()) {
            sbuild.append(",").append(p.name());
        }
        final List<GrantedAuthority> authorities = AuthorityUtils.commaSeparatedStringToAuthorityList(sbuild.toString().substring(1));
        return new Authentication() {

            /**
             * serialuid
             */
            private static final long serialVersionUID = -2589278339584450775L;

            private Object o = new GosUser("system", "", true, false, true, false, CheckPointBean.this.sessionWorking.name().toLowerCase(), "system",
                    authorities);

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
                return authorities;
            }

            @Override
            public Collection<? extends GrantedAuthority> getAuthorities() {
                return authorities;
            }
        };
    }

}
