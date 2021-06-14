package es.gossan.gosbilling.ge.test;

import java.util.List;
import java.util.UUID;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.query.ge.business.IQueryGEBusiness;
import es.gossan.gosbilling.query.ge.dto.QueryGEDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestQueryGE {

    @Autowired(required = true)
    private IQueryGEBusiness queryGEBusiness;

    @Test
    public void t00Create() {
        QueryGEDTO item = null;
        try {
            item = queryGEBusiness.create(crearItem());
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    @Test
    public void t10Update() {
        QueryGEDTO item = null;
        try {
            item = queryGEBusiness.create(crearItem());
            item.setName("Update " + String.valueOf(System.currentTimeMillis()));
            item = queryGEBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }

    @Test
    public void t20Delete() {
        QueryGEDTO item = null;
        try {
            item = queryGEBusiness.create(crearItem());
            queryGEBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40Find() {
        List<QueryGEDTO> list = null;
        try {
            QueryGEDTO dto = new QueryGEDTO();
            dto.setName("%a%");
            list = queryGEBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindAll() {
        List<QueryGEDTO> list = null;
        try {
            list = queryGEBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    private QueryGEDTO crearItem() {
        es.gossan.gosbilling.query.ge.dto.QueryGEDTO item = new QueryGEDTO();
        item.setDescription("Descripción: " + UUID.randomUUID().toString());
        item.setName("TEST" + String.valueOf(System.nanoTime()));
        item.setTxtField("cod_cliente");
        item.setTxtQuery("select cod_cliente from cc_clientes");
        return item;
    }

}
