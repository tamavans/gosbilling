package es.gossan.gosbilling.bi.test;

import java.util.List;
import java.util.UUID;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.facturas.bi.bean.TiposCicloEnum;
import es.gossan.gosbilling.facturas.bi.business.ICiclosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestCiclosBI {

    @Autowired(required = true)
    private ICiclosBIBusiness ciclosBIBusiness;

    private CiclosBIDTO crearItem() {
        CiclosBIDTO item = new CiclosBIDTO();
        String name = UUID.randomUUID().toString();
        if (name.length() > 100) {
            name = name.substring(0, 100);
        }
        item.setName(name);
        item.setPeriodicidad(TiposCicloEnum.ANUAL.getValor());
        return item;
    }

    @Test
    public void t00Create() {
        CiclosBIDTO item = null;
        try {
            item = ciclosBIBusiness.create(crearItem());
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
        CiclosBIDTO item = null;
        try {
            item = ciclosBIBusiness.create(crearItem());
            item.setPeriodicidad(TiposCicloEnum.SEMANAL.getValor());
            item.setName("Update " + String.valueOf(System.currentTimeMillis()));
            item = ciclosBIBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }

    @Test
    public void t20Delete() {
        CiclosBIDTO item = null;
        try {
            item = ciclosBIBusiness.create(crearItem());
            ciclosBIBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<CiclosBIDTO> list = null;
        try {
            list = ciclosBIBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<CiclosBIDTO> list = null;
        try {
            CiclosBIDTO dto = new CiclosBIDTO();
            dto.setName("%e%");
            list = ciclosBIBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        CiclosBIDTO item = null;
        try {
            item = new CiclosBIDTO(1l);
            item = ciclosBIBusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }
}
