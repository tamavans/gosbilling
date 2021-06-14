/**
 * 
 */
package es.gossan.gosbilling.clientes.cc.test;

import java.util.Date;
import java.util.List;
import java.util.Random;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.clientes.cc.business.IClienteAtributoCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestClienteAtributo {

    @Autowired(required = true)
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;

    @Test
    public void t00Create() {
        ClienteAtributoCCDTO item = null;
        try {
            item = clienteAtributoCCBusiness.create(createItem());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }

    @Test
    public void t10Update() {
        ClienteAtributoCCDTO item = null;
        try {
            item = clienteAtributoCCBusiness.create(createItem());
            item.setName("UPDATE_" + System.currentTimeMillis());
            item = clienteAtributoCCBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }

    @Test
    public void t20Delete() {
        ClienteAtributoCCDTO item = null;
        try {
            item = clienteAtributoCCBusiness.create(createItem());
            clienteAtributoCCBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<ClienteAtributoCCDTO> list = null;
        try {
            list = clienteAtributoCCBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<ClienteAtributoCCDTO> list = null;
        try {
            ClienteAtributoCCDTO dto = new ClienteAtributoCCDTO();
            dto.setName("%a%");
            list = clienteAtributoCCBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        ClienteAtributoCCDTO item = null;
        ClienteAtributoCCDTO searchit = null;
        try {
            item = clienteAtributoCCBusiness.create(createItem());

            searchit = clienteAtributoCCBusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getName());
        Assert.assertNotNull(searchit.getCliente());
        Assert.assertNotNull(searchit.getAtributo());

        Assert.assertTrue(searchit.getId().equals(item.getId()));
        Assert.assertTrue(searchit.getName().equals(item.getName()));

    }

    private ClienteAtributoCCDTO createItem() {
        ClienteAtributoCCDTO item = new ClienteAtributoCCDTO(Math.abs((new Random(90000)).nextInt() + 1l), 1l, 2l, 1l, "VALOR_"
                + System.currentTimeMillis(), new Date(), new Date());
        return item;
    }
}
