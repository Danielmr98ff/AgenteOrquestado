package com.ejemplo.agente;

import jakarta.persistence.*;

@Entity
@Table(name = "nota")
public class Nota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String asignatura;

    @Column(nullable = false)
    private double valor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alumno_id")
    private Alumno alumno;

    protected Nota() {
    }

    Nota(String asignatura, double valor, Alumno alumno) {
        this.asignatura = asignatura;
        this.valor = valor;
        this.alumno = alumno;
    }

    public Long getId() { return id; }
    public String getAsignatura() { return asignatura; }
    public double getValor() { return valor; }

    @Override
    public String toString() {
        return asignatura + ": " + valor;
    }
}