package es.gossan.excel.estilos;

import org.apache.poi.hssf.usermodel.HSSFCell;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.excel.estilos.basic.EstiloAlineacionIzquierda;
import es.gossan.excel.estilos.basic.EstiloCabecera;
import es.gossan.excel.estilos.basic.EstiloCelda;
import es.gossan.excel.estilos.basic.EstiloDato;
import es.gossan.excel.estilos.basic.EstiloDatoIzq;
import es.gossan.excel.estilos.basic.EstiloFecha;
import es.gossan.excel.estilos.basic.EstiloImagen;
import es.gossan.excel.estilos.basic.EstiloNumerico;
import es.gossan.excel.estilos.basic.EstiloNumericoDecimal;
import es.gossan.excel.exception.EstiloException;

public class EstilosFacade implements IEstilosFacade {

    /**
     * Atributo IEstilo que contiene el estilo anidado.
     */
    private IEstilo componente;

    /**
     * Método que aplica estilos a una celda, segun el tipo indicado por un enumerado.
     * 
     * @param celda
     * @throws EstiloException
     */
    public void aplicarEstilos(TipoEstilo tipo, HSSFCell celda) throws EstiloException {
        if (tipo != null && celda != null) {
            componente = new EstiloCelda();

            switch (tipo) {
                case CABECERA:
                    anidarEstiloCabecera();
                    break;
                case DATOS:
                    anidarEstiloDato();
                    break;
                case DATOS_IZQ:
                    anidarEstiloDatoIzq();
                    break;
                case EMPTY_DATOS:
                    anidarEstiloDato();
                    break;
                case FECHA:
                    anidarEstiloFecha();
                    break;
                case DATOS_FECHA:
                    anidarEstiloDato();
                    anidarEstiloFecha();
                    break;
                case DATOS_NUMERICOS:
                    anidarEstiloDato();
                    anidarEstiloNumero();
                    break;
                case DATOS_NUMERICOS_DECIMAL:
                    anidarEstiloDato();
                    anidarEstiloNumeroDec();
                    break;
                case IMAGEN:
                    anidarEstiloImagen();
                    break;
                default:
                    break;
            }

            anidarEstiloAlineacionIzquierda();

            componente.aplicarEstilos(celda);
        } else {
            throw new EstiloException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode());
        }

    }

    /**
     * Método que anida un componente para aplicar el estilo Imagen.
     */
    private void anidarEstiloImagen() {
        EstiloCeldaDecorador estiloCeldaImagen = new EstiloImagen();
        estiloCeldaImagen.setComponent(componente);
        componente = estiloCeldaImagen;
    }

    /**
     * Método que anida un componente para aplicar el estilo Número.
     */
    private void anidarEstiloNumero() {
        EstiloCeldaDecorador estiloCeldaDecoNum = new EstiloNumerico();
        estiloCeldaDecoNum.setComponent(componente);
        componente = estiloCeldaDecoNum;
    }

    /**
     * Método que anida un componente para aplicar el estilo Número.
     */
    private void anidarEstiloNumeroDec() {
        EstiloCeldaDecorador estiloCeldaDecoNum = new EstiloNumericoDecimal();
        estiloCeldaDecoNum.setComponent(componente);
        componente = estiloCeldaDecoNum;
    }

    /**
     * Método que anida un componente para aplicar el estilo Fecha.
     */
    private void anidarEstiloFecha() {
        EstiloCeldaDecorador estiloCeldaDecoFecha = new EstiloFecha();
        estiloCeldaDecoFecha.setComponent(componente);
        componente = estiloCeldaDecoFecha;
    }

    /**
     * Método que anida un componente para aplicar el estilo Dato.
     */
    private void anidarEstiloDato() {
        EstiloCeldaDecorador estiloCeldaDecorador = new EstiloDato();
        estiloCeldaDecorador.setComponent(componente);
        componente = estiloCeldaDecorador;
    }

    /**
     * Método que anida un componente para aplicar el estilo Dato.
     */
    private void anidarEstiloDatoIzq() {
        EstiloCeldaDecorador estiloCeldaDecorador = new EstiloDatoIzq();
        estiloCeldaDecorador.setComponent(componente);
        componente = estiloCeldaDecorador;
    }

    /**
     * Método que anida un componente para aplicar el estilo Cabecera.
     */
    private void anidarEstiloCabecera() {
        EstiloCeldaDecorador estiloCeldaDecorador = new EstiloCabecera();
        estiloCeldaDecorador.setComponent(componente);
        componente = estiloCeldaDecorador;
    }

    private void anidarEstiloAlineacionIzquierda() {
        EstiloCeldaDecorador estiloCeldaDecorador = new EstiloAlineacionIzquierda();
        estiloCeldaDecorador.setComponent(componente);
        componente = estiloCeldaDecorador;
    }
}
