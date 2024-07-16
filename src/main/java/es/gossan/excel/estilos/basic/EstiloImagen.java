package es.gossan.excel.estilos.basic;

import org.apache.poi.xssf.usermodel.XSSFCell;

import es.gossan.excel.estilos.EstiloCeldaDecorador;

public class EstiloImagen extends EstiloCeldaDecorador {

    @Override
    public XSSFCell aplicarEstilos(XSSFCell celda) {
        celda = this.getComponent().aplicarEstilos(celda);
        return celda;
    }

}
