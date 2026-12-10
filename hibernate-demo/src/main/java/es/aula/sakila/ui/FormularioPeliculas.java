package es.aula.sakila.ui;
import es.aula.sakila.datos.*;
import es.aula.sakila.datos.Datos.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public final class FormularioPeliculas extends JPanel {
    private final Catalogo catalogo;
    private boolean ocupado;
    private Detalle actual;
    private final JComboBox<Opcion> filtro=new JComboBox<>();
    private final JComboBox<Opcion> categoria=new JComboBox<>();
    private final JButton buscar=new JButton("Buscar");
    private final JButton guardar=new JButton("Guardar");
    private final JButton cancelar=new JButton("Cancelar");
    private final JButton recargar=new JButton("Recargar");
    private final JTextField titulo=new JTextField();
    private final JTextField idioma=new JTextField();
    private final JTextField tarifa=new JTextField();
    private final JSpinner dias=new JSpinner(new SpinnerNumberModel(1,1,30,1));
    private final DefaultListModel<Opcion> categoriasActuales=new DefaultListModel<>();
    private final JLabel estado=new JLabel("Preparado");
    private final DefaultTableModel modelo=new DefaultTableModel(new Object[]{"ID","Título","Idioma","Tarifa"},0) {
        @Override public boolean isCellEditable(int r,int c) { return false; }
        @Override public Class<?> getColumnClass(int c) { return c==0?Integer.class:c==3?BigDecimal.class:String.class; }
    };
    private final JTable tabla=new JTable(modelo);
    public FormularioPeliculas(Catalogo catalogo) {
        super(new BorderLayout(12,12));this.catalogo=catalogo;
        setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        tabla.setName("peliculas");tarifa.setName("tarifa");dias.setName("dias");
        categoria.setName("categoria");estado.setName("estado");
        JPanel cabecera=new JPanel(new BorderLayout(8,8));
        JLabel marca=new JLabel("EDITOR DE PELÍCULAS · SAKILA");
        marca.setFont(marca.getFont().deriveFont(Font.BOLD,20f));marca.setForeground(new Color(19,47,70));
        cabecera.add(marca,BorderLayout.NORTH);
        JPanel filtros=new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtros.add(new JLabel("Categoría:"));filtro.setPreferredSize(new Dimension(190,28));
        filtros.add(filtro);filtros.add(buscar);cabecera.add(filtros,BorderLayout.SOUTH);add(cabecera,BorderLayout.NORTH);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);tabla.setAutoCreateRowSorter(true);
        tabla.setRowHeight(26);tabla.getColumnModel().getColumn(0).setMaxWidth(65);
        JPanel detalle=new JPanel(new GridBagLayout());
        detalle.setBorder(BorderFactory.createTitledBorder("Condiciones de alquiler"));
        titulo.setEditable(false);idioma.setEditable(false);
        fila(detalle,0,"Película",titulo);fila(detalle,1,"Idioma",idioma);
        fila(detalle,2,"Tarifa (€)",tarifa);fila(detalle,3,"Duración (días)",dias);
        JList<Opcion> lista=new JList<>(categoriasActuales);lista.setVisibleRowCount(3);
        fila(detalle,4,"Categorías actuales",new JScrollPane(lista));
        fila(detalle,5,"Añadir categoría",categoria);
        JPanel botones=new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(guardar);botones.add(cancelar);botones.add(recargar);
        fila(detalle,7,"",botones);
        JScrollPane listaTabla=new JScrollPane(tabla);
        listaTabla.setColumnHeaderView(tabla.getTableHeader());
        JSplitPane division=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,listaTabla,detalle);
        division.setResizeWeight(.52);add(division,BorderLayout.CENTER);
        estado.setBorder(BorderFactory.createEmptyBorder(6,0,0,0));add(estado,BorderLayout.SOUTH);
        buscar.addActionListener(e -> buscar());
        guardar.addActionListener(e -> guardar());
        cancelar.addActionListener(e -> cargarSeleccion("Edición descartada. Datos leídos de nuevo."));
        recargar.addActionListener(e -> cargarSeleccion("Detalle recargado desde el origen."));
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting() && !ocupado) cargarSeleccion("Detalle cargado.");
        });
        habilitar();
    }
    private void fila(JPanel panel,int y,String nombre,JComponent control) {
        GridBagConstraints c=new GridBagConstraints();c.gridx=0;c.gridy=y;c.anchor=GridBagConstraints.WEST;
        c.insets=new Insets(7,8,7,8);panel.add(new JLabel(nombre),c);
        c.gridx=1;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;panel.add(control,c);
    }
    public void iniciar() {
        ejecutar("Cargando categorías…",catalogo::listarCategorias,opciones -> {
            filtro.removeAllItems();categoria.removeAllItems();
            filtro.addItem(new Opcion(0,"Todas"));categoria.addItem(new Opcion(0,"No añadir"));
            opciones.forEach(o -> {filtro.addItem(o);categoria.addItem(o);});
            buscar();
        });
    }
    private void buscar() {
        Opcion o=(Opcion)filtro.getSelectedItem();Integer id=o==null||o.getId()==0?null:o.getId();
        ejecutar("Buscando películas…",() -> catalogo.buscar(id),filas -> {
            modelo.setRowCount(0);actual=null;limpiar();
            for(Fila f:filas) modelo.addRow(new Object[]{f.getId(),f.getTitulo(),f.getIdioma(),f.getTarifa()});
            estado.setText(prefijo()+filas.size()+" películas. Selecciona una para editar.");habilitar();
        });
    }
    private void cargarSeleccion(String mensaje) {
        int fila=tabla.getSelectedRow();if(fila<0) return;
        int id=(Integer)modelo.getValueAt(tabla.convertRowIndexToModel(fila),0);
        actual=null;habilitar();
        ejecutar("Leyendo detalle…",() -> catalogo.cargar(id),d -> {
            mostrar(d);estado.setText(prefijo()+mensaje);
        });
    }
    private void mostrar(Detalle d) {
        actual=d;titulo.setText(d.getId()+" · "+d.getTitulo());idioma.setText(d.getIdioma());
        tarifa.setText(d.getTarifa().toPlainString());dias.setValue(d.getDias());
        categoriasActuales.clear();d.getCategorias().forEach(categoriasActuales::addElement);
        categoria.setSelectedIndex(categoria.getItemCount()>0?0:-1);
        habilitar();
    }
    private void limpiar() {
        titulo.setText("");idioma.setText("");tarifa.setText("");dias.setValue(1);
        categoriasActuales.clear();
        if(categoria.getItemCount()>0) categoria.setSelectedIndex(0);
    }
    private void guardar() {
        if(actual==null) return;
        final Cambios c;
        try {
            dias.commitEdit();
            Opcion o=(Opcion)categoria.getSelectedItem();
            c=new Cambios(actual.getId(),new BigDecimal(tarifa.getText().trim().replace(',','.')),
                ((Number)dias.getValue()).intValue(),o==null||o.getId()==0?null:o.getId());
            Validacion.comprobar(c);
        } catch(Exception e) {error(e instanceof NumberFormatException?new IllegalArgumentException("Escribe una tarifa numérica."):e);return;}
        ejecutar("Guardando…",() -> {catalogo.guardar(c);return true;},ok -> {
            // El commit ya terminó. Un error posterior de lectura no es fallo del commit.
            actual=null;limpiar();tabla.clearSelection();
            for(int i=0;i<modelo.getRowCount();i++)
                if(((Integer)modelo.getValueAt(i,0))==c.getPeliculaId()) modelo.setValueAt(c.getTarifa(),i,3);
            estado.setText(prefijo()+"Guardado confirmado. Selecciona la película para verificar con una lectura nueva.");
            habilitar();
        });
    }
    private <T> void ejecutar(String mensaje,Callable<T> tarea,Consumer<T> alTerminar) {
        if(ocupado) return;ocupado=true;habilitar();estado.setText(prefijo()+mensaje);
        new SwingWorker<T,Void>() {
            @Override protected T doInBackground() throws Exception {return tarea.call();}
            @Override protected void done() {
                ocupado=false;habilitar();
                try {alTerminar.accept(get());}
                catch(InterruptedException e) {Thread.currentThread().interrupt();error(e);}
                catch(ExecutionException e) {error(e.getCause());}
                catch(RuntimeException e) {error(e);}
            }
        }.execute();
    }
    private String prefijo() {return "";}
    private void error(Throwable e) {
        String mensaje=e.getMessage()==null?e.getClass().getSimpleName():e.getMessage();
        estado.setText(prefijo()+"Operación no completada: "+mensaje);
        if(!GraphicsEnvironment.isHeadless()) JOptionPane.showMessageDialog(this,mensaje,"Editor Sakila",JOptionPane.ERROR_MESSAGE);
    }
    private void habilitar() {
        buscar.setEnabled(!ocupado);filtro.setEnabled(!ocupado);tabla.setEnabled(!ocupado);
        boolean editar=!ocupado && actual!=null;
        tarifa.setEnabled(editar);dias.setEnabled(editar);categoria.setEnabled(editar);
        guardar.setEnabled(editar);cancelar.setEnabled(editar);recargar.setEnabled(editar);
    }
    public boolean estaOcupado() {return ocupado;}
}