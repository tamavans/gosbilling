package es.gossan.gosbilling.clientes.cc.test;

import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.clientes.cc.business.IGestionDocumentalCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalCCDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestGestionDocumental {

    @Autowired(required = true)
    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;

    @Test
    public void t00Create() {
        GestionDocumentalCCDTO item = null;
        try {
            item = gestionDocumentalCCBusiness.create(createItem());
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }

    @Test
    public void t10Update() {
        GestionDocumentalCCDTO item = null;
        try {
            item = gestionDocumentalCCBusiness.create(createItem());
            item.setName("UPDATE_" + System.currentTimeMillis());
            item = gestionDocumentalCCBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }

    @Test
    public void t20Delete() {
        GestionDocumentalCCDTO item = null;
        try {
            item = gestionDocumentalCCBusiness.create(createItem());
            gestionDocumentalCCBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<GestionDocumentalCCDTO> list = null;
        try {
            list = gestionDocumentalCCBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<GestionDocumentalCCDTO> list = null;
        try {
            GestionDocumentalCCDTO dto = new GestionDocumentalCCDTO();
            dto.setName("%a%");
            list = gestionDocumentalCCBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        GestionDocumentalCCDTO item = null;
        GestionDocumentalCCDTO searchit = null;
        try {
            item = gestionDocumentalCCBusiness.create(createItem());

            searchit = gestionDocumentalCCBusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getName());

        Assert.assertTrue(searchit.getId().equals(item.getId()));
        Assert.assertTrue(searchit.getName().equals(item.getName()));

    }

    private GestionDocumentalCCDTO createItem() {
        GestionDocumentalCCDTO item = new GestionDocumentalCCDTO();
        item.setCodCliente(102l);
        item.setDescription("Desc: " + System.currentTimeMillis());
        item.setFecFichero(new Date());
        item.setName("Name: " + System.nanoTime());
        item.setBinFichero("Esto es texto de Prueba para volcar en un campo BLOB".getBytes());
        return item;
    }
}
