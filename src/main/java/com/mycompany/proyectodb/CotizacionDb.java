package com.mycompany.proyectodb;

import java.sql.*;

public class CotizacionDb implements dbMetodos {
    // atributos
    private String MYSQLDRIVER;
    private String MYSQLURLDB;
    private Connection conexion;
    private PreparedStatement sqlConsulta;
    private ResultSet registro;
    private String consulta;

    // constructor
    public CotizacionDb() {
        this.MYSQLDRIVER = "com.mysql.cj.jdbc.Driver";
        //
        this.MYSQLURLDB = "jdbc:mysql://localhost:3306/sistemas?user=root&password=12345";
    }

    
    @Override
    public boolean abrir() {
        boolean exito = false;
        try {
            // abrir la base de datos
            this.conexion = DriverManager.getConnection(this.MYSQLURLDB);
            exito = true;
        } catch (SQLException e) {
            System.out.println("Surgio un error al abrir " + e.getMessage());
            exito = false;
        }
        return exito;
    }

    @Override
    public boolean cerrar() {
        boolean exito = false;
        try {
            if (this.conexion != null && !this.conexion.isClosed()) {
                this.conexion.close();
                exito = true;
            }
        } catch (SQLException e) {
            exito = false;
        }
        return exito;
    }

    @Override
    public int insertar(Object obj) {
        Cotizacion cot = (Cotizacion) obj;
        int id = 0;
        try {
            this.abrir();
            this.consulta = "INSERT INTO Cotizacion(numCotizacion,descripcion,"
                    + "precio,porcentaje,plazos,fecha,status) "
                    + "VALUES(?,?,?,?,?,?,?);";
            this.sqlConsulta = this.conexion.prepareStatement(this.consulta);
            // agregar valores a la consulta
            this.sqlConsulta.setString(1, cot.getNumCotizacion());
            this.sqlConsulta.setString(2, cot.getDescripcion());
            this.sqlConsulta.setFloat(3, cot.getPrecio());
            this.sqlConsulta.setFloat(4, cot.getPorcentaje());
            this.sqlConsulta.setInt(5, cot.getPlazos());
            this.sqlConsulta.setDate(6, cot.getFecha()); 
            this.sqlConsulta.setInt(7, cot.getStatus());

            id = this.sqlConsulta.executeUpdate();
            this.cerrar();
        } catch (SQLException e) {
            System.out.println("Surgio un error " + e.getMessage());
            id = -1;
        }
        return id;
    }

    @Override
    public int actualizar(Object obj) {
        Cotizacion cot = (Cotizacion) obj;
        int id = 0;
        try {
            this.abrir();
            this.consulta = "UPDATE Cotizacion SET numCotizacion = ?, descripcion = ?, "
                    + "precio = ?, porcentaje = ?, plazos = ?, "
                    + "fecha = ?, status = ? WHERE idCotizacion = ?;";
            this.sqlConsulta = this.conexion.prepareStatement(this.consulta);
            this.sqlConsulta.setString(1, cot.getNumCotizacion());
            this.sqlConsulta.setString(2, cot.getDescripcion());
            this.sqlConsulta.setFloat(3, cot.getPrecio());
            this.sqlConsulta.setFloat(4, cot.getPorcentaje());
            this.sqlConsulta.setInt(5, cot.getPlazos());
            this.sqlConsulta.setDate(6, cot.getFecha());
            this.sqlConsulta.setInt(7, cot.getStatus());
            this.sqlConsulta.setInt(8, cot.getIdCotizacion());

            id = this.sqlConsulta.executeUpdate();
            this.cerrar();
        } catch (SQLException e) {
            System.out.println("Surgio un error " + e.getMessage());
            id = -1;
        }
        return id;
    }

    
    @Override
    public int habilitar(int id) {
        int idres = 0;
        try {
            this.abrir();
            this.consulta = "UPDATE Cotizacion SET status = ? WHERE idCotizacion = ?;";
            this.sqlConsulta = this.conexion.prepareStatement(this.consulta);
            this.sqlConsulta.setInt(1, 0);
            this.sqlConsulta.setInt(2, id);
            idres = this.sqlConsulta.executeUpdate();
            this.cerrar();
        } catch (SQLException e) {
            System.err.println("Surgio un error " + e.getMessage());
            idres = -1;
        }
        return idres;
    }

    
    @Override
    public int deshabilitar(int id) {
        int idres = 0;
        try {
            this.abrir();
            this.consulta = "UPDATE Cotizacion SET status = ? WHERE idCotizacion = ?;";
            this.sqlConsulta = this.conexion.prepareStatement(this.consulta);
            this.sqlConsulta.setInt(1, 1);
            this.sqlConsulta.setInt(2, id);
            idres = this.sqlConsulta.executeUpdate();
            this.cerrar();
        } catch (SQLException e) {
            System.err.println("Surgio un error " + e.getMessage());
            idres = -1;
        }
        return idres;
    }

    
    @Override
    public Object buscarId(int id) {
        Cotizacion cot = new Cotizacion();
        try {
            this.abrir();
            this.consulta = "SELECT * FROM Cotizacion WHERE idCotizacion = ?;";
            this.sqlConsulta = this.conexion.prepareStatement(this.consulta);
            this.sqlConsulta.setInt(1, id);
            this.registro = this.sqlConsulta.executeQuery();
            if (this.registro.next()) {
                cot.setIdCotizacion(this.registro.getInt("idCotizacion"));
                cot.setNumCotizacion(this.registro.getString("numCotizacion"));
                cot.setDescripcion(this.registro.getString("descripcion"));
                cot.setPrecio(this.registro.getFloat("precio"));
                cot.setPorcentaje(this.registro.getFloat("porcentaje"));
                cot.setPlazos(this.registro.getInt("plazos"));
                cot.setFecha(this.registro.getDate("fecha"));
                cot.setStatus(this.registro.getInt("status"));
            }
            this.cerrar();
        } catch (SQLException e) {
            System.out.println("Surgio un error " + e.getMessage());
        }
        return cot;
    }

