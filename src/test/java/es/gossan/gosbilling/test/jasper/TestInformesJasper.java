package es.gossan.gosbilling.test.jasper;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import junit.framework.Assert;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.param.re.business.IInformesREBusiness;
import es.gossan.gosbilling.param.re.dto.InformesREDTO;
import es.gossan.gosbilling.param.re.reporting.business.IReportingBusiness;
import es.gossan.gosbilling.param.re.reporting.dto.ReportingDTO;
import es.gossan.gosbilling.param.re.reporting.parser.TipoReportingEnum;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestInformesJasper {

    @Autowired(required = true)
    private IInformesREBusiness informesREBusiness;

    @Autowired(required = true)
    private DataSourceTransactionManager dsManager;

    @Autowired(required = true)
    private IReportingBusiness reportingBusiness;

    public TestInformesJasper() {
    }

    @Test
    public void generarInforme() {
        InformesREDTO info = new InformesREDTO();
        info.setFichero("informe_usuarios.jrxml");
        Connection conn = null;

        try {
            info = informesREBusiness.findById(info);
            conn = dsManager.getDataSource().getConnection();

            Map<String, Object> parameters = new HashMap<String, Object>();
            parameters.put("COD_CLIENTE", 3558l);

            JasperReport report = JasperCompileManager.compileReport(new ByteArrayInputStream(info.getInforme().getBytes(Charset.forName("UTF-8"))));

            JasperPrint print = JasperFillManager.fillReport(report, parameters, conn);
            // Exporta el informe a PDF
            JasperExportManager.exportReportToPdfFile(print, "C:\\temp\\info.pdf");
            // //Para visualizar el pdf directamente desde java
            // JasperViewer.viewReport(print, false);
            Assert.assertTrue(true);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Test
    public void generarInformeBusiness() {
        InformesREDTO info = new InformesREDTO();
        info.setFichero("informe_usuarios.jrxml");
        Connection conn = null;

        try {
            info = informesREBusiness.findById(info);

            ReportingDTO repoDto = new ReportingDTO();
            InputStream is = null;
            repoDto.setIstream(new ByteArrayInputStream(info.getInforme().getBytes(Charset.forName("UTF-8"))));
            repoDto.setTipo(TipoReportingEnum.PDF);

            repoDto.setFieldItem(reportingBusiness.obtenerParametros(repoDto).getFieldItem());

            repoDto.setIstream(new ByteArrayInputStream(info.getInforme().getBytes(Charset.forName("UTF-8"))));
            repoDto.setName(info.getFichero());
            is = reportingBusiness.generarInforme(repoDto);
            Assert.assertNotNull(is);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
