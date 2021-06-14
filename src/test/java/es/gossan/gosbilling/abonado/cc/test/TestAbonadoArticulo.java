package es.gossan.gosbilling.abonado.cc.test;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.abonado.cc.business.IAbonadoArticuloCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestAbonadoArticulo {

    @Autowired(required = true)
    private IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness;

    @Test
    public void t00Create() {
        AbonadoArticuloCCDTO item = null;
        try {
            item = abonadoArticuloCCBusiness.create(createItem());
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }

    @Test
    public void t10Update() {
        AbonadoArticuloCCDTO item = null;
        try {
            item = abonadoArticuloCCBusiness.create(createItem());
            item.setName("UPDATE_" + System.currentTimeMillis());
            item = abonadoArticuloCCBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }

    @Test
    public void t20Delete() {
        AbonadoArticuloCCDTO item = null;
        try {
            item = abonadoArticuloCCBusiness.create(createItem());
            abonadoArticuloCCBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<AbonadoArticuloCCDTO> list = null;
        try {
            list = abonadoArticuloCCBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<AbonadoArticuloCCDTO> list = null;
        try {
            AbonadoArticuloCCDTO dto = new AbonadoArticuloCCDTO();
            dto.setName("%a%");
            list = abonadoArticuloCCBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        AbonadoArticuloCCDTO item = null;
        AbonadoArticuloCCDTO searchit = null;
        try {
            item = abonadoArticuloCCBusiness.create(createItem());
            searchit = abonadoArticuloCCBusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getArticulo());
        Assert.assertNotNull(searchit.getAbonado());

        Assert.assertTrue(searchit.getId().equals(item.getId()));
    }

    private AbonadoArticuloCCDTO createItem() {
        AbonadoArticuloCCDTO item = new AbonadoArticuloCCDTO();

        item.setAbonado(new AbonadosCCDTO(1l));
        item.setArticulo(new IVArticulosCCDTO(1l, null));
        item.setBoolPermiteTimeOut(1);
        item.setIndSnmpCiclico(0);
        item.setNumReintentosSnmp(0l);
        item.setNumSegundosCiclo(0l);
        // item.setId((long) Math.abs(RandomUtils.nextInt()));

        return item;
    }

}
