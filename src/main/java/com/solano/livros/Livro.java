package com.solano.livros;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "livros")
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String titulo;
    private String autor;

    @Column(name = "codigo_isbn")
    private String codigoIsbn;

    @Column(precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(name = "ano_publicacao")
    private LocalDate anoPublicacao;

}
