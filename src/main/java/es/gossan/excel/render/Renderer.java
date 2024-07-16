package es.gossan.excel.render;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;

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

    public ByteArrayOutputStream generarExcel(LibroExcelDTO libro) throws WriterExcelException {
        ByteArrayOutputStream resultado = null;
        if (libro != null) {
            try {
                IExcelWriter writer = new ExcelWriter(libro);
                XSSFWorkbook libroGenerado = null;

                if (libro.getListaHojas() != null && !libro.getListaHojas().isEmpty()) {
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
            } catch (WriterExcelException | IOException e) {
                throw new WriterExcelException(e.getMessage(), e);
            }
        } else {
            throw new WriterExcelException(BusinessErrorCode.ERROR_INTERNO.getCode());
        }
        return resultado;
    }

    private DecoradorExcelWriter generaDecorador(HojaExcelDTO hoja) throws WriterExcelException {
        DecoradorExcelWriter decorador = null;
        decorador = writerFactoria.obtenerWriter(hoja);
        return decorador;
    }

    public IExcelWriterFactoria getWriterFactoria() {
        return writerFactoria;
    }

    public void setWriterFactoria(IExcelWriterFactoria writerFactoria) {
        this.writerFactoria = writerFactoria;
    }

}
