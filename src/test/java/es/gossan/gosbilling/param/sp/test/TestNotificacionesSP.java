/**
 * 
 */
package es.gossan.gosbilling.param.sp.test;

import java.util.List;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.param.sp.business.INotificacionesSPBusiness;
import es.gossan.gosbilling.param.sp.dto.NotificacionesSPDTO;
import junit.framework.Assert;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestNotificacionesSP {

    @Autowired(required = true)
    private INotificacionesSPBusiness notificacionesSPBusiness;

    @Test
    public void t00Create() {
        NotificacionesSPDTO item = null;
        try {
            item = notificacionesSPBusiness.create(new NotificacionesSPDTO(0L, 8L, 1L, 4L, "FACTURA.xml", 140, null, null, null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }

    @Test
    public void t10Update() {
        NotificacionesSPDTO item = null;
        try {
            item = notificacionesSPBusiness.create(new NotificacionesSPDTO(0L, 8L, 1L, 4L, "FACTURA.xml", null, null, null, null));
            item.setNumPag(15);
            item = notificacionesSPBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getNumPag());
    }

    @Test
    public void t20Delete() {
        NotificacionesSPDTO item = null;
        try {
            item = notificacionesSPBusiness.create(new NotificacionesSPDTO(0L, 8L, 1L, 4L, "FACTURA.xml", null, null, null, null));
            notificacionesSPBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<NotificacionesSPDTO> list = null;
        try {
            list = notificacionesSPBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<NotificacionesSPDTO> list = null;
        try {
            list = notificacionesSPBusiness.find(new NotificacionesSPDTO());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        NotificacionesSPDTO item = null;
        NotificacionesSPDTO findID = null;
        NotificacionesSPDTO searchit = null;
        try {
            item = notificacionesSPBusiness.create(new NotificacionesSPDTO(0L, 8L, 1L, 4L, "FACTURA.xml", 1200, null, null, null));
            findID = new NotificacionesSPDTO();
            findID.setId(item.getId());
            searchit = notificacionesSPBusiness.findById(findID);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getNumPag());

        Assert.assertTrue(searchit.getId().equals(item.getId()));
        Assert.assertTrue(searchit.getNumPag().equals(item.getNumPag()));

    }

    /**
     * @return the notificacionesSPBusiness
     */
    public INotificacionesSPBusiness getNotificacionesSPBusiness() {
        return notificacionesSPBusiness;
    }

    /**
     * @param notificacionesSPBusiness
     *            the notificacionesSPBusiness to set
     */
    public void setNotificacionesSPBusiness(INotificacionesSPBusiness notificacionesSPBusiness) {
        this.notificacionesSPBusiness = notificacionesSPBusiness;
    }

}
