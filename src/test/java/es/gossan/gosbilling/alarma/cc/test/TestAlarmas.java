package es.gossan.gosbilling.alarma.cc.test;

import java.util.Date;
import java.util.List;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.alarmas.ra.business.IAlarmasRABusiness;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmaBoolEjecutadoEnum;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import junit.framework.Assert;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestAlarmas {

    private static final long COD_PERIODO = 1l;
    private static final long COD_CLIENTE = 33l;

    @Autowired(required = true)
    private IAlarmasRABusiness alarmasRABusiness;

    /**
     * @return
     */
    private AlarmasRADTO crearObjeto() {
        AlarmasRADTO a = new AlarmasRADTO();
        a.setCliente(new ClienteCCDTO(COD_CLIENTE));
        a.setPeriodo(new PeriodosBIDTO(COD_PERIODO));
        a.setBoolCorteSoftsitch(1);
        a.setBoolEjecutadoEnum(AlarmaBoolEjecutadoEnum.PROCESADA);
        a.setCodPreaviso24(1);
        a.setCodPreaviso48(1);
        a.setCodPreaviso72(1);
        a.setCodTipAlarma(1l);
        a.setFecAviso(new Date());
        a.setFecEjecucion(new Date());
        a.setFecIntro(new Date());
        a.setImpAlarma(1.2d);
        a.setNumCaducidad(12l);
        a.setNumIntentosSnmp(1l);
        a.setTxtDirmail("asdf@asdf.es");
        a.setTxtSubject("adsfasdfads");
        a.setTxtTexto("txt....");

        return a;
    }

    @Test
    public void t00Create() {
        AlarmasRADTO item = null;
        try {
            item = alarmasRABusiness.create(crearObjeto());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t10Update() {
        AlarmasRADTO item = null;
        try {
            item = alarmasRABusiness.create(crearObjeto());
            item.setTxtDirmail("olabi@laba.es");
            item = alarmasRABusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t20Delete() {
        AlarmasRADTO item = null;
        try {
            item = alarmasRABusiness.create(crearObjeto());
            alarmasRABusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<AlarmasRADTO> list = null;
        try {
            list = alarmasRABusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<AlarmasRADTO> list = null;
        try {
            AlarmasRADTO filtro = new AlarmasRADTO();
            filtro.setCliente(new ClienteCCDTO(COD_CLIENTE));
            list = alarmasRABusiness.find(filtro);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        AlarmasRADTO item = null;
        AlarmasRADTO searchit = null;
        try {
            item = alarmasRABusiness.create(crearObjeto());
            searchit = alarmasRABusiness.findById(item);

        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);

    }
}
