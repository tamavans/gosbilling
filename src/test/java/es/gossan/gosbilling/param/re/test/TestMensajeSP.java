/**
 * 
 */
package es.gossan.gosbilling.param.re.test;

import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.param.sp.business.IMensajesSPBusiness;
import es.gossan.gosbilling.param.sp.dto.MensajesSPDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestMensajeSP {

    @Autowired(required = true)
    private IMensajesSPBusiness mensajesSPBusiness;

    @Test
    public void t00Create() {
        MensajesSPDTO item = null;
        try {
            item = mensajesSPBusiness.create(new MensajesSPDTO(0L, "TestPrueba" + (new Date()).toString()));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    @Test
    public void t10Update() {
        MensajesSPDTO item = null;
        try {
            item = mensajesSPBusiness.create(new MensajesSPDTO(0L, "Antes de Actualizar_" + (new Date()).toString()));
            item.setName("Despues de actualizar" + (new Date()).toString());
            item = mensajesSPBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    @Test
    public void t20Delete() {
        MensajesSPDTO item = null;
        try {
            item = mensajesSPBusiness.create(new MensajesSPDTO(0L, "TO DEL " + (new Date()).toString()));
            mensajesSPBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<MensajesSPDTO> list = null;
        try {
            list = mensajesSPBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<MensajesSPDTO> list = null;
        try {
            list = mensajesSPBusiness.find(new MensajesSPDTO(null, "%t%"));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        MensajesSPDTO item = null;
        MensajesSPDTO searchit = null;
        try {
            item = mensajesSPBusiness.create(new MensajesSPDTO(0L, "SEARCH BY ID " + (new Date()).toString()));

            searchit = mensajesSPBusiness.findById(new MensajesSPDTO(item.getId(), null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getName());

        Assert.assertTrue(searchit.getId().equals(item.getId()));
        Assert.assertTrue(searchit.getName().equals(item.getName()));

    }

    /**
     * @return the mensajesSPBusiness
     */
    public IMensajesSPBusiness getMensajesSPBusiness() {
        return mensajesSPBusiness;
    }

    /**
     * @param mensajesSPBusiness
     *            the mensajesSPBusiness to set
     */
    public void setMensajesSPBusiness(IMensajesSPBusiness mensajesSPBusiness) {
        this.mensajesSPBusiness = mensajesSPBusiness;
    }

}
