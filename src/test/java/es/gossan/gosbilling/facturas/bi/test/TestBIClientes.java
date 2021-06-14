package es.gossan.gosbilling.facturas.bi.test;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.facturas.bi.business.IClientesBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ClientesBIDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestBIClientes {

    @Autowired(required = true)
    private IClientesBIBusiness clientesBIBusiness;

    @Test
    public void t40FindAll() {
        List<ClientesBIDTO> list = null;
        try {
            list = clientesBIBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<ClientesBIDTO> list = null;
        try {
            ClientesBIDTO dto = new ClientesBIDTO();
            dto.setName("%a%");
            list = clientesBIBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        ClientesBIDTO item = null;
        try {
            item = new ClientesBIDTO(1l);

            item = clientesBIBusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getTxtNombre());
    }
}
