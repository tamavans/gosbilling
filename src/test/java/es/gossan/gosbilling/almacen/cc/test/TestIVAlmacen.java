package es.gossan.gosbilling.almacen.cc.test;

import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.almacen.cc.business.IIVAlmacenCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVAlmacenCCDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestIVAlmacen {

    @Autowired(required = true)
    private IIVAlmacenCCBusiness ivAlmacenCCBusiness;

    @Test
    public void t00Create() {
        IVAlmacenCCDTO item = null;
        try {
            item = ivAlmacenCCBusiness.create(new IVAlmacenCCDTO(0L, "TestPrueba" + (new Date()).toString(), null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    @Test
    public void t10Update() {
        IVAlmacenCCDTO item = null;
        try {
            item = ivAlmacenCCBusiness.create(new IVAlmacenCCDTO(0L, "Antes de Actualizar_" + (new Date()).toString(), null));
            item.setDescription("descripción");
            item.setName("Despues de actualizar" + (new Date()).toString());
            item = ivAlmacenCCBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    @Test
    public void t20Delete() {
        IVAlmacenCCDTO item = null;
        try {
            item = ivAlmacenCCBusiness.create(new IVAlmacenCCDTO(0L, "TO DEL " + (new Date()).toString(), null));
            ivAlmacenCCBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<IVAlmacenCCDTO> list = null;
        try {
            list = ivAlmacenCCBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<IVAlmacenCCDTO> list = null;
        try {
            list = ivAlmacenCCBusiness.find(new IVAlmacenCCDTO(null, "%t%", null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        IVAlmacenCCDTO item = null;
        IVAlmacenCCDTO searchit = null;
        try {
            item = ivAlmacenCCBusiness.create(new IVAlmacenCCDTO(0L, "SEARCH BY ID " + (new Date()).toString(), "desc"));

            searchit = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(item.getId(), null, null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getName());
        Assert.assertNotNull(searchit.getDescription());

        Assert.assertTrue(searchit.getId().equals(item.getId()));
        Assert.assertTrue(searchit.getName().equals(item.getName()));
        Assert.assertTrue(searchit.getDescription().equals(item.getDescription()));
    }

}
