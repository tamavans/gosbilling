package es.gossan.gosbilling.direcciones;

import java.util.List;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.direccion.cc.business.IDireccionCCBusiness;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.ProvinciaGEDTO;
import junit.framework.Assert;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestDirecciones {

    @Autowired(required = true)
    private IDireccionCCBusiness direccionCCBusiness;

    /**
     * @return
     */
    private DireccionCCDTO crearObjeto() {
        DireccionCCDTO dir = new DireccionCCDTO();
        dir.setCodPostal("30600");
        dir.setDescription("TEST_" + System.currentTimeMillis());
        dir.getLocalidad().setPaisGEDTO(new PaisGEDTO(340l, null, null));
        dir.getLocalidad().setProvinciaGEDTO(new ProvinciaGEDTO(30l, null, null));
        dir.getLocalidad().setId(30600l);
        dir.getTipoCalle().setId(1l);
        dir.getTipoDireccion().setId(1l);
        dir.setTxtBloque("BLQ 1");
        dir.setTxtCalle("CALLE_" + System.currentTimeMillis());
        // dir.setTxtCoordenadas("COOR_X_Y");
        dir.setTxtEscalera("ESC_1");
        dir.setTxtNumero("NUM_1");
        dir.setTxtObservaciones("OBS");
        dir.setTxtPlanta("Planta");
        dir.setTxtPuerta("Puerta");

        return dir;
    }

    @Test
    public void t00Create() {
        DireccionCCDTO item = null;
        try {
            item = direccionCCBusiness.create(crearObjeto());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getTxtCalle());
        Assert.assertNotNull(item.getLocalidad());
    }

    @Test
    public void t10Update() {
        DireccionCCDTO item = null;
        try {
            item = direccionCCBusiness.create(crearObjeto());
            item.setTxtCalle("NOMBRE CALLE ACTUaLIZADA_" + System.currentTimeMillis());
            item = direccionCCBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getTxtCalle());
        Assert.assertNotNull(item.getLocalidad());
    }

    @Test
    public void t20Delete() {
        DireccionCCDTO item = null;
        try {
            item = direccionCCBusiness.create(crearObjeto());
            direccionCCBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<DireccionCCDTO> list = null;
        try {
            list = direccionCCBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<DireccionCCDTO> list = null;
        try {
            DireccionCCDTO direccion = new DireccionCCDTO();
            direccion.setTxtCalle("%");
            direccion.getLocalidad().setId(30600l);
            list = direccionCCBusiness.find(direccion);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        DireccionCCDTO item = null;
        DireccionCCDTO searchit = null;
        try {
            item = direccionCCBusiness.create(crearObjeto());
            searchit = new DireccionCCDTO();
            searchit.setId(item.getId());
            searchit = UtilsEnum.instance.clone(direccionCCBusiness.findById(searchit));

        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getTxtCalle());

        Assert.assertTrue(searchit.getTxtCalle().equals(item.getTxtCalle()));
        Assert.assertTrue(searchit.getLocalidad().getId().equals(item.getLocalidad().getId()));

    }

    /**
     * @return the direccionCCBusiness
     */
    public IDireccionCCBusiness getDireccionCCBusiness() {
        return direccionCCBusiness;
    }

    /**
     * @param direccionCCBusiness
     *            the direccionCCBusiness to set
     */
    public void setDireccionCCBusiness(IDireccionCCBusiness direccionCCBusiness) {
        this.direccionCCBusiness = direccionCCBusiness;
    }
}
