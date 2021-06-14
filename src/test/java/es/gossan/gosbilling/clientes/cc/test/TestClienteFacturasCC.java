package es.gossan.gosbilling.clientes.cc.test;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.clientes.cc.business.IClienteFacturasCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteFacturasCCDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestClienteFacturasCC {

    @Autowired(required = true)
    private IClienteFacturasCCBusiness clienteFacturasCCBusiness;

    @Test
    public void t40FindAll() {
        List<ClienteFacturasCCDTO> list = null;
        try {
            list = clienteFacturasCCBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<ClienteFacturasCCDTO> list = null;
        try {
            ClienteFacturasCCDTO dto = new ClienteFacturasCCDTO();
            dto.setName("%a%");
            dto.setCliente(new ClienteCCDTO());
            dto.getCliente().setId(400l);
            list = clienteFacturasCCBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

}
