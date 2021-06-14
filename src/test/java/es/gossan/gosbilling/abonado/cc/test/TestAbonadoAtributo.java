package es.gossan.gosbilling.abonado.cc.test;

import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.abonado.cc.business.IAbonadoAtributoCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestAbonadoAtributo {

    @Autowired(required = true)
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;

    private static long contador = 1l;

    @Test
    public void t00Create() {
        AbonadoAtributoCCDTO item = null;
        try {
            item = abonadoAtributoCCBusiness.create(createItem());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }

    @Test
    public void t10Update() {
        AbonadoAtributoCCDTO item = null;
        try {
            item = abonadoAtributoCCBusiness.create(createItem());
            item.setName("UPDATE_" + System.currentTimeMillis());
            item = abonadoAtributoCCBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }

    @Test
    public void t20Delete() {
        AbonadoAtributoCCDTO item = null;
        try {
            item = abonadoAtributoCCBusiness.create(createItem());
            abonadoAtributoCCBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<AbonadoAtributoCCDTO> list = null;
        try {
            list = abonadoAtributoCCBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<AbonadoAtributoCCDTO> list = null;
        try {
            AbonadoAtributoCCDTO dto = new AbonadoAtributoCCDTO();
            dto.setName("%a%");
            list = abonadoAtributoCCBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        AbonadoAtributoCCDTO item = null;
        AbonadoAtributoCCDTO searchit = null;
        try {
            item = abonadoAtributoCCBusiness.create(createItem());
            searchit = abonadoAtributoCCBusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getName());
        Assert.assertNotNull(searchit.getAbonado());
        Assert.assertNotNull(searchit.getAtributo());

        Assert.assertTrue(searchit.getId().equals(item.getId()));
        Assert.assertTrue(searchit.getName().equals(item.getName()));

    }

    private AbonadoAtributoCCDTO createItem() {
        AbonadoAtributoCCDTO item = new AbonadoAtributoCCDTO(43000102l, contador++, 1l, "VALOR_" + System.currentTimeMillis(), new Date());
        return item;
    }
}
