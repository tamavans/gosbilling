package es.gossan.gosbilling.almacen.cc.test;

import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.almacen.cc.business.IIVStocksCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksCCDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestIVStocks {

    @Autowired(required = true)
    private IIVStocksCCBusiness ivStocksBusiness;

    @Test
    public void t00Create() {
        IVStocksCCDTO item = null;
        try {
            item = ivStocksBusiness.create(createEntity());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getArticulo());
        Assert.assertNotNull(item.getAlmacen());
        Assert.assertNotNull(item.getArticulo().getId());
        Assert.assertNotNull(item.getAlmacen().getId());
    }

    /**
     * @return
     */
    private IVStocksCCDTO createEntity() {
        return new IVStocksCCDTO(7l, 12l, 50d, "Alta");
    }

    @Test
    public void t10Update() {
        IVStocksCCDTO item = null;
        try {
            item = createEntity();
            item.setSituacion("Despues de actualizar" + (new Date()).toString());
            item.setUnidades(100d);
            item = ivStocksBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getArticulo());
        Assert.assertNotNull(item.getAlmacen());
        Assert.assertNotNull(item.getArticulo().getId());
        Assert.assertNotNull(item.getAlmacen().getId());
        Assert.assertNotNull(item.getSituacion());
        Assert.assertNotNull(item.getUnidades());

    }

    public void t20Delete() {
        IVStocksCCDTO item = null;
        try {
            item = ivStocksBusiness.create(createEntity());
            ivStocksBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<IVStocksCCDTO> list = null;
        try {
            list = ivStocksBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<IVStocksCCDTO> list = null;
        IVStocksCCDTO filter = new IVStocksCCDTO();
        try {
            filter.setArticulo(new IVArticulosCCDTO(null, "%"));
            list = ivStocksBusiness.find(filter);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        IVStocksCCDTO item = null;
        IVStocksCCDTO searchit = null;
        try {
            item = createEntity();
            item.getArticulo().setId(2l);
            searchit = ivStocksBusiness.findById(new IVStocksCCDTO(item.getAlmacen().getId(), item.getArticulo().getId()));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getArticulo());
        Assert.assertNotNull(searchit.getAlmacen());
        Assert.assertNotNull(searchit.getArticulo().getId());
        Assert.assertNotNull(searchit.getAlmacen().getId());
        Assert.assertNotNull(searchit.getSituacion());
        Assert.assertNotNull(searchit.getUnidades());

        Assert.assertTrue(searchit.getArticulo().getId().equals(item.getArticulo().getId()));
        Assert.assertTrue(searchit.getAlmacen().getId().equals(item.getAlmacen().getId()));
        Assert.assertTrue(searchit.getSituacion().equals(item.getSituacion()));
    }

}
