package com.ejemplo.agente;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "alumno")
public class Alumno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;

    @OneToMany(mappedBy = "alumno", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Nota> notas = new ArrayList<>();

    protected Alumno() {
    }

    public Alumno(String nombre) {
        this.nombre = nombre;
    }

    public void addNota(String asignatura, double valor) {
        notas.add(new Nota(asignatura, valor, this));
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public List<Nota> getNotas() { return notas; }

    @Override
    public String toString() {
        return "Alumno{id=" + id + ", nombre='" + nombre + "', notas=" + notas + "}";
    }
}