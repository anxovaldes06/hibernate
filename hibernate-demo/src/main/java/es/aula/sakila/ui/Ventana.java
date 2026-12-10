package es.aula.sakila.ui;

import es.aula.sakila.datos.Catalogo;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public final class Ventana extends JFrame {

    private final FormularioPeliculas formulario;

    public Ventana(Catalogo catalogo, Runnable alCerrar) {
        super("Gestión de Catálogo · Sakila");
        this.formulario = new FormularioPeliculas(catalogo);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());
        add(formulario, BorderLayout.CENTER);

        setMinimumSize(new Dimension(920, 540));
        setSize(1020, 600);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                formulario.iniciar();
            }

            @Override
            public void windowClosing(WindowEvent e) {
                if (formulario.estaOcupado()) {
                    JOptionPane.showMessageDialog(
                            Ventana.this,
                            "Hay una operación en curso. Espera a que termine antes de cerrar.",
                            "Operación en curso",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }
                if (alCerrar != null) {
                    alCerrar.run();
                }
                dispose();
            }
        });
    }
}