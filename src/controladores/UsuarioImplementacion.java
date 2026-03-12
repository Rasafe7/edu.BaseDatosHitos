package controladores;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;

public class UsuarioImplementacion {

    private int intentos = 0;
    private final int MAX_INTENTOS = 2;

    public void mostrarLogin() {
        JFrame frame = new JFrame("Inicio de sesión");
        frame.setSize(400, 230);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);

        JLabel userLabel = new JLabel("Usuario:");
        userLabel.setBounds(20, 20, 80, 25);
        frame.add(userLabel);

        JTextField userText = new JTextField();
        userText.setBounds(100, 20, 165, 25);
        frame.add(userText);

        JLabel passLabel = new JLabel("Contraseña:");
        passLabel.setBounds(20, 60, 80, 25);
        frame.add(passLabel);

        JPasswordField passText = new JPasswordField();
        passText.setBounds(100, 60, 165, 25);
        frame.add(passText);

        JButton loginButton = new JButton("Entrar");
        loginButton.setBounds(50, 100, 80, 25);
        frame.add(loginButton);

        JButton crearUsuarioBtn = new JButton("Crear Usuario");
        crearUsuarioBtn.setBounds(150, 100, 130, 25);
        frame.add(crearUsuarioBtn);

        JLabel messageLabel = new JLabel("");
        messageLabel.setBounds(20, 140, 350, 25);
        frame.add(messageLabel);

        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {

                if(intentos >= MAX_INTENTOS) {
                    messageLabel.setText("Máximo de intentos alcanzado.");
                    return;
                }

                String username = userText.getText();
                String password = String.valueOf(passText.getPassword());

                if(validarUsuario(username, password)) {
                    frame.dispose();
                    abrirPaginaInicial(username);
                } else {
                    intentos++;
                    messageLabel.setText("Usuario o contraseña incorrecta. Intento " + intentos);
                }
            }
        });

        crearUsuarioBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {

                String nuevoUsuario = userText.getText();
                String nuevaContraseña = String.valueOf(passText.getPassword());

                if(nuevoUsuario.isEmpty() || nuevaContraseña.isEmpty()) {
                    messageLabel.setText("Rellene usuario y contraseña");
                    return;
                }

                if(crearUsuario(nuevoUsuario, nuevaContraseña)) {
                    messageLabel.setText("Usuario creado correctamente");
                } else {
                    messageLabel.setText("El usuario ya existe");
                }
            }
        });

        frame.setVisible(true);
    }

    private boolean validarUsuario(String usuario, String contraseña) {

        boolean existe = false;
        Conexion conObj = new Conexion();

        try {

            Connection con = conObj.conectar();

            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM usuarios WHERE usuario=? AND contraseña=?");

            ps.setString(1, usuario);
            ps.setString(2, contraseña);

            ResultSet rs = ps.executeQuery();

            if(rs.next()) {
                existe = true;
            }

            con.close();

        } catch(SQLException e) {
            e.printStackTrace();
        }

        return existe;
    }

    private boolean crearUsuario(String usuario, String contraseña) {

        Conexion conObj = new Conexion();
        boolean creado = false;

        try {

            Connection con = conObj.conectar();

            PreparedStatement psCheck = con.prepareStatement(
                    "SELECT * FROM usuarios WHERE usuario=?");

            psCheck.setString(1, usuario);

            ResultSet rs = psCheck.executeQuery();

            if(rs.next()) {
                con.close();
                return false;
            }

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO usuarios (usuario, contraseña) VALUES (?, ?)");

            ps.setString(1, usuario);
            ps.setString(2, contraseña);

            ps.executeUpdate();

            con.close();

            creado = true;

        } catch(SQLException e) {
            e.printStackTrace();
        }

        return creado;
    }

    private void abrirPaginaInicial(String usuario) {

        JFrame mainFrame = new JFrame("Página Inicial - " + usuario);
        mainFrame.setSize(700, 400);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setLayout(new BorderLayout());

        JTabbedPane pestañas = new JTabbedPane();

        //Pestaña empleados
        JPanel panelEmpleados = new JPanel(new BorderLayout());

        JTextArea areaEmpleados = new JTextArea();
        areaEmpleados.setEditable(false);

        panelEmpleados.add(new JScrollPane(areaEmpleados), BorderLayout.CENTER);

        JPanel botonesPanel = new JPanel();

        JTextField nombreField = new JTextField(10);
        JTextField deptoField = new JTextField(10);

        JButton agregarBtn = new JButton("Agregar");
        JButton eliminarBtn = new JButton("Eliminar");

        if(usuario.equals("admin")) {

            botonesPanel.add(new JLabel("Nombre"));
            botonesPanel.add(nombreField);

            botonesPanel.add(new JLabel("Departamento"));
            botonesPanel.add(deptoField);

            botonesPanel.add(agregarBtn);
            botonesPanel.add(eliminarBtn);
        }

        panelEmpleados.add(botonesPanel, BorderLayout.SOUTH);

        pestañas.addTab("Empleados", panelEmpleados);

        //Pestaña productos

        JPanel panelProductos = new JPanel(new BorderLayout());

        JTextArea areaProductos = new JTextArea();
        areaProductos.setEditable(false);

        panelProductos.add(new JScrollPane(areaProductos), BorderLayout.CENTER);

        JPanel controlesProductos = new JPanel();

        JTextField nombreProd = new JTextField(8);
        JTextField precioProd = new JTextField(5);
        JTextField stockProd = new JTextField(5);

        JButton agregarProductoBtn = new JButton("Agregar Producto");
        JButton descuentoBtn = new JButton("Aplicar Descuento");

        controlesProductos.add(new JLabel("Nombre"));
        controlesProductos.add(nombreProd);

        controlesProductos.add(new JLabel("Precio"));
        controlesProductos.add(precioProd);

        controlesProductos.add(new JLabel("Stock"));
        controlesProductos.add(stockProd);

        controlesProductos.add(agregarProductoBtn);
        controlesProductos.add(descuentoBtn);

        panelProductos.add(controlesProductos, BorderLayout.SOUTH);

        pestañas.addTab("Productos", panelProductos);

        // Pestaña 3
        JPanel panel3 = new JPanel();
        panel3.add(new JLabel("Pestaña 3"));
        pestañas.addTab("Pestaña 3", panel3);

        mainFrame.add(pestañas, BorderLayout.CENTER);

        JPanel panelDerecha = new JPanel();
        panelDerecha.setLayout(new BoxLayout(panelDerecha, BoxLayout.Y_AXIS));
        panelDerecha.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JLabel userLabel = new JLabel("Usuario: " + usuario);

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
        LocalDateTime now = LocalDateTime.now();

        JLabel horaLabel = new JLabel("Hora acceso: " + dtf.format(now));

        panelDerecha.add(userLabel);
        panelDerecha.add(Box.createRigidArea(new Dimension(0,10)));
        panelDerecha.add(horaLabel);

        mainFrame.add(panelDerecha, BorderLayout.EAST);

        mainFrame.setVisible(true);

        cargarEmpleados(areaEmpleados);
        cargarProductos(areaProductos);

        agregarBtn.addActionListener(e -> {

            String nombre = nombreField.getText();
            String depto = deptoField.getText();

            if(!nombre.isEmpty() && !depto.isEmpty()) {

                agregarEmpleado(nombre, depto);

                cargarEmpleados(areaEmpleados);

                nombreField.setText("");
                deptoField.setText("");
            }
        });

        eliminarBtn.addActionListener(e -> {

            String nombre = nombreField.getText();
            String departamento = deptoField.getText();

            if(!nombre.isEmpty()) {

                eliminarEmpleado(nombre,departamento);

                cargarEmpleados(areaEmpleados);

                nombreField.setText("");
                deptoField.setText("");
            }
        });

        agregarProductoBtn.addActionListener(e -> {

            try {

                String nombre = nombreProd.getText();
                double precio = Double.parseDouble(precioProd.getText());
                int stock = Integer.parseInt(stockProd.getText());

                if(precio < 0 || stock < 0) {

                    JOptionPane.showMessageDialog(null,"Precio y stock no pueden ser negativos");
                    return;
                }

                agregarProducto(nombre,precio,stock);

                cargarProductos(areaProductos);

                nombreProd.setText("");
                precioProd.setText("");
                stockProd.setText("");

            } catch(Exception ex) {

                JOptionPane.showMessageDialog(null,"Valores incorrectos");
            }

        });

        descuentoBtn.addActionListener(e -> {

            String input = JOptionPane.showInputDialog("Introduce % de descuento");

            try {

                double descuento = Double.parseDouble(input);

                if(descuento < 0 || descuento > 100) {

                    JOptionPane.showMessageDialog(null,"El descuento debe ser entre 0 y 100");
                    return;
                }

                aplicarDescuento(descuento);

                cargarProductos(areaProductos);

            } catch(Exception ex) {

                JOptionPane.showMessageDialog(null,"Valor incorrecto");
            }

        });
    }

    //Empleados

    private void cargarEmpleados(JTextArea area) {

        area.setText("");

        Conexion conObj = new Conexion();

        try {

            Connection con = conObj.conectar();

            PreparedStatement ps = con.prepareStatement(
                    "SELECT nombre, departamento FROM empleados ORDER BY nombre ASC LIMIT 10");

            ResultSet rs = ps.executeQuery();

            while(rs.next()) {

                area.append(rs.getString("nombre")+" - "+rs.getString("departamento")+"\n");
            }

            con.close();

        } catch(SQLException e) {
            e.printStackTrace();
        }
    }

    private void agregarEmpleado(String nombre,String depto) {

        Conexion conObj = new Conexion();

        try {

            Connection con = conObj.conectar();

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO empleados (nombre,departamento) VALUES (?,?)");

            ps.setString(1,nombre);
            ps.setString(2,depto);

            ps.executeUpdate();

            con.close();

        } catch(SQLException e) {
            e.printStackTrace();
        }
    }

    private void eliminarEmpleado(String nombre, String departamento) {

        Conexion conObj = new Conexion();

        try {

            Connection con = conObj.conectar();

            PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM empleados WHERE nombre=? AND departamento=?");

            ps.setString(1,nombre);
            ps.setString(2,departamento);
            ps.executeUpdate();

            con.close();

        } catch(SQLException e) {
            e.printStackTrace();
        }
    }

    // Productos

    private void cargarProductos(JTextArea area) {

        area.setText("");

        Conexion conObj = new Conexion();

        try {

            Connection con = conObj.conectar();

            PreparedStatement ps = con.prepareStatement(
                    "SELECT nombre,precio,stock FROM productos");

            ResultSet rs = ps.executeQuery();

            while(rs.next()) {

                area.append(
                        rs.getString("nombre")+" | Precio: "+
                        rs.getDouble("precio")+" | Stock: "+
                        rs.getInt("stock")+"\n");
            }

            con.close();

        } catch(SQLException e) {
            e.printStackTrace();
        }
    }

    private void agregarProducto(String nombre, double precio, int stock) {

        Conexion conObj = new Conexion();

        try {

            Connection con = conObj.conectar();
            
            PreparedStatement existencia = con.prepareStatement(
                    "SELECT stock FROM productos WHERE nombre = ?");
            existencia.setString(1, nombre);

            ResultSet resultado = existencia.executeQuery();

            if (resultado.next()) {
                PreparedStatement actualizar = con.prepareStatement(
                		"UPDATE productos SET precio = ?, stock = stock + ? WHERE nombre = ?");

                actualizar.setDouble(1, precio);
                actualizar.setInt(2, stock);
                actualizar.setString(3, nombre);

                actualizar.executeUpdate();

            } else {
                PreparedStatement nuevoProducto = con.prepareStatement(
                		"INSERT INTO productos (nombre, precio, stock) VALUES (?, ?, ?)");

                nuevoProducto.setString(1, nombre);
                nuevoProducto.setDouble(2, precio);
                nuevoProducto.setInt(3, stock);

                nuevoProducto.executeUpdate();
            }

            con.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void aplicarDescuento(double porcentaje) {

        Conexion conObj = new Conexion();

        try {

            Connection con = conObj.conectar();

            PreparedStatement ps = con.prepareStatement(
                    "UPDATE productos SET precio = precio - (precio * ? / 100)");

            ps.setDouble(1,porcentaje);

            ps.executeUpdate();

            con.close();

        } catch(SQLException e) {
            e.printStackTrace();
        }
    }
}