package es.gossan.gosbilling.almacen.cc.test;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.almacen.cc.business.IIVProveedorCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVProveedorCCDTO;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestIVProveedorCC {

    @Autowired(required = true)
    private IIVProveedorCCBusiness ivProveedorCCBusiness;

    /**
     * @return
     */
    private IVProveedorCCDTO createItem() {
        IVProveedorCCDTO item = new IVProveedorCCDTO(0l, "Test Nombre" + System.nanoTime(), "Contacto", "Dpto", "999123456", "123456999",
                "gossan@com.es", "cccccccc", new DireccionCCDTO(null), "observaciones");
        return item;
    }

    @Test
    public void t00Create() {
        IVProveedorCCDTO item = null;
        try {
            item = ivProveedorCCBusiness.create(createItem());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }

    @Test
    public void t10Update() {
        IVProveedorCCDTO item = null;
        IVProveedorCCDTO orig = null;
        try {
            orig = new IVProveedorCCDTO();
            item = ivProveedorCCBusiness.create(createItem());
            orig.setName(item.getName());
            item.setName("OHTER NAME UPDATE");

            item = ivProveedorCCBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
        Assert.assertTrue(!item.getName().equals(orig.getName()));
    }

    @Test
    public void t20Delete() {
        IVProveedorCCDTO item = null;
        try {
            item = ivProveedorCCBusiness.create(createItem());
            ivProveedorCCBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<IVProveedorCCDTO> list = null;
        try {
            list = ivProveedorCCBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<IVProveedorCCDTO> list = null;
        try {
            IVProveedorCCDTO dto = createItem();
            dto.setName("%t%");
            list = ivProveedorCCBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        IVProveedorCCDTO item = null;
        IVProveedorCCDTO searchit = null;
        try {
            item = ivProveedorCCBusiness.create(createItem());

            searchit = ivProveedorCCBusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getName());
        Assert.assertNotNull(searchit.getTxtContacto());

        Assert.assertTrue(searchit.getId().equals(item.getId()));

    }

    /**
     * @return the ivProveedorCCBusiness
     */
    public IIVProveedorCCBusiness getIvProveedorCCBusiness() {
        return ivProveedorCCBusiness;
    }

    /**
     * @param ivProveedorCCBusiness
     *            the ivProveedorCCBusiness to set
     */
    public void setIvProveedorCCBusiness(IIVProveedorCCBusiness ivProveedorCCBusiness) {
        this.ivProveedorCCBusiness = ivProveedorCCBusiness;
    }

}
