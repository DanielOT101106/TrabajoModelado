import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public final class VentanaAdministrador extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final Color FONDO = new Color(244, 247, 251);
    private static final Color AZUL = new Color(30, 64, 107);
    private static final Color TEXTO = new Color(35, 48, 65);
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final DatosHospital datos = DatosHospital.getInstancia();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel paginas = new JPanel(cardLayout);
    private final JLabel tituloPagina = new JLabel("Resumen");
    private final JLabel pacientesResumen = new JLabel();
    private final JLabel personalResumen = new JLabel();
    private final JLabel salasResumen = new JLabel();
    private final JLabel citasResumen = new JLabel();
    private final JSpinner fechaAgenda = new JSpinner(new SpinnerDateModel());
    private final JTable tablaAgenda = new JTable();
    private final JTable tablaPacientes = new JTable();
    private final JTable tablaDoctores = new JTable();
    private final JTable tablaEnfermeros = new JTable();
    private final JTable tablaSalas = new JTable();
    private final JTable tablaPatologias = new JTable();
    private final JTable tablaMedicamentos = new JTable();

    public VentanaAdministrador() {
        super("Hospital | Administración");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1020, 680));
        setSize(1180, 760);
        setLocationRelativeTo(null);
        getContentPane().setBackground(FONDO);
        setLayout(new BorderLayout());
        add(crearNavegacion(), BorderLayout.WEST);
        add(crearZonaContenido(), BorderLayout.CENTER);
        refrescarTodo();
        mostrarPagina("Resumen");
    }

    public static void lanzar() {
        SwingUtilities.invokeLater(() -> new VentanaAdministrador().setVisible(true));
    }

    private JPanel crearNavegacion() {
        JPanel lateral = new JPanel();
        lateral.setBackground(AZUL);
        lateral.setPreferredSize(new Dimension(220, 0));
        lateral.setBorder(BorderFactory.createEmptyBorder(24, 16, 20, 16));
        lateral.setLayout(new GridLayout(0, 1, 0, 8));

        JLabel marca = new JLabel("<html><b>HOSPITAL</b><br>Panel de administración</html>");
        marca.setForeground(Color.WHITE);
        marca.setFont(marca.getFont().deriveFont(18f));
        marca.setBorder(BorderFactory.createEmptyBorder(0, 8, 24, 0));
        lateral.add(marca);

        agregarBotonNavegacion(lateral, "Resumen");
        agregarBotonNavegacion(lateral, "Agenda");
        agregarBotonNavegacion(lateral, "Pacientes");
        agregarBotonNavegacion(lateral, "Doctores");
        agregarBotonNavegacion(lateral, "Enfermeros");
        agregarBotonNavegacion(lateral, "Salas");
        agregarBotonNavegacion(lateral, "Patologías");
        agregarBotonNavegacion(lateral, "Medicamentos");
        return lateral;
    }

    private void agregarBotonNavegacion(JPanel lateral, String pagina) {
        JButton boton = new JButton(pagina);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setForeground(Color.WHITE);
        boton.setBackground(AZUL);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 8));
        boton.addActionListener(evento -> mostrarPagina(pagina));
        lateral.add(boton);
    }

    private JPanel crearZonaContenido() {
        JPanel contenido = new JPanel(new BorderLayout(0, 18));
        contenido.setBackground(FONDO);
        contenido.setBorder(BorderFactory.createEmptyBorder(24, 28, 28, 28));
        tituloPagina.setFont(tituloPagina.getFont().deriveFont(Font.BOLD, 25f));
        tituloPagina.setForeground(TEXTO);
        contenido.add(tituloPagina, BorderLayout.NORTH);

        paginas.setBackground(FONDO);
        paginas.add(crearResumen(), "Resumen");
        paginas.add(crearPaginaAgenda(), "Agenda");
        paginas.add(crearPaginaRegistros("Pacientes", tablaPacientes, this::formularioPaciente), "Pacientes");
        paginas.add(crearPaginaRegistros("Doctores", tablaDoctores, this::formularioDoctor), "Doctores");
        paginas.add(crearPaginaRegistros("Enfermeros", tablaEnfermeros, this::formularioEnfermero), "Enfermeros");
        paginas.add(crearPaginaRegistros("Salas", tablaSalas, this::formularioSala), "Salas");
        paginas.add(crearPaginaRegistros("Patologías", tablaPatologias, this::formularioPatologia), "Patologías");
        paginas.add(crearPaginaRegistros("Medicamentos", tablaMedicamentos, this::formularioMedicamento), "Medicamentos");
        contenido.add(paginas, BorderLayout.CENTER);
        return contenido;
    }

    private JPanel crearResumen() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(FONDO);
        JPanel metricas = new JPanel(new GridLayout(1, 4, 14, 14));
        metricas.setBackground(FONDO);
        metricas.add(crearTarjeta("Pacientes", pacientesResumen));
        metricas.add(crearTarjeta("Personal", personalResumen));
        metricas.add(crearTarjeta("Salas", salasResumen));
        metricas.add(crearTarjeta("Citas programadas", citasResumen));

        JPanel bienvenida = new JPanel(new BorderLayout(0, 8));
        bienvenida.setBackground(Color.WHITE);
        bienvenida.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 231, 239)),
                BorderFactory.createEmptyBorder(22, 24, 22, 24)));
        JLabel subtitulo = new JLabel("Centro de control");
        subtitulo.setFont(subtitulo.getFont().deriveFont(Font.BOLD, 18f));
        JLabel detalle = new JLabel("<html>Gestiona los registros y consulta la agenda. "
                + "Las citas se asignan al primer hueco disponible según sala y urgencia.</html>");
        detalle.setForeground(new Color(91, 105, 121));
        bienvenida.add(subtitulo, BorderLayout.NORTH);
        bienvenida.add(detalle, BorderLayout.CENTER);
        panel.add(metricas, BorderLayout.NORTH);
        panel.add(bienvenida, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearTarjeta(String titulo, JLabel valor) {
        JPanel tarjeta = new JPanel(new BorderLayout(0, 14));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 231, 239)),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setForeground(new Color(91, 105, 121));
        valor.setFont(valor.getFont().deriveFont(Font.BOLD, 28f));
        valor.setForeground(AZUL);
        tarjeta.add(etiqueta, BorderLayout.NORTH);
        tarjeta.add(valor, BorderLayout.CENTER);
        return tarjeta;
    }

    private JPanel crearPaginaAgenda() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(FONDO);
        JPanel acciones = new JPanel(new BorderLayout(12, 0));
        acciones.setBackground(FONDO);
        JPanel selector = new JPanel();
        selector.setBackground(FONDO);
        fechaAgenda.setEditor(new JSpinner.DateEditor(fechaAgenda, "dd/MM/yyyy"));
        selector.add(new JLabel("Fecha:"));
        selector.add(fechaAgenda);
        JButton actualizar = new JButton("Ver día");
        actualizar.addActionListener(evento -> refrescarAgenda());
        selector.add(actualizar);
        JButton nuevaCita = botonPrincipal("Asignar cita");
        nuevaCita.addActionListener(evento -> formularioCita());
        acciones.add(selector, BorderLayout.WEST);
        acciones.add(nuevaCita, BorderLayout.EAST);
        panel.add(acciones, BorderLayout.NORTH);
        prepararTabla(tablaAgenda);
        panel.add(new JScrollPane(tablaAgenda), BorderLayout.CENTER);
        JLabel ayuda = new JLabel("La sala y la hora se calculan automáticamente según disponibilidad y urgencia.");
        ayuda.setForeground(new Color(91, 105, 121));
        panel.add(ayuda, BorderLayout.SOUTH);
        fechaAgenda.addChangeListener(evento -> refrescarAgenda());
        return panel;
    }

    private JPanel crearPaginaRegistros(String nombre, JTable tabla, Runnable accionAgregar) {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(FONDO);
        JPanel acciones = new JPanel(new BorderLayout());
        acciones.setBackground(FONDO);
        JLabel descripcion = new JLabel("Registros disponibles durante esta ejecución");
        descripcion.setForeground(new Color(91, 105, 121));
        JButton agregar = botonPrincipal("Crear " + nombre.toLowerCase());
        agregar.addActionListener(evento -> accionAgregar.run());
        acciones.add(descripcion, BorderLayout.WEST);
        acciones.add(agregar, BorderLayout.EAST);
        panel.add(acciones, BorderLayout.NORTH);
        prepararTabla(tabla);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return panel;
    }

    private JButton botonPrincipal(String texto) {
        JButton boton = new JButton(texto);
        boton.setForeground(Color.WHITE);
        boton.setBackground(new Color(34, 112, 184));
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        return boton;
    }

    private void prepararTabla(JTable tabla) {
        tabla.setRowHeight(30);
        tabla.setFillsViewportHeight(true);
        tabla.setAutoCreateRowSorter(true);
    }

    private void mostrarPagina(String nombre) {
        tituloPagina.setText(nombre);
        cardLayout.show(paginas, nombre);
        if ("Agenda".equals(nombre)) {
            refrescarAgenda();
        }
    }

    private void refrescarTodo() {
        pacientesResumen.setText(String.valueOf(datos.getPacientes().size()));
        personalResumen.setText(String.valueOf(datos.getDoctores().size() + datos.getEnfermeros().size()));
        salasResumen.setText(String.valueOf(datos.getSalas().size()));
        citasResumen.setText(String.valueOf(datos.getCitas().stream()
                .filter(cita -> cita.getEstado() == EstadoCita.PROGRAMADA).count()));

        establecerFilas(tablaPacientes,
                new String[]{"DNI", "Nombre", "Apellidos", "Edad", "Teléfono"},
                datos.getPacientes().stream().map(p -> new Object[]{
                        p.getDni(), p.getNombre(), p.getApellidos(), p.getEdad(), p.getTelefono()
                }).toList());
        establecerFilas(tablaDoctores,
                new String[]{"ID", "DNI", "Nombre", "Apellidos", "Especialidad", "Teléfono"},
                datos.getDoctores().stream().map(d -> new Object[]{
                        d.getIdEmpleado(), d.getDni(), d.getNombre(), d.getApellidos(),
                        d.getEspecialidad(), d.getTelefono()
                }).toList());
        establecerFilas(tablaEnfermeros,
                new String[]{"ID", "DNI", "Nombre", "Apellidos", "Unidad", "Teléfono"},
                datos.getEnfermeros().stream().map(e -> new Object[]{
                        e.getIdEmpleado(), e.getDni(), e.getNombre(), e.getApellidos(),
                        e.getUnidad(), e.getTelefono()
                }).toList());
        establecerFilas(tablaSalas,
                new String[]{"Nombre", "Planta", "Tipo", "Citas"},
                datos.getSalas().stream().map(s -> new Object[]{
                        s.getNombre(), s.getPlanta(),
                        s instanceof SalaUrgencias ? "Urgencias" : "General",
                        s.getCitas().size()
                }).toList());
        establecerFilas(tablaPatologias,
                new String[]{"Nombre", "Descripción", "Urgencia", "Categoría"},
                datos.getPatologias().stream().map(p -> new Object[]{
                        p.getName(), p.getDescripcion(), p.getUrgencia(), p.getCategoriaGeneral()
                }).toList());
        establecerFilas(tablaMedicamentos,
                new String[]{"Nombre", "Requiere receta"},
                datos.getMedicamentos().stream().map(m -> new Object[]{
                        m.getNombre(), m.isRequiereReceta() ? "Sí" : "No"
                }).toList());
        refrescarAgenda();
    }

    private void refrescarAgenda() {
        if (tablaAgenda.getColumnModel().getColumnCount() == 0) {
            return;
        }
        LocalDate dia = ((Date) fechaAgenda.getValue()).toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
        List<Object[]> filas = datos.getCitas().stream()
                .filter(cita -> cita.getFechaHora() != null && cita.getFechaHora().toLocalDate().equals(dia))
                .map(this::filaCita)
                .toList();
        establecerFilas(tablaAgenda,
                new String[]{"Hora", "Tipo", "Paciente", "Profesional", "Sala", "Duración", "Urgencia", "Estado"},
                filas);
    }

    private Object[] filaCita(Cita cita) {
        String tipo = cita instanceof CitaDiagnostico ? "Diagnóstico" : "Tratamiento";
        String profesional = "Sin asignar";
        String urgencia = "-";
        if (cita instanceof CitaDiagnostico diagnostico) {
            profesional = nombreCompleto(diagnostico.getDoctor());
            urgencia = String.valueOf(diagnostico.getUrgencia());
        } else if (cita instanceof CitaTratamiento tratamiento) {
            profesional = tratamiento.getEmpleados().stream()
                    .map(VentanaAdministrador::nombreCompleto)
                    .reduce((uno, otro) -> uno + ", " + otro)
                    .orElse("Sin asignar");
        }
        return new Object[]{
                cita.getFechaHora().format(HORA),
                tipo,
                nombreCompleto(cita.getPaciente()),
                profesional,
                cita.getSala() == null ? "Sin sala" : cita.getSala().getNombre(),
                cita.getDuracionMin() + " min",
                urgencia,
                cita.getEstado()
        };
    }

    private void establecerFilas(JTable tabla, String[] columnas, List<Object[]> filas) {
        tabla.setModel(new DefaultTableModel(filas.toArray(Object[][]::new), columnas) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        });
        prepararTabla(tabla);
    }

    private void formularioPaciente() {
        JTextField dni = campoTexto();
        JTextField nombre = campoTexto();
        JTextField apellidos = campoTexto();
        JTextField nacimiento = campoTexto();
        JTextField telefono = campoTexto();
        JPanel campos = crearFormulario(
                "DNI", dni, "Nombre", nombre, "Apellidos", apellidos,
                "Nacimiento (dd/MM/yyyy)", nacimiento, "Teléfono", telefono);
        ejecutarFormulario("Nuevo paciente", campos, () -> datos.anadirPaciente(new Paciente(
                requerido(dni, "DNI"), requerido(nombre, "Nombre"),
                requerido(apellidos, "Apellidos"),
                Fechas.formatear(Fechas.parsear(requerido(nacimiento, "Fecha de nacimiento"))),
                requerido(telefono, "Teléfono"))));
    }

    private void formularioDoctor() {
        JTextField id = campoTexto();
        JTextField dni = campoTexto();
        JTextField nombre = campoTexto();
        JTextField apellidos = campoTexto();
        JTextField nacimiento = campoTexto();
        JTextField telefono = campoTexto();
        JComboBox<Especialidad> especialidad = combo(Especialidad.values(), String::valueOf);
        JPanel campos = crearFormulario(
                "ID empleado", id, "DNI", dni, "Nombre", nombre, "Apellidos", apellidos,
                "Nacimiento (dd/MM/yyyy)", nacimiento, "Teléfono", telefono,
                "Especialidad", especialidad);
        ejecutarFormulario("Nuevo doctor", campos, () -> datos.anadirDoctor(new Doctor(
                requerido(id, "ID empleado"), new Date(), requerido(dni, "DNI"),
                requerido(nombre, "Nombre"), requerido(apellidos, "Apellidos"),
                Fechas.parsear(requerido(nacimiento, "Fecha de nacimiento")),
                requerido(telefono, "Teléfono"), (Especialidad) especialidad.getSelectedItem())));
    }

    private void formularioEnfermero() {
        JTextField id = campoTexto();
        JTextField dni = campoTexto();
        JTextField nombre = campoTexto();
        JTextField apellidos = campoTexto();
        JTextField nacimiento = campoTexto();
        JTextField telefono = campoTexto();
        JTextField unidad = campoTexto();
        JPanel campos = crearFormulario(
                "ID empleado", id, "DNI", dni, "Nombre", nombre, "Apellidos", apellidos,
                "Nacimiento (dd/MM/yyyy)", nacimiento, "Teléfono", telefono, "Unidad", unidad);
        ejecutarFormulario("Nuevo enfermero", campos, () -> datos.anadirEnfermero(new Enfermero(
                requerido(id, "ID empleado"), new Date(), requerido(dni, "DNI"),
                requerido(nombre, "Nombre"), requerido(apellidos, "Apellidos"),
                Fechas.parsear(requerido(nacimiento, "Fecha de nacimiento")),
                requerido(telefono, "Teléfono"), requerido(unidad, "Unidad"))));
    }

    private void formularioSala() {
        JTextField nombre = campoTexto();
        JSpinner planta = new JSpinner(new SpinnerNumberModel(0, 0, 100, 1));
        JComboBox<TipoSala> tipo = combo(TipoSala.values(),
                valor -> valor == TipoSala.URGENCIAS ? "Urgencias" : "General");
        JPanel campos = crearFormulario("Nombre", nombre, "Planta", planta, "Tipo", tipo);
        ejecutarFormulario("Nueva sala", campos, () -> datos.crearSala(
                (TipoSala) tipo.getSelectedItem(),
                requerido(nombre, "Nombre"),
                (Integer) planta.getValue()));
    }

    private void formularioPatologia() {
        JTextField nombre = campoTexto();
        JTextField descripcion = campoTexto();
        JComboBox<Urgencia> urgencia = combo(Urgencia.values(), String::valueOf);
        JComboBox<CategoriaGeneral> categoria = combo(
                CategoriaGeneral.values(), valor -> valor.name().replace('_', ' '));
        JPanel campos = crearFormulario(
                "Nombre", nombre, "Descripción", descripcion,
                "Urgencia", urgencia, "Categoría", categoria);
        ejecutarFormulario("Nueva patología", campos, () -> datos.anadirPatologia(new Patologia(
                (Urgencia) urgencia.getSelectedItem(),
                requerido(nombre, "Nombre"),
                requerido(descripcion, "Descripción"),
                (CategoriaGeneral) categoria.getSelectedItem())));
    }

    private void formularioMedicamento() {
        JTextField nombre = campoTexto();
        JComboBox<String> receta = combo(new String[]{"Sí", "No"}, Function.identity());
        JPanel campos = crearFormulario("Nombre", nombre, "Requiere receta", receta);
        ejecutarFormulario("Nuevo medicamento", campos, () -> datos.anadirMedicamento(
                new Medicamento(requerido(nombre, "Nombre"), "Sí".equals(receta.getSelectedItem()))));
    }

    private void formularioCita() {
        List<Paciente> pacientes = datos.getPacientes();
        List<Doctor> doctores = datos.getDoctores();
        if (pacientes.isEmpty() || doctores.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Registra al menos un paciente y un doctor antes de asignar una cita.",
                    "Faltan registros", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JComboBox<Paciente> paciente = combo(pacientes.toArray(Paciente[]::new), VentanaAdministrador::nombreCompleto);
        JComboBox<Doctor> doctor = combo(doctores.toArray(Doctor[]::new), VentanaAdministrador::nombreCompleto);
        JComboBox<Urgencia> urgencia = combo(Urgencia.values(), String::valueOf);
        JSpinner duracion = new JSpinner(new SpinnerNumberModel(30, 5, 480, 5));
        JPanel campos = crearFormulario(
                "Paciente", paciente, "Doctor", doctor, "Urgencia", urgencia,
                "Duración (min)", duracion);
        ejecutarFormulario("Asignar cita de diagnóstico", campos, () -> {
            CitaDiagnostico cita = CitaFactory.crearCitaDiagnostico(
                    (Paciente) paciente.getSelectedItem(),
                    (Integer) duracion.getValue(),
                    (Doctor) doctor.getSelectedItem(),
                    (Urgencia) urgencia.getSelectedItem());
            fechaAgenda.setValue(Date.from(cita.getFechaHora().atZone(ZoneId.systemDefault()).toInstant()));
            refrescarTodo();
            JOptionPane.showMessageDialog(this,
                    "Cita asignada para el " + cita.getFechaHora().format(FECHA_HORA)
                            + " en " + cita.getSala().getNombre() + ".\n"
                            + "La agenda refleja cualquier ajuste de horario por prioridad.",
                    "Cita asignada", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private void ejecutarFormulario(String titulo, JPanel campos, Runnable guardar) {
        while (true) {
            int resultado = JOptionPane.showConfirmDialog(
                    this, campos, titulo, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (resultado != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                guardar.run();
                refrescarTodo();
                return;
            } catch (IllegalArgumentException | IllegalStateException | DateTimeException error) {
                JOptionPane.showMessageDialog(
                        this, error.getMessage(), "No se pudo guardar", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel crearFormulario(Object... etiquetasYComponentes) {
        JPanel formulario = new JPanel(new GridLayout(etiquetasYComponentes.length / 2, 2, 10, 10));
        for (int i = 0; i < etiquetasYComponentes.length; i += 2) {
            formulario.add(new JLabel(String.valueOf(etiquetasYComponentes[i])));
            formulario.add((Component) etiquetasYComponentes[i + 1]);
        }
        formulario.setPreferredSize(new Dimension(430, etiquetasYComponentes.length / 2 * 38));
        return formulario;
    }

    private JTextField campoTexto() {
        return new JTextField(22);
    }

    private <T> JComboBox<T> combo(T[] valores, Function<T, String> etiqueta) {
        JComboBox<T> resultado = new JComboBox<>(valores);
        resultado.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    javax.swing.JList<?> lista,
                    Object valor,
                    int indice,
                    boolean seleccionado,
                    boolean tieneFoco) {
                super.getListCellRendererComponent(lista, valor, indice, seleccionado, tieneFoco);
                if (valor != null) {
                    @SuppressWarnings("unchecked")
                    T elemento = (T) valor;
                    setText(etiqueta.apply(elemento));
                }
                return this;
            }
        });
        return resultado;
    }

    private String requerido(JTextField campo, String etiqueta) {
        String valor = campo.getText().trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException(etiqueta + " es obligatorio");
        }
        return valor;
    }

    private static String nombreCompleto(Persona persona) {
        if (persona == null) {
            return "Sin asignar";
        }
        return persona.getNombre() + " " + persona.getApellidos();
    }
}
