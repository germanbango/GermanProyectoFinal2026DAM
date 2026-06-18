package com.ProyectoFinalDAM.biblioteca.utiles;

import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperExportManager;

@Service
public class InformeJasper {

    @Autowired
    private DataSource dataSource;

    public void mostrarInformeAlquileres() {
        try {
            InputStream jasper = new ClassPathResource("LibrosAlquilados.jasper")
                    .getInputStream();

            Map<String, Object> parametros = new HashMap<>();

            try (Connection conexion = dataSource.getConnection()) {
                JasperPrint jasperPrint = JasperFillManager.fillReport(
                        jasper, parametros, conexion);

                String ruta = System.getProperty("user.home") + java.io.File.separator
                        + "Desktop" + java.io.File.separator + "InformeAlquileres.pdf";

                JasperExportManager.exportReportToPdfFile(jasperPrint, ruta);

                java.awt.Desktop.getDesktop().open(new java.io.File(ruta));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}