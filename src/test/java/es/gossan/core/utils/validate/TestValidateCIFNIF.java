package es.gossan.core.utils.validate;

import org.assertj.core.api.Assertions;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class TestValidateCIFNIF {

    private String[] CIFValidos;
    private String[] CIFIncorrectos;

    private String[] NIFValidos;
    private String[] NIFIncorrectos;

    private String[] NIEValidos;
    private String[] NIEIncorrectos;

    @Before
    public void initData() {
        CIFValidos = new String[] { "C7770783D", "J0464147H", "D60944790", "A27459817", "E13557582", "N56194566", "U9604645C", "K0746619F",
                "Q8439342J", "P6377953B" };
        CIFIncorrectos = new String[] { "asdfadsf", "1", null, ".", "*", ".*^", "79311212J", "C7770783kkkkkk", "J0464147P", "D60944790asdf" };

        NIFValidos = new String[] { "79311212J", "70482079M", "26700453Y", "86856877E", "67086231S", "02010887C", "68207333M", "77266842K",
                "06808904F", "41667608A", "85417810L", "24889905H" };
        NIFIncorrectos = new String[] { "asdfadsf", "1", null, ".", "*", ".*^", "12345678", "70482079k", "70482079ksssss",
                "000000000000000000000000000" };

        NIEValidos = new String[] { "Z7556409V", "X2283761E", "Y7766868N", "X0140448X", "Y9259865X" };
        NIEIncorrectos = new String[] { "asdfadsf", "1", null, ".", "*", ".*^", "Z75564090", "X2283761L", "X2283761Lasdfasdfasdfasdf" };
    }

    @Test
    public void t001_CIF_Valid() {
        for (String item : CIFValidos) {
            Assert.assertTrue(ValidateCIFNIF.instance.validateCIF(item));
        }
    }

    @Test
    public void t002_CIF_NoValid() {
        for (String item : CIFIncorrectos) {
            Assert.assertFalse(ValidateCIFNIF.instance.validateCIF(item));
        }
    }

    @Test
    public void t003_NIF_Valid() {
        for (String item : NIFValidos) {
            Assert.assertTrue(ValidateCIFNIF.instance.validateNIF(item));
        }
    }

    @Test
    public void t004_NIF_NoValid() {
        for (String item : NIFIncorrectos) {
            Assert.assertFalse(ValidateCIFNIF.instance.validateNIF(item));
        }
    }

    @Test
    public void t005_NIE_Valid() {
        for (String item : NIEValidos) {
            Assert.assertTrue("Error al validar nie --> " + item, ValidateCIFNIF.instance.validateNIE(item));
        }
    }

    @Test
    public void t006_NIE_NoValid() {
        for (String item : NIEIncorrectos) {
            Assert.assertFalse("Error nie incorrecto como valido --> " + item, ValidateCIFNIF.instance.validateNIE(item));
        }
    }

    @Test
    public void validarNIFSize() {
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("")).isFalse();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("0")).isFalse();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("0T")).isFalse();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("00T")).isFalse();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("000T")).isFalse();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("0000T")).isFalse();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("00000T")).isFalse();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("000000T")).isFalse();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("0000000T")).isFalse();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("000000000T")).isFalse();
    }

    @Test
    public void validarNIFKLMDigitoControl() {
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("K0274801C")).isTrue();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("L0274801C")).isTrue();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("M0274801C")).isTrue();
    }

    @Test
    public void validarNIFKDosPrimerosDigitos() {
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("K0000000A")).isFalse();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("K0100000L")).isTrue();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("K5600000Y")).isTrue();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("K5700000W")).isFalse();
    }

    @Test
    public void validarNIFLDosPrimerosDigitos() {
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("L0000000A")).isFalse();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("L0100000L")).isTrue();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("L5600000Y")).isTrue();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("L5700000W")).isFalse();
    }

    @Test
    public void validarNIFMDosPrimerosDigitos() {
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("M0000000A")).isFalse();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("M0100000L")).isTrue();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("M5600000Y")).isTrue();
        Assertions.assertThat(ValidateCIFNIF.instance.validateNIF("M5700000W")).isFalse();
    }
}
