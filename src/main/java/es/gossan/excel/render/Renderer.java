package es.gossan.excel.render;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.excel.dto.HojaExcelDTO;
import es.gossan.excel.dto.LibroExcelDTO;
import es.gossan.excel.exception.WriterExcelException;
import es.gossan.excel.render.decoradores.DecoradorExcelWriter;
import es.gossan.excel.render.decoradores.ExcelWriter;
import es.gossan.excel.render.decoradores.IExcelWriter;

public class Renderer implements IRenderer {

    /**
     * Atributo factoria para obtener los writers necesarios en cada caso.
     */
    private IExcelWriterFactoria writerFactoria;

    /**
     * Método que genera una excel a partir de un objeto LibroExcel.
     * 
     * @return InputStream
     * @throws WriterExcelException
     */
    public ByteArrayOutputStream generarExcel(LibroExcelDTO libro) throws WriterExcelException {
        ByteArrayOutputStream resultado = null;
        if (libro != null) {
            try {
                IExcelWriter writer = new ExcelWriter(libro);
                HSSFWorkbook libroGenerado = null;

                if (libro != null && libro.getListaHojas() != null && !libro.getListaHojas().isEmpty()) {
                    for (HojaExcelDTO hoja : libro.getListaHojas()) {
                        DecoradorExcelWriter decorador = generaDecorador(hoja);
                        decorador.setWriter(writer);
                        decorador.establecerHojaTrabajo(hoja);
                        writer = decorador;
                    }
                }
                libroGenerado = writer.escribeDatos();

                resultado = new ByteArrayOutputStream();
                if (libroGenerado != null) {
                    libroGenerado.write(resultado);
                    resultado.close();
                }
            } catch (WriterExcelException e) {
                throw new WriterExcelException(e.getMessage(), e);
            } catch (IOException e) {
                throw new WriterExcelException(e.getMessage(), e);
            }
        } else {
            throw new WriterExcelException(BusinessErrorCode.ERROR_INTERNO.getCode());
        }
        return resultado;
    }

    /**
     * Obtiene un decorador llamando a la factoria, a partir de una hoja excel.
     * 
     * @param hoja
     * @return DecoradorExcelWriter
     * @throws WriterExcelException
     */
    private DecoradorExcelWriter generaDecorador(HojaExcelDTO hoja) throws WriterExcelException {
        DecoradorExcelWriter decorador = null;
        decorador = writerFactoria.obtenerWriter(hoja);
        return decorador;
    }

    /**
     * @return the writerFactoria
     */
    public IExcelWriterFactoria getWriterFactoria() {
        return writerFactoria;
    }

    /**
     * @param writerFactoria
     *            the writerFactoria to set
     */
    public void setWriterFactoria(IExcelWriterFactoria writerFactoria) {
        this.writerFactoria = writerFactoria;
    }

}
