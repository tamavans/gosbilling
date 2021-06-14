/**
 * 
 */
package es.gossan.gosbilling.param.sp.test;

import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.param.sp.business.IEstadosSPBusiness;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestEstadosSP {

    @Autowired(required = true)
    private IEstadosSPBusiness estadosSPBusiness;

    @Test
    public void t00Create() {
        EstadosSPDTO item = null;
        try {
            item = estadosSPBusiness.create(new EstadosSPDTO(0L, "TestPrueba" + (new Date()).toString(), null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    @Test
    public void t10Update() {
        EstadosSPDTO item = null;
        try {
            item = estadosSPBusiness.create(new EstadosSPDTO(0L, "Antes de Actualizar_" + (new Date()).toString(), null));
            item.setName("Despues de actualizar" + (new Date()).toString());
            item.setOrder(15);
            item = estadosSPBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
        Assert.assertNotNull(item.getOrder());
    }

    @Test
    public void t20Delete() {
        EstadosSPDTO item = null;
        try {
            item = estadosSPBusiness.create(new EstadosSPDTO(0L, "TO DEL " + (new Date()).toString(), null));
            estadosSPBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<EstadosSPDTO> list = null;
        try {
            list = estadosSPBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<EstadosSPDTO> list = null;
        try {
            list = estadosSPBusiness.find(new EstadosSPDTO(null, "%t%", null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        EstadosSPDTO item = null;
        EstadosSPDTO searchit = null;
        try {
            item = estadosSPBusiness.create(new EstadosSPDTO(0L, "SEARCH BY ID " + (new Date()).toString(), 1));

            searchit = estadosSPBusiness.findById(new EstadosSPDTO(item.getId(), null, null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getName());
        Assert.assertNotNull(searchit.getOrder());

        Assert.assertTrue(searchit.getId().equals(item.getId()));
        Assert.assertTrue(searchit.getName().equals(item.getName()));
        Assert.assertTrue(searchit.getOrder().equals(item.getOrder()));

    }

    /**
     * @return the estadosSPBusiness
     */
    public IEstadosSPBusiness getEstadosSPBusiness() {
        return estadosSPBusiness;
    }

    /**
     * @param estadosSPBusiness
     *            the estadosSPBusiness to set
     */
    public void setEstadosSPBusiness(IEstadosSPBusiness estadosSPBusiness) {
        this.estadosSPBusiness = estadosSPBusiness;
    }

}
