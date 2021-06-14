package es.gossan.excel.clientes;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.primefaces.model.StreamedContent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.excel.IExcelFacade;
import es.gossan.excel.billing.request.RequestBuscadorCliente;
import es.gossan.excel.parser.TipoParser;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestExcelClientes {

    @Autowired(required = true)
    private IClienteCCBusiness clienteCCBusiness;

    @Autowired(required = true)
    private IExcelFacade excelFacade;

    @Test
    public void obtenerClientes() {
        List<ClienteCCDTO> list = null;
        try {
            ClienteCCDTO filter = new ClienteCCDTO();
            list = clienteCCBusiness.find(filter);
            if (list != null && !list.isEmpty()) {

                RequestBuscadorCliente req = new RequestBuscadorCliente();
                req.setTipo(TipoParser.BUSCADOR_CLIENTES);
                req.setList(list);
                req.setNameFile("TestFileExport");
                StreamedContent data = excelFacade.exportarExcel(req);

                Assert.assertNotNull(data);
            }

            Assert.assertTrue(list.size() > 0);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }
    }

}
