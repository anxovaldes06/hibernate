package es.aula.sakila;

import es.aula.sakila.datos.CatalogoHibernate;
import es.aula.sakila.ui.Ventana;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                CatalogoHibernate catalogo = new CatalogoHibernate();
                Ventana ventana = new Ventana(catalogo, catalogo::close);
                ventana.setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        null,
                        "No se pudo conectar con la base de datos:\n" + e.getMessage(),
                        "Error de inicio · Sakila",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}