    @Override
    public ResultSet buscarActivos() {
        this.registro = null;
        try {
            this.abrir();
            this.consulta = "SELECT * FROM Cotizacion WHERE status = 0;";
            this.sqlConsulta = this.conexion.prepareStatement(this.consulta);
            this.registro = this.sqlConsulta.executeQuery();
        } catch (SQLException e) {
            System.out.println("Surgio un error " + e.getMessage());
        }
        return this.registro;
    }

    
    @Override
    public ResultSet buscarNoActivos() {
        this.registro = null;
        try {
            this.abrir();
            this.consulta = "SELECT * FROM Cotizacion WHERE status = 1;";
            this.sqlConsulta = this.conexion.prepareStatement(this.consulta);
            this.registro = this.sqlConsulta.executeQuery();
        } catch (SQLException e) {
            System.out.println("Surgio un error " + e.getMessage());
        }
        return this.registro;
    }

    
    @Override
    public int borrar(int id) {
        int idres = 0;
        try {
            this.abrir();
            this.consulta = "DELETE FROM Cotizacion WHERE idCotizacion = ?;";
            this.sqlConsulta = this.conexion.prepareStatement(this.consulta);
            this.sqlConsulta.setInt(1, id);
            idres = this.sqlConsulta.executeUpdate();
            this.cerrar();
        } catch (SQLException e) {
            System.out.println("Surgio un error " + e.getMessage());
            idres = -1;
        }
        return idres;
    }

    
    @Override
    public Object buscar(String num) {
        Cotizacion cot = new Cotizacion();
        try {
            this.abrir();
            this.consulta = "SELECT * FROM Cotizacion WHERE numCotizacion = ?;";
            this.sqlConsulta = this.conexion.prepareStatement(this.consulta);
            this.sqlConsulta.setString(1, num);
            this.registro = this.sqlConsulta.executeQuery();
            if (this.registro.next()) {
                cot.setIdCotizacion(this.registro.getInt("idCotizacion"));
                cot.setNumCotizacion(this.registro.getString("numCotizacion"));
                cot.setDescripcion(this.registro.getString("descripcion"));
                cot.setPrecio(this.registro.getFloat("precio"));
                cot.setPorcentaje(this.registro.getFloat("porcentaje"));
                cot.setPlazos(this.registro.getInt("plazos"));
                cot.setFecha(this.registro.getDate("fecha"));
                cot.setStatus(this.registro.getInt("status"));
            }
            this.cerrar();
        } catch (SQLException e) {
            System.out.println("Surgio un error " + e.getMessage());
        }
        return cot;
    }

    
    
   
    public void mostrarTabla(ResultSet r, javax.swing.JTable tabla) {
        if (r == null) {
            return;
        }
        javax.swing.table.DefaultTableModel modelo = new javax.swing.table.DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        try {
            ResultSetMetaData meta = r.getMetaData();
            int columnas = meta.getColumnCount();
            for (int i = 1; i <= columnas; i++) {
                modelo.addColumn(meta.getColumnName(i));
            }
            while (r.next()) {
                Object[] fila = new Object[columnas];
                for (int i = 0; i < columnas; i++) {
                    fila[i] = r.getObject(i + 1);
                }
                modelo.addRow(fila);
            }
            tabla.setModel(modelo);
        } catch (SQLException e) {
            System.err.println("Surgio error al meter en la tabla " + e.getMessage());
        } finally {
            this.cerrar();
        }
    }
    
}