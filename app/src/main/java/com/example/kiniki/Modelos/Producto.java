package com.example.kiniki.Modelos;

import java.io.Serializable;
import java.util.List;

public class Producto implements Serializable {

    private String id;
    private String nombre;
    private String descripcion;
    private String precio;
    private String vendedorId;

    // Datos del vendedor
    private String nombreVendedor;
    private String emailVendedor;
    private String telefono;
    private String marca;
    private String categoria;
    private String condicion;
    private String direccion;

    private List<String> imagenes;

    public Producto() {}

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getPrecio() { return precio != null ? precio : "0"; }
    public void setPrecio(String precio) { this.precio = precio; }

    public String getVendedorId() { return vendedorId; }
    public void setVendedorId(String vendedorId) { this.vendedorId = vendedorId; }

    public List<String> getImagenes() { return imagenes; }
    public void setImagenes(List<String> imagenes) { this.imagenes = imagenes; }

    public String getNombreVendedor() { return nombreVendedor; }
    public void setNombreVendedor(String nombreVendedor) { this.nombreVendedor = nombreVendedor; }

    public String getEmailVendedor() { return emailVendedor; }
    public void setEmailVendedor(String emailVendedor) { this.emailVendedor = emailVendedor; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getCondicion() { return condicion; }
    public void setCondicion(String condicion) { this.condicion = condicion; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
}
