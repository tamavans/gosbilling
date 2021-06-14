package es.gossan.gosbilling.param.sp.test;

import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.param.sp.business.IAsignacionesSPBusiness;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestAsignacionesSP {

    @Autowired(required = true)
    private IAsignacionesSPBusiness asignacionesSPBusiness;

    // @Test
    public void t00Create() {
        AsignacionesSPDTO item = null;
        try {
            item = asignacionesSPBusiness.create(new AsignacionesSPDTO(0L, "TestPrueba" + (new Date()).toString(), null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    // @Test
    public void t10Update() {
        AsignacionesSPDTO item = null;
        try {
            item = asignacionesSPBusiness.create(new AsignacionesSPDTO(0L, "Antes de Actualizar_" + (new Date()).toString(), null));
            item.setName("Despues de actualizar" + (new Date()).toString());
            item.setEmail("mail@mail.es");
            item = asignacionesSPBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
        Assert.assertNotNull(item.getEmail());
    }

    // @Test
    public void t20Delete() {
        AsignacionesSPDTO item = null;
        try {
            item = asignacionesSPBusiness.create(new AsignacionesSPDTO(0L, "TO DEL " + (new Date()).toString(), null));
            asignacionesSPBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<AsignacionesSPDTO> list = null;
        try {
            list = asignacionesSPBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<AsignacionesSPDTO> list = null;
        try {
            list = asignacionesSPBusiness.find(new AsignacionesSPDTO(null, "%t%", null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        AsignacionesSPDTO item = null;
        AsignacionesSPDTO searchit = null;
        try {
            item = asignacionesSPBusiness.create(new AsignacionesSPDTO(0L, "SEARCH BY ID " + (new Date()).toString(), "mail@mail.gos.san"));

            searchit = asignacionesSPBusiness.findById(new AsignacionesSPDTO(item.getId(), null, null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getName());
        Assert.assertNotNull(searchit.getEmail());

        Assert.assertTrue(searchit.getId().equals(item.getId()));
        Assert.assertTrue(searchit.getName().equals(item.getName()));
        Assert.assertTrue(searchit.getEmail().equals(item.getEmail()));

    }

    @Test
    public void t40FindCombo() {
        List<AsignacionesSPDTO> list = null;
        try {
            list = asignacionesSPBusiness.getComboManager(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
        for (AsignacionesSPDTO item : list) {
            Assert.assertNotNull(item.getId());
            Assert.assertNotNull(item.getName());
        }
    }

    @Test
    public void t41FindCombo() {
        List<AsignacionesSPDTO> list = null;
        AsignacionesSPDTO ele = null;
        try {
            ele = asignacionesSPBusiness.create(new AsignacionesSPDTO(0L, "TestCombo" + (new Date()).toString(), null));
            list = asignacionesSPBusiness.getComboManager(ele);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
        for (AsignacionesSPDTO item : list) {
            Assert.assertFalse(item.getId().equals(ele.getId()));
        }
    }

    /**
     * @return the asignacionesSPBusiness
     */
    public IAsignacionesSPBusiness getAsignacionesSPBusiness() {
        return asignacionesSPBusiness;
    }

    /**
     * @param asignacionesSPBusiness
     *            the asignacionesSPBusiness to set
     */
    public void setAsignacionesSPBusiness(IAsignacionesSPBusiness asignacionesSPBusiness) {
        this.asignacionesSPBusiness = asignacionesSPBusiness;
    }

}